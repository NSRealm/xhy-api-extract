const fs = require('fs');
const path = require('path');
const traverse = require('@babel/traverse').default;
const {
  DEFAULT_CONSOLE_ROOT,
  parseJs,
  toPosixRel,
  makeEvidence,
  resolveImportPath,
} = require('./common');

function evalStaticValue(node, constMap = {}) {
  if (!node) return undefined;
  if (node.type === 'StringLiteral' || node.type === 'NumericLiteral' || node.type === 'BooleanLiteral') {
    return node.value;
  }
  if (node.type === 'NullLiteral') return null;
  if (node.type === 'UnaryExpression' && node.operator === '-' && node.argument.type === 'NumericLiteral') {
    return -node.argument.value;
  }
  if (node.type === 'UnaryExpression' && node.operator === '!') {
    const v = evalStaticValue(node.argument, constMap);
    return v !== undefined ? !v : undefined;
  }
  if (node.type === 'Identifier' && Object.prototype.hasOwnProperty.call(constMap, node.name)) {
    return constMap[node.name];
  }
  if (node.type === 'TemplateLiteral' && node.expressions.length === 0) {
    return node.quasis.map((q) => q.value.cooked).join('');
  }
  if (node.type === 'ArrayExpression') {
    return node.elements.map((el) => evalStaticValue(el, constMap));
  }
  if (node.type === 'ObjectExpression') {
    const obj = {};
    for (const prop of node.properties) {
      if (prop.type !== 'ObjectProperty') continue;
      const k = prop.key.type === 'Identifier' ? prop.key.name : prop.key.value;
      const v = evalStaticValue(prop.value, constMap);
      if (k !== undefined && v !== undefined) obj[k] = v;
    }
    return obj;
  }
  return undefined;
}

function getProp(objNode, propName) {
  if (!objNode || objNode.type !== 'ObjectExpression') return null;
  for (const p of objNode.properties) {
    if (p.type !== 'ObjectProperty' && p.type !== 'ObjectMethod') continue;
    const keyName = p.key.type === 'Identifier' ? p.key.name : p.key.value;
    if (keyName === propName) return p;
  }
  return null;
}

function extractLegacyCommonPaths(consoleRoot) {
  const file = path.join(consoleRoot, 'src/utils/commonMenu.js');
  const code = fs.readFileSync(file, 'utf8');
  const ast = parseJs(code, file);
  const rel = toPosixRel(consoleRoot, file);
  const result = {};
  traverse(ast, {
    VariableDeclarator(p) {
      if (p.node.id.type === 'Identifier' && p.node.id.name === 'legacyCommonPaths' && p.node.init?.type === 'ObjectExpression') {
        for (const prop of p.node.init.properties) {
          if (prop.type !== 'ObjectProperty') continue;
          const k = prop.key.type === 'StringLiteral' ? prop.key.value : prop.key.name;
          const v = evalStaticValue(prop.value);
          if (k && typeof v === 'string') {
            result[k] = { target: v, evidence: makeEvidence(rel, prop.loc) };
          }
        }
      }
    },
  });
  return result;
}

function extractPermissionFacts(consoleRoot) {
  const file = path.join(consoleRoot, 'src/permission.js');
  const code = fs.readFileSync(file, 'utf8');
  const ast = parseJs(code, file);
  const rel = toPosixRel(consoleRoot, file);
  const facts = {
    whiteList: [],
    whiteListEvidence: null,
    productNot: [],
    productNotEvidence: null,
    activityHardcodedHiddenPaths: [],
    activityHardcodedHiddenEvidence: null,
  };

  traverse(ast, {
    VariableDeclarator(p) {
      if (p.node.id.type !== 'Identifier') return;
      if (p.node.id.name === 'whiteList' && p.node.init?.type === 'ArrayExpression') {
        facts.whiteList = p.node.init.elements.map((e) => evalStaticValue(e)).filter(Boolean);
        facts.whiteListEvidence = makeEvidence(rel, p.node.loc);
      } else if (p.node.id.name === 'productNot' && p.node.init?.type === 'ArrayExpression') {
        facts.productNot = p.node.init.elements.map((e) => evalStaticValue(e)).filter(Boolean);
        facts.productNotEvidence = makeEvidence(rel, p.node.loc);
      } else if (p.node.id.name === 'hiddenPaths' && p.node.init?.type === 'ArrayExpression') {
        facts.activityHardcodedHiddenPaths = p.node.init.elements.map((e) => evalStaticValue(e)).filter(Boolean);
        facts.activityHardcodedHiddenEvidence = makeEvidence(rel, p.node.loc);
      }
    },
  });
  return facts;
}

function resolveComponentExpr(consoleRoot, routerAbs, expr, staticImports, code) {
  if (!expr) return { componentFile: null, rawComponent: null };
  if (expr.type === 'Identifier') {
    const spec = staticImports[expr.name];
    return {
      componentFile: spec ? resolveImportPath(consoleRoot, routerAbs, spec) : null,
      rawComponent: expr.name,
    };
  }
  // () => import('@/views/...') or () => ({ component: import(...) })
  let importSpec = null;
  function findImport(node) {
    if (!node || typeof node !== 'object' || importSpec) return;
    if (node.type === 'CallExpression' && node.callee?.type === 'Import' && node.arguments?.[0]?.type === 'StringLiteral') {
      importSpec = node.arguments[0].value;
      return;
    }
    if (node.type === 'CallExpression' && node.callee?.type === 'Identifier' && node.callee.name === 'require') {
      const arg0 = node.arguments?.[0];
      if (arg0?.type === 'ArrayExpression' && arg0.elements?.[0]?.type === 'StringLiteral') {
        importSpec = arg0.elements[0].value;
        return;
      }
      if (arg0?.type === 'StringLiteral') {
        importSpec = arg0.value;
        return;
      }
    }
    for (const k of Object.keys(node)) {
      if (k === 'loc' || k === 'start' || k === 'end') continue;
      const child = node[k];
      if (Array.isArray(child)) child.forEach(findImport);
      else if (child && typeof child === 'object' && child.type) findImport(child);
    }
  }
  findImport(expr);
  return {
    componentFile: importSpec ? resolveImportPath(consoleRoot, routerAbs, importSpec) : null,
    rawComponent: importSpec || code.slice(expr.start, expr.end),
  };
}

function joinRoutePath(parentFullPath, rawPath) {
  if (!rawPath) return parentFullPath || '/';
  if (rawPath.startsWith('/')) return rawPath;
  if (!parentFullPath || parentFullPath === '/') return '/' + rawPath;
  return parentFullPath.replace(/\/+$/, '') + '/' + rawPath.replace(/^\/+/, '');
}

function makePageId(routerMapKind, fullPath, usedIds) {
  let clean = fullPath.replace(/^\/+/, '').replace(/[^a-zA-Z0-9_]+/g, '__') || 'root';
  if (routerMapKind === 'constantRouterMap' && !clean.startsWith('constant__')) {
    clean = `constant__${clean}`;
  }
  if (!usedIds.has(clean)) {
    usedIds.add(clean);
    return clean;
  }
  let idx = 2;
  while (usedIds.has(`${clean}__${idx}`)) idx += 1;
  const unique = `${clean}__${idx}`;
  usedIds.add(unique);
  return unique;
}

function parseRouter(consoleRoot = DEFAULT_CONSOLE_ROOT) {
  const routerAbs = path.join(consoleRoot, 'src/router/index.js');
  const routerRel = toPosixRel(consoleRoot, routerAbs);
  const code = fs.readFileSync(routerAbs, 'utf8');
  const ast = parseJs(code, routerAbs);

  const staticImports = {};
  const legacyCommonPaths = extractLegacyCommonPaths(consoleRoot);
  const permFacts = extractPermissionFacts(consoleRoot);

  traverse(ast, {
    ImportDeclaration(p) {
      for (const s of p.node.specifiers) {
        if (s.type === 'ImportDefaultSpecifier' || s.type === 'ImportSpecifier') {
          staticImports[s.local.name] = p.node.source.value;
        }
      }
    },
  });

  const routes = [];
  const usedIds = new Set();
  const warnings = [];

  function visitRouteArray(arrayNode, routerMapKind, parentCtx = null) {
    if (!arrayNode || arrayNode.type !== 'ArrayExpression') return;

    for (const el of arrayNode.elements) {
      if (!el) continue;

      // Handle ...Object.keys(legacyCommonPaths).map(...)
      if (el.type === 'SpreadElement') {
        const snippet = code.slice(el.start, el.end);
        if (snippet.includes('legacyCommonPaths')) {
          for (const [legacyPath, info] of Object.entries(legacyCommonPaths)) {
            const pageId = makePageId(routerMapKind, legacyPath, usedIds);
            routes.push({
              pageId,
              routeKind: 'redirect',
              routerMapKind,
              menuDomain: 'constant',
              rawPath: legacyPath,
              fullPath: legacyPath,
              routeName: null,
              menuTrail: [],
              componentFile: null,
              rawComponent: null,
              redirectTarget: info.target,
              hiddenInMenu: true,
              keepAlive: false,
              isWhiteList: permFacts.whiteList.includes(legacyPath),
              isIframeEntry: legacyPath.includes('iframe'),
              adminPermLevel: null,
              inheritedAdminPermLevel: null,
              hardcodedHiddenByPermissionJs: false,
              meta: { hidden: true },
              hasChildren: false,
              evidence: [makeEvidence(routerRel, el.loc), info.evidence],
            });
          }
        } else {
          warnings.push({ code: 'UNRESOLVED_ROUTE_SPREAD', evidence: makeEvidence(routerRel, el.loc), snippet });
        }
        continue;
      }

      if (el.type !== 'ObjectExpression') {
        warnings.push({ code: 'NON_OBJECT_ROUTE_ELEMENT', evidence: makeEvidence(routerRel, el.loc) });
        continue;
      }

      const pathProp = getProp(el, 'path');
      const nameProp = getProp(el, 'name');
      const compProp = getProp(el, 'component');
      const redirectProp = getProp(el, 'redirect');
      const metaProp = getProp(el, 'meta');
      const childrenProp = getProp(el, 'children');

      const rawPath = pathProp ? evalStaticValue(pathProp.value) : null;
      if (typeof rawPath !== 'string') {
        warnings.push({ code: 'MISSING_OR_DYNAMIC_ROUTE_PATH', evidence: makeEvidence(routerRel, el.loc) });
        continue;
      }

      const fullPath = parentCtx ? joinRoutePath(parentCtx.fullPath, rawPath) : rawPath;
      const routeName = nameProp ? evalStaticValue(nameProp.value) ?? null : null;
      const meta = (metaProp && evalStaticValue(metaProp.value)) || {};
      const { componentFile, rawComponent } = compProp
        ? resolveComponentExpr(consoleRoot, routerAbs, compProp.value, staticImports, code)
        : { componentFile: null, rawComponent: null };

      let redirectTarget = null;
      if (redirectProp) {
        const evalRedir = evalStaticValue(redirectProp.value);
        redirectTarget = typeof evalRedir === 'string' ? evalRedir : code.slice(redirectProp.value.start, redirectProp.value.end);
      }

      const hasChildren = Boolean(childrenProp && childrenProp.value?.type === 'ArrayExpression' && childrenProp.value.elements.length > 0);

      let routeKind;
      if (!componentFile && redirectTarget) {
        routeKind = 'redirect';
      } else if (hasChildren) {
        routeKind = 'layout';
      } else if (componentFile) {
        routeKind = 'page';
      } else if (redirectTarget) {
        routeKind = 'redirect';
      } else {
        routeKind = 'layout';
        warnings.push({ code: 'ROUTE_WITHOUT_COMPONENT_OR_REDIRECT', fullPath, evidence: makeEvidence(routerRel, el.loc) });
      }

      const menuDomain = routerMapKind === 'constantRouterMap'
        ? 'constant'
        : (parentCtx ? parentCtx.menuDomain : fullPath.replace(/^\/+/, '').split('/')[0] || 'root');

      const menuTrail = [
        ...(parentCtx ? parentCtx.menuTrail : []),
        ...(meta.title ? [String(meta.title)] : []),
      ];

      const ownAdminPerm = typeof meta.adminPerm === 'number' ? meta.adminPerm : null;
      const inheritedAdminPerm = ownAdminPerm ?? (parentCtx ? parentCtx.inheritedAdminPermLevel : null);

      const hardcodedHidden = Boolean(
        menuDomain === 'activitySet' &&
        parentCtx &&
        permFacts.activityHardcodedHiddenPaths.includes(rawPath)
      );

      const pageId = makePageId(routerMapKind, fullPath, usedIds);
      const record = {
        pageId,
        routeKind,
        routerMapKind,
        menuDomain,
        rawPath,
        fullPath,
        routeName,
        menuTrail,
        componentFile,
        rawComponent,
        redirectTarget,
        hiddenInMenu: Boolean(meta.hidden) || hardcodedHidden,
        keepAlive: Boolean(meta.keepAlive),
        isWhiteList: permFacts.whiteList.includes(fullPath),
        isIframeEntry: fullPath.includes('iframe') || fullPath === '/subFormList',
        adminPermLevel: ownAdminPerm,
        inheritedAdminPermLevel: inheritedAdminPerm,
        hardcodedHiddenByPermissionJs: hardcodedHidden,
        meta,
        hasChildren,
        evidence: [makeEvidence(routerRel, el.loc)],
      };
      routes.push(record);

      if (hasChildren) {
        visitRouteArray(childrenProp.value, routerMapKind, {
          fullPath,
          menuDomain,
          menuTrail,
          inheritedAdminPermLevel: inheritedAdminPerm,
        });
      }
    }
  }

  traverse(ast, {
    VariableDeclarator(p) {
      if (p.node.id.type !== 'Identifier') return;
      if (p.node.id.name === 'constantRouterMap' || p.node.id.name === 'asyncRouterMap') {
        visitRouteArray(p.node.init, p.node.id.name, null);
      }
    },
  });

  // Check whiteList paths not found in router/index.js
  const registeredPaths = new Set(routes.map((r) => r.fullPath));
  const unregisteredWhiteList = permFacts.whiteList.filter((w) => !registeredPaths.has(w));

  const counts = {
    total: routes.length,
    page: routes.filter((r) => r.routeKind === 'page').length,
    layout: routes.filter((r) => r.routeKind === 'layout').length,
    redirect: routes.filter((r) => r.routeKind === 'redirect').length,
    withRedirectTarget: routes.filter((r) => r.redirectTarget !== null).length,
    resolvedComponents: routes.filter((r) => r.componentFile !== null).length,
    unresolvedPageComponents: routes.filter((r) => r.routeKind === 'page' && !r.componentFile).length,
  };

  return {
    schemaVersion: 'frontend-router-ir/0.1',
    counts,
    permissionFacts: {
      ...permFacts,
      unregisteredWhiteList,
    },
    warnings,
    routes,
  };
}

if (require.main === module) {
  const outPath = process.argv[2];
  const res = parseRouter(DEFAULT_CONSOLE_ROOT);
  if (outPath) {
    fs.mkdirSync(path.dirname(outPath), { recursive: true });
    fs.writeFileSync(outPath, JSON.stringify(res, null, 2), 'utf8');
  }
  console.log(JSON.stringify({ counts: res.counts, unregisteredWhiteList: res.permissionFacts.unregisteredWhiteList, warningsCount: res.warnings.length }, null, 2));
}

module.exports = { parseRouter };
