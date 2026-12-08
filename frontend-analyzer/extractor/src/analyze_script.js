const path = require('path');
const traverse = require('@babel/traverse').default;
const { parseJs, makeEvidence, resolveImportPath } = require('./common');
const { parseHttpCallFromNode } = require('./parse_api_modules');
const { queryArguments } = require('./url_query');

function getStaticKey(node) {
  if (!node) return null;
  if (node.type === 'Identifier') return node.name;
  if (node.type === 'StringLiteral' || node.type === 'NumericLiteral') return String(node.value);
  return null;
}

function getStringLiteral(node) {
  if (!node) return null;
  if (node.type === 'StringLiteral') return node.value;
  if (node.type === 'TemplateLiteral' && node.expressions.length === 0) {
    return node.quasis.map((q) => q.value.cooked).join('');
  }
  return null;
}

function extractObjKeysInScope(node, scope, callPos = Infinity, seen = new Set()) {
  if (!node) return [];
  if (node.type === 'ObjectExpression') {
    const keys = [];
    for (const p of node.properties) {
      if (p.type === 'ObjectProperty') {
        const k = getStaticKey(p.key);
        if (k) keys.push(k);
      } else if (p.type === 'SpreadElement' && p.argument) {
        keys.push(...extractObjKeysInScope(p.argument, scope, callPos, seen));
      }
    }
    return [...new Set(keys)];
  }
  if (node.type === 'Identifier' && scope) {
    const binding = scope.getBinding(node.name);
    if (!binding || !binding.path || seen.has(binding.path.node)) return [];
    seen.add(binding.path.node);
    const keys = [];
    const decl = binding.path.node;
    if (decl.type === 'VariableDeclarator' && decl.init) {
      keys.push(...extractObjKeysInScope(decl.init, binding.path.scope, callPos, seen));
    }
    // Also capture direct property mutations on the same scoped binding before the call site (e.g. params.page = 1)
    for (const refPath of binding.referencePaths || []) {
      if (refPath.node.start >= callPos) continue;
      const parent = refPath.parentPath?.node;
      const grand = refPath.parentPath?.parentPath?.node;
      if (
        parent?.type === 'MemberExpression' &&
        parent.object === refPath.node &&
        !parent.computed &&
        grand?.type === 'AssignmentExpression' &&
        grand.left === parent
      ) {
        const propKey = getStaticKey(parent.property);
        if (propKey) keys.push(propKey);
      }
    }
    return [...new Set(keys)];
  }
  return [];
}

function findEnclosingMethodOrHook(nodePath) {
  let cur = nodePath.parentPath;
  while (cur) {
    const n = cur.node;
    if (n.type === 'ObjectMethod') {
      const k = getStaticKey(n.key);
      if (k) return { name: k, fnPath: cur };
    }
    if (n.type === 'ObjectProperty' && (n.value?.type === 'FunctionExpression' || n.value?.type === 'ArrowFunctionExpression')) {
      const k = getStaticKey(n.key);
      if (k) return { name: k, fnPath: cur.get('value') };
    }
    if (n.type === 'FunctionDeclaration' && n.id) {
      return { name: n.id.name, fnPath: cur };
    }
    if (n.type === 'VariableDeclarator' && n.id?.type === 'Identifier' && (n.init?.type === 'ArrowFunctionExpression' || n.init?.type === 'FunctionExpression')) {
      return { name: n.id.name, fnPath: cur.get('init') };
    }
    cur = cur.parentPath;
  }
  return { name: '<top_level>', fnPath: null };
}

function extractLocalInvocationGuard(callPath, fnPath, code) {
  const guards = [];
  let cur = callPath.parentPath;
  while (cur && cur !== fnPath) {
    const n = cur.node;
    if (n.type === 'IfStatement') {
      const testCode = code.slice(n.test.start, n.test.end).replace(/\s+/g, ' ').trim();
      const inAlternate = cur.get('alternate')?.isAncestor(callPath) || cur.get('alternate') === callPath;
      guards.unshift(inAlternate ? `else of if (${testCode})` : `if (${testCode})`);
    } else if (n.type === 'BlockStatement' && cur.parentPath === fnPath) {
      // Check preceding early-return if statements in method body
      const body = n.body || [];
      let callStmtIdx = -1;
      for (let i = 0; i < body.length; i += 1) {
        const st = body[i];
        if (st.start <= callPath.node.start && st.end >= callPath.node.end) {
          callStmtIdx = i;
          break;
        }
      }
      if (callStmtIdx > 0) {
        const earlyGuards = [];
        for (let i = Math.max(0, callStmtIdx - 4); i < callStmtIdx; i += 1) {
          const st = body[i];
          if (st.type === 'IfStatement') {
            const cons = st.consequent;
            const hasReturn =
              cons.type === 'ReturnStatement' ||
              (cons.type === 'BlockStatement' && cons.body.some((b) => b.type === 'ReturnStatement'));
            if (hasReturn) {
              const snippet = code.slice(st.start, Math.min(st.end, st.start + 120)).replace(/\s+/g, ' ').trim();
              earlyGuards.push(snippet);
            }
          }
        }
        if (earlyGuards.length > 0) {
          guards.unshift(...earlyGuards.slice(-2));
        }
      }
    }
    cur = cur.parentPath;
  }
  if (guards.length === 0) return null;
  const joined = guards.slice(-2).join(' ; ');
  return joined.length > 180 ? `${joined.slice(0, 177)}...` : joined;
}

function collectResponseFieldAccesses(callPath, fnPath, relPath, lineOffset, unwrappedByResFn) {
  const fields = [];
  const seen = new Set();

  function addField(fieldPath, loc) {
    if (!fieldPath) return;
    // Ignore Promise/Object/Array built-ins & envelope fields
    const root = fieldPath.split('.')[0];
    if (['errno', 'errmsg', 'then', 'catch', 'finally', 'length', 'map', 'forEach', 'filter', 'find', 'some', 'every', 'slice', 'push', 'splice', 'join', 'toString', 'hasOwnProperty'].includes(root)) {
      return;
    }
    const key = `${fieldPath}@${loc?.start?.line || 0}`;
    if (seen.has(key)) return;
    seen.add(key);
    fields.push({
      accessedPath: fieldPath,
      evidence: makeEvidence(relPath, loc, lineOffset),
    });
  }

  function scanVarAccesses(scopePath, varName, startsUnwrapped, afterPos = 0, targetBinding = null) {
    if (!scopePath || !varName) return;
    let isUnwrapped = startsUnwrapped;
    const aliases = new Map(); // aliasBinding -> ''
    const unwrapRhsNodes = new Set(); // skip res.data on RHS of `res = res.data || {}` or `const d = res.data`

    function matchesTargetVar(identNode, curScope) {
      if (!identNode || identNode.type !== 'Identifier' || identNode.name !== varName) return false;
      if (!targetBinding) return true;
      return curScope?.getBinding(varName) === targetBinding;
    }

    function isSelfUnwrapAssign(ap) {
      const node = ap.node;
      if (!matchesTargetVar(node.left, ap.scope)) return null;
      const rhs = node.right;
      const expr = rhs.type === 'LogicalExpression' ? rhs.left : rhs;
      if (
        (expr.type === 'MemberExpression' || expr.type === 'OptionalMemberExpression') &&
        matchesTargetVar(expr.object, ap.scope) &&
        getStaticKey(expr.property) === 'data'
      ) {
        return expr;
      }
      return null;
    }

    const savedUnwrappedByBlock = new Map();

    scopePath.traverse({
      BlockStatement: {
        enter(bp) {
          if (bp.parentPath?.node?.type === 'IfStatement') {
            savedUnwrappedByBlock.set(bp.node, isUnwrapped);
          }
        },
        exit(bp) {
          if (savedUnwrappedByBlock.has(bp.node)) {
            isUnwrapped = savedUnwrappedByBlock.get(bp.node);
            savedUnwrappedByBlock.delete(bp.node);
          }
        },
      },
      AssignmentExpression: {
        enter(ap) {
          if (ap.node.start < afterPos) return;
          const expr = isSelfUnwrapAssign(ap);
          if (expr) unwrapRhsNodes.add(expr);
        },
        exit(ap) {
          if (ap.node.start < afterPos) return;
          if (isSelfUnwrapAssign(ap)) {
            isUnwrapped = true;
          }
        },
      },
      VariableDeclarator(vp) {
        if (vp.node.start < afterPos || vp.node.id.type !== 'Identifier' || !vp.node.init) return;
        const init = vp.node.init.type === 'LogicalExpression' ? vp.node.init.left : vp.node.init;
        if (
          (init.type === 'MemberExpression' || init.type === 'OptionalMemberExpression') &&
          matchesTargetVar(init.object, vp.scope) &&
          getStaticKey(init.property) === 'data'
        ) {
          unwrapRhsNodes.add(init);
          const aliasBinding = vp.scope?.getBinding(vp.node.id.name);
          if (aliasBinding) aliases.set(aliasBinding, '');
        }
      },
      MemberExpression(mp) {
        if (mp.node.start < afterPos || mp.node.computed || unwrapRhsNodes.has(mp.node)) return;
        if (mp.parentPath?.node?.type === 'MemberExpression' && mp.parentPath.node.object === mp.node) return;
        const parts = [];
        let cur = mp.node;
        while (cur && (cur.type === 'MemberExpression' || cur.type === 'OptionalMemberExpression')) {
          if (cur.computed) return;
          const k = getStaticKey(cur.property);
          if (!k) return;
          parts.unshift(k);
          cur = cur.object;
        }
        if (cur?.type !== 'Identifier') return;
        if (matchesTargetVar(cur, mp.scope)) {
          if (isUnwrapped) {
            addField(parts.join('.'), mp.node.loc);
          } else if (parts[0] === 'data' && parts.length >= 2) {
            addField(parts.slice(1).join('.'), mp.node.loc);
          }
        } else {
          const curBinding = mp.scope?.getBinding(cur.name);
          if (curBinding && aliases.has(curBinding)) {
            addField(parts.join('.'), mp.node.loc);
          }
        }
      },
      OptionalMemberExpression(mp) {
        if (mp.node.start < afterPos || mp.node.computed || unwrapRhsNodes.has(mp.node)) return;
        if (
          (mp.parentPath?.node?.type === 'OptionalMemberExpression' || mp.parentPath?.node?.type === 'MemberExpression') &&
          mp.parentPath.node.object === mp.node
        ) {
          return;
        }
        const parts = [];
        let cur = mp.node;
        while (cur && (cur.type === 'MemberExpression' || cur.type === 'OptionalMemberExpression')) {
          if (cur.computed) return;
          const k = getStaticKey(cur.property);
          if (!k) return;
          parts.unshift(k);
          cur = cur.object;
        }
        if (cur?.type !== 'Identifier') return;
        if (matchesTargetVar(cur, mp.scope)) {
          if (isUnwrapped) {
            addField(parts.join('.'), mp.node.loc);
          } else if (parts[0] === 'data' && parts.length >= 2) {
            addField(parts.slice(1).join('.'), mp.node.loc);
          }
        } else {
          const curBinding = mp.scope?.getBinding(cur.name);
          if (curBinding && aliases.has(curBinding)) {
            addField(parts.join('.'), mp.node.loc);
          }
        }
      },
    });
  }

  // Case A: const res = await apiFn(...) or res = await apiFn(...)
  let targetPath = callPath;
  if (targetPath.parentPath?.node?.type === 'CallExpression') {
    const pCallee = targetPath.parentPath.node.callee;
    if (pCallee.type === 'MemberExpression' && getStaticKey(pCallee.property) === 'resFn') {
      targetPath = targetPath.parentPath;
    }
  }
  if (targetPath.parentPath?.node?.type === 'AwaitExpression') {
    const awaitPath = targetPath.parentPath;
    if (awaitPath.parentPath?.node?.type === 'VariableDeclarator' && awaitPath.parentPath.node.id.type === 'Identifier') {
      const vn = awaitPath.parentPath.node.id.name;
      const vb = awaitPath.parentPath.scope?.getBinding(vn) || null;
      scanVarAccesses(fnPath, vn, unwrappedByResFn, awaitPath.node.end, vb);
    } else if (awaitPath.parentPath?.node?.type === 'AssignmentExpression' && awaitPath.parentPath.node.left.type === 'Identifier') {
      const vn = awaitPath.parentPath.node.left.name;
      const vb = awaitPath.parentPath.scope?.getBinding(vn) || null;
      scanVarAccesses(fnPath, vn, unwrappedByResFn, awaitPath.node.end, vb);
    }
  }

  // Case B: apiFn(...).then(res => { ... })
  if (
    targetPath.parentPath?.node?.type === 'MemberExpression' &&
    getStaticKey(targetPath.parentPath.node.property) === 'then' &&
    targetPath.parentPath.parentPath?.node?.type === 'CallExpression'
  ) {
    const thenCall = targetPath.parentPath.parentPath;
    const cb = thenCall.get('arguments.0');
    if (cb && (cb.node?.type === 'ArrowFunctionExpression' || cb.node?.type === 'FunctionExpression')) {
      const p0 = cb.node.params?.[0];
      if (p0?.type === 'Identifier') {
        const vb = cb.scope?.getBinding(p0.name) || null;
        scanVarAccesses(cb, p0.name, unwrappedByResFn, 0, vb);
      }
    }
  }

  return fields;
}

function analyzeScriptAst(code, absFile, relPath, consoleRoot, envProd, lineOffset = 0) {
  const ast = parseJs(code, absFile);

  const imports = [];
  const apiImportMap = {}; // localName -> { apiExportRef, file, exportName }
  const vueImportMap = {}; // localName -> resolvedFile
  const otherImportMap = {}; // localName -> resolvedFile
  const localStrings = {};
  const localUrlHelpers = {}; // helperName -> { paramName, returnNode }
  const decoratorWrappers = {}; // wrappedFnVar -> originalApiLocalName

  const optionsMeta = {
    name: null,
    mixins: [],
    components: {},
    props: [],
    emits: [],
  };
  const routeInputs = { query: [], params: [] };
  const apiCallSites = [];
  const methodCallArgs = {}; // methodName -> [argLiterals...]
  const refMethodCalls = [];
  const globalDrawerCalls = [];
  const outboundNavigations = [];
  const stateAndStorage = {
    vuexReads: [],
    vuexWrites: [],
    storageReads: [],
    storageWrites: [],
    busEmits: [],
    busListens: [],
  };
  const formValidationRules = [];
  const externalCapabilities = [];
  const scriptFeatureFlags = [];
  const staticEnums = [];

  // Pass 1: imports, top-level strings, URL helpers (e.g. certAutoForNodeApiUrl), RequestCacheDecorator
  traverse(ast, {
    ImportDeclaration(p) {
      const spec = p.node.source.value;
      const resolved = resolveImportPath(consoleRoot, absFile, spec);
      for (const s of p.node.specifiers) {
        const local = s.local.name;
        const imported = s.type === 'ImportDefaultSpecifier' ? 'default'
          : (s.type === 'ImportNamespaceSpecifier' ? '*' : getStaticKey(s.imported));
        imports.push({ local, imported, spec, resolved, evidence: makeEvidence(relPath, p.node.loc, lineOffset) });
        if (resolved) {
          if (resolved.startsWith('src/api/') && resolved.endsWith('.js')) {
            apiImportMap[local] = {
              apiExportRef: imported === '*' ? `${resolved}#*` : `${resolved}#${imported}`,
              file: resolved,
              exportName: imported,
            };
          } else if (resolved.endsWith('.vue')) {
            vueImportMap[local] = resolved;
          } else {
            otherImportMap[local] = resolved;
          }
        }
      }
    },
    VariableDeclarator(p) {
      if (p.node.id.type !== 'Identifier') return;
      const name = p.node.id.name;
      if (p.node.init?.type === 'StringLiteral') {
        localStrings[name] = p.node.init.value;
      } else if (
        p.node.init?.type === 'CallExpression' &&
        p.node.init.callee.type === 'Identifier' &&
        p.node.init.callee.name === 'RequestCacheDecorator' &&
        p.node.init.arguments?.[0]?.type === 'Identifier'
      ) {
        decoratorWrappers[name] = p.node.init.arguments[0].name;
      } else if (
        (p.node.init?.type === 'ArrayExpression' || p.node.init?.type === 'ObjectExpression') &&
        p.parentPath?.parentPath?.node?.type === 'ExportNamedDeclaration'
      ) {
        // Exported static enum arrays in constants/*.js
        if (p.node.init.type === 'ArrayExpression') {
          const entries = [];
          for (const el of p.node.init.elements) {
            if (el?.type !== 'ObjectExpression') continue;
            let val = null;
            let lbl = null;
            for (const prop of el.properties) {
              if (prop.type !== 'ObjectProperty') continue;
              const k = getStaticKey(prop.key);
              if (['value', 'id', 'code', 'key', 'type', 'status'].includes(k)) {
                if (prop.value.type === 'NumericLiteral' || prop.value.type === 'StringLiteral' || prop.value.type === 'BooleanLiteral') {
                  val = prop.value.value;
                }
              } else if (['label', 'name', 'text', 'title'].includes(k)) {
                const s = getStringLiteral(prop.value);
                if (s) lbl = s;
              }
            }
            if (val !== null && lbl) entries.push({ value: val, label: lbl });
          }
          if (entries.length >= 2) {
            staticEnums.push({
              fieldHint: name,
              entries,
              evidence: [makeEvidence(relPath, p.node.loc, lineOffset)],
            });
          }
        }
      }
    },
    FunctionDeclaration(p) {
      // Detect local URL helper like certAutoForNodeApiUrl(path) { ... return `${config.cert_auto_for_node_java_base}/server${p}` }
      if (!p.node.id || p.node.params.length !== 1 || p.node.params[0].type !== 'Identifier') return;
      const fnName = p.node.id.name;
      const paramName = p.node.params[0].name;
      const body = p.node.body?.body || [];
      for (const st of body) {
        if (st.type === 'ReturnStatement' && st.argument) {
          const retCode = code.slice(st.argument.start, st.argument.end);
          if (retCode.includes('cert_auto_for_node_java_base') || retCode.includes('resource_url') || retCode.includes('inner_root_url') || retCode.includes('VUE_APP_')) {
            localUrlHelpers[fnName] = { paramName, retCode };
          }
        }
      }
    },
  });

  // Pass 2: Extract Vue export default options (name, mixins, components, props, data.rules)
  function extractVueOptionsObject(objNode) {
    if (!objNode || objNode.type !== 'ObjectExpression') return;
    for (const prop of objNode.properties) {
      if (prop.type !== 'ObjectProperty' && prop.type !== 'ObjectMethod') continue;
      const k = getStaticKey(prop.key);
      if (k === 'name' && prop.type === 'ObjectProperty') {
        optionsMeta.name = getStringLiteral(prop.value);
      } else if (k === 'mixins' && prop.type === 'ObjectProperty' && prop.value.type === 'ArrayExpression') {
        for (const el of prop.value.elements) {
          if (el?.type === 'Identifier' && otherImportMap[el.name]) {
            optionsMeta.mixins.push({
              mixinPath: otherImportMap[el.name],
              scope: 'local',
              evidence: [makeEvidence(relPath, el.loc, lineOffset)],
            });
          }
        }
      } else if (k === 'components' && prop.type === 'ObjectProperty' && prop.value.type === 'ObjectExpression') {
        for (const cp of prop.value.properties) {
          if (cp.type !== 'ObjectProperty') continue;
          const compTag = getStaticKey(cp.key);
          const localRef = cp.value.type === 'Identifier' ? cp.value.name : null;
          const resolved = localRef ? (vueImportMap[localRef] || otherImportMap[localRef] || null) : null;
          if (compTag && resolved) {
            optionsMeta.components[compTag] = { filePath: resolved, evidence: makeEvidence(relPath, cp.loc, lineOffset) };
          }
        }
      } else if (k === 'props' && prop.type === 'ObjectProperty') {
        if (prop.value.type === 'ArrayExpression') {
          for (const el of prop.value.elements) {
            const pn = getStringLiteral(el);
            if (pn) optionsMeta.props.push({ name: pn, typeHint: null, required: false, defaultSummary: null });
          }
        } else if (prop.value.type === 'ObjectExpression') {
          for (const pp of prop.value.properties) {
            if (pp.type !== 'ObjectProperty') continue;
            const pn = getStaticKey(pp.key);
            if (!pn) continue;
            let typeHint = null;
            let required = false;
            let defaultSummary = null;
            if (pp.value.type === 'Identifier') {
              typeHint = pp.value.name;
            } else if (pp.value.type === 'ArrayExpression') {
              typeHint = code.slice(pp.value.start, pp.value.end);
            } else if (pp.value.type === 'ObjectExpression') {
              for (const sub of pp.value.properties) {
                if (sub.type !== 'ObjectProperty') continue;
                const sk = getStaticKey(sub.key);
                if (sk === 'type') typeHint = code.slice(sub.value.start, sub.value.end);
                if (sk === 'required' && sub.value.type === 'BooleanLiteral') required = sub.value.value;
                if (sk === 'default') defaultSummary = code.slice(sub.value.start, Math.min(sub.value.end, sub.value.start + 60));
              }
            }
            optionsMeta.props.push({ name: pn, typeHint, required, defaultSummary });
          }
        }
      } else if (k === 'data') {
        // Look for rules: { field: [...] } inside data() return object
        const fnBody = prop.type === 'ObjectMethod' ? prop.body : prop.value?.body;
        if (fnBody?.type === 'BlockStatement') {
          for (const st of fnBody.body) {
            if (st.type === 'ReturnStatement' && st.argument?.type === 'ObjectExpression') {
              for (const dp of st.argument.properties) {
                if (dp.type !== 'ObjectProperty') continue;
                const dk = getStaticKey(dp.key);
                if (dk && /rules$/i.test(dk) && dp.value.type === 'ObjectExpression') {
                  for (const rp of dp.value.properties) {
                    if (rp.type !== 'ObjectProperty') continue;
                    const field = getStaticKey(rp.key);
                    if (!field) continue;
                    const rawRule = code.slice(rp.value.start, rp.value.end).replace(/\s+/g, ' ').trim();
                    formValidationRules.push({
                      field,
                      rulesSummary: rawRule.length > 160 ? `${rawRule.slice(0, 157)}...` : rawRule,
                      evidence: [makeEvidence(relPath, rp.loc, lineOffset)],
                    });
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  traverse(ast, {
    ExportDefaultDeclaration(p) {
      if (p.node.declaration?.type === 'ObjectExpression') {
        extractVueOptionsObject(p.node.declaration);
      } else if (p.node.declaration?.type === 'Identifier') {
        const binding = p.scope.getBinding(p.node.declaration.name);
        if (binding?.path?.node?.type === 'VariableDeclarator' && binding.path.node.init?.type === 'ObjectExpression') {
          extractVueOptionsObject(binding.path.node.init);
        }
      }
    },
  });

  // Helper to resolve custom URL helper calls like certAutoForNodeApiUrl('/cert/certDetail')
  function tryRewriteUrlHelper(callNode) {
    if (callNode.callee.type !== 'MemberExpression' || !callNode.arguments?.[0]) return null;
    const arg0 = callNode.arguments[0];
    if (arg0.type !== 'CallExpression' || arg0.callee.type !== 'Identifier') return null;
    const helper = localUrlHelpers[arg0.callee.name];
    if (!helper) return null;
    const innerArg = arg0.arguments?.[0] ? getStringLiteral(arg0.arguments[0]) : null;
    if (!innerArg) return null;
    const cleanP = innerArg.startsWith('/') ? innerArg : `/${innerArg}`;
    if (helper.retCode.includes('cert_auto_for_node_java_base') && helper.retCode.includes('/server')) {
      return {
        effectiveRequest: {
          httpMethod: getStaticKey(callNode.callee.property)?.toUpperCase() === 'GET' ? 'GET' : 'POST',
          contentType: getStaticKey(callNode.callee.property) === 'get' ? 'query' : 'application/x-www-form-urlencoded',
          baseUrlSource: 'config_cert_auto_java_base',
          resolvedBasePrefix: '',
          requestConfigOverrides: [],
        },
        rawUrlExpr: code.slice(arg0.start, arg0.end),
        normalizedPath: `/server${cleanP}`,
        urlDynamicKind: 'static',
        dynamicParts: [],
        postTransformFn: null,
        evidence: makeEvidence(relPath, callNode.loc, lineOffset),
      };
    }
    return null;
  }

  // Pass 3: Traverse all expressions for API calls, router, store, storage, refs, emits, flags, capabilities
  const seenCallLocs = new Set();

  traverse(ast, {
    CallExpression(p) {
      const node = p.node;
      const callee = node.callee;
      const { name: methodOrHook, fnPath } = findEnclosingMethodOrHook(p);
      const ev = makeEvidence(relPath, node.loc, lineOffset);

      // 1) Check API imported function call (direct, RequestCacheDecorator, namespace, or local conditional/alias binding)
      function resolveDirectApiExpr(expr) {
        if (!expr) return null;
        if (expr.type === 'Identifier') {
          if (apiImportMap[expr.name]) {
            return { apiInfo: apiImportMap[expr.name], cachedByDecorator: false, branchGuard: null };
          }
          if (decoratorWrappers[expr.name] && apiImportMap[decoratorWrappers[expr.name]]) {
            return { apiInfo: apiImportMap[decoratorWrappers[expr.name]], cachedByDecorator: true, branchGuard: null };
          }
          return null;
        }
        if (
          expr.type === 'MemberExpression' &&
          !expr.computed &&
          expr.object.type === 'Identifier' &&
          apiImportMap[expr.object.name]?.exportName === '*'
        ) {
          const propName = getStaticKey(expr.property);
          return {
            apiInfo: {
              apiExportRef: `${apiImportMap[expr.object.name].file}#${propName}`,
              file: apiImportMap[expr.object.name].file,
              exportName: propName,
            },
            cachedByDecorator: false,
            branchGuard: null,
          };
        }
        return null;
      }

      function extractEnclosingIfGuard(nodePath, scopeFnPath) {
        const guards = [];
        let cur = nodePath.parentPath;
        while (cur && cur !== scopeFnPath) {
          const n = cur.node;
          if (n.type === 'IfStatement') {
            const testCode = code.slice(n.test.start, n.test.end).replace(/\s+/g, ' ').trim();
            const inAlternate = cur.get('alternate')?.isAncestor(nodePath) || cur.get('alternate') === nodePath;
            guards.unshift(inAlternate ? `else of if (${testCode})` : `if (${testCode})`);
          }
          cur = cur.parentPath;
        }
        return guards.length > 0 ? guards.join(' ; ') : null;
      }

      function combineGuards(primary, secondary) {
        const seen = new Set();
        const parts = [];
        for (const chunk of [primary, secondary]) {
          if (!chunk) continue;
          for (const seg of chunk.split(' ; ')) {
            const s = seg.trim();
            if (s && !seen.has(s)) {
              seen.add(s);
              parts.push(s);
            }
          }
        }
        if (parts.length === 0) return null;
        const joined = parts.join(' ; ');
        if (joined.length <= 220) return joined;
        // Always keep primary branch selector intact when truncating trailing guards
        if (primary && primary.length < 210) {
          return `${joined.slice(0, 217)}...`;
        }
        return `${joined.slice(0, 217)}...`;
      }

      function resolveApiCandidates(expr, curScope, callPos, depth = 0, seenBindings = new Set()) {
        if (!expr || depth > 5) return [];
        const direct = resolveDirectApiExpr(expr);
        if (direct) return [direct];

        if (expr.type === 'ConditionalExpression') {
          const testCode = code.slice(expr.test.start, expr.test.end).replace(/\s+/g, ' ').trim();
          const consGuard = `if (${testCode})`;
          const altGuard = `else of if (${testCode})`;
          const cons = resolveApiCandidates(expr.consequent, curScope, callPos, depth + 1, seenBindings).map((c) => ({
            ...c,
            branchGuard: combineGuards(consGuard, c.branchGuard),
          }));
          const alt = resolveApiCandidates(expr.alternate, curScope, callPos, depth + 1, seenBindings).map((c) => ({
            ...c,
            branchGuard: combineGuards(altGuard, c.branchGuard),
          }));
          return [...cons, ...alt];
        }

        if (expr.type === 'LogicalExpression' && (expr.operator === '||' || expr.operator === '&&' || expr.operator === '??')) {
          return [
            ...resolveApiCandidates(expr.left, curScope, callPos, depth + 1, seenBindings),
            ...resolveApiCandidates(expr.right, curScope, callPos, depth + 1, seenBindings),
          ];
        }

        if (expr.type === 'Identifier' && curScope) {
          const binding = curScope.getBinding(expr.name);
          if (!binding || !binding.path || seenBindings.has(binding)) return [];
          if (binding.path.node?.type !== 'VariableDeclarator') return [];
          // Restrict to same enclosing function/hook (avoid cross-method aliasing)
          if (fnPath && !binding.path.findParent((anc) => anc === fnPath)) return [];
          const nextSeen = new Set(seenBindings);
          nextSeen.add(binding);
          const out = [];
          if (binding.path.node.init && binding.path.node.start < callPos) {
            const initGuard = extractEnclosingIfGuard(binding.path, fnPath);
            for (const cand of resolveApiCandidates(binding.path.node.init, binding.path.scope, callPos, depth + 1, nextSeen)) {
              out.push({ ...cand, branchGuard: combineGuards(cand.branchGuard, initGuard) });
            }
          }
          for (const vp of binding.constantViolations || []) {
            if (!vp.node || vp.node.start >= callPos) continue;
            if (fnPath && !vp.findParent((anc) => anc === fnPath)) continue;
            if (vp.node.type === 'AssignmentExpression' && vp.node.operator === '=' && vp.node.right) {
              const assignGuard = extractEnclosingIfGuard(vp, fnPath);
              for (const cand of resolveApiCandidates(vp.node.right, vp.scope, callPos, depth + 1, nextSeen)) {
                out.push({ ...cand, branchGuard: combineGuards(assignGuard, cand.branchGuard) });
              }
            }
          }
          return out;
        }

        return [];
      }

      const resolvedApiList = resolveApiCandidates(callee, p.scope, node.start);

      if (resolvedApiList.length > 0) {
        const unwrappedByResFn = Boolean(
          p.parentPath?.node?.type === 'CallExpression' &&
          p.parentPath.node.callee?.type === 'MemberExpression' &&
          getStaticKey(p.parentPath.node.callee.property) === 'resFn'
        );
        const literalArgs = node.arguments.map((a) => {
          const s = getStringLiteral(a);
          if (s !== null) return s;
          if (a.type === 'NumericLiteral') return a.value;
          return null;
        });
        const baseGuard = extractLocalInvocationGuard(p, fnPath, code);
        const reqFields = extractObjKeysInScope(node.arguments[0], p.scope, node.start);
        const respFields = collectResponseFieldAccesses(p, fnPath, relPath, lineOffset, unwrappedByResFn);
        const urlQueryArgs = queryArguments(node.arguments, p.scope);
        for (const { apiInfo, cachedByDecorator, branchGuard } of resolvedApiList) {
          const locKey = `${apiInfo.apiExportRef}@${node.start}`;
          if (!seenCallLocs.has(locKey)) {
            seenCallLocs.add(locKey);
            const guard = combineGuards(branchGuard, baseGuard);
            apiCallSites.push({
              callStyle: relPath.includes('/mixins/') || relPath.includes('Mixin') ? 'mixin_api' : (relPath.startsWith('src/store/') ? 'store_action' : 'api_module'),
              apiExportRef: apiInfo.apiExportRef,
              directHttp: null,
              methodOrHook,
              invocationGuard: guard,
              unwrappedByResFn,
              cachedByDecorator,
              literalArgs,
              ...(urlQueryArgs.length && { urlQueryArgs }),
              requestFieldsPassed: reqFields,
              responseFieldsAccessed: respFields,
              evidence: [ev],
              line: (node.loc?.start?.line || 1) + lineOffset,
            });
            // Track COS upload helper calls as external capability
            if (apiInfo.file === 'src/api/cos.js' && /upload/i.test(apiInfo.exportName || '')) {
              externalCapabilities.push({ kind: 'cos_upload', detail: `调用 ${apiInfo.apiExportRef}`, evidence: [ev] });
            }
          }
        }
        return;
      }

      // 2) Direct HTTP call outside src/api (this.$http.*, http.*, axios(...))
      const rewritten = tryRewriteUrlHelper(node);
      const directParsed = rewritten || parseHttpCallFromNode(node, {}, code, relPath, envProd, localStrings, p.scope);
      if (directParsed) {
        // Fix evidence lineOffset for .vue <script>
        directParsed.evidence = ev;
        const locKey = `direct@${node.start}`;
        if (!seenCallLocs.has(locKey)) {
          seenCallLocs.add(locKey);
          const unwrappedByResFn = Boolean(
            p.parentPath?.node?.type === 'CallExpression' &&
            p.parentPath.node.callee?.type === 'MemberExpression' &&
            getStaticKey(p.parentPath.node.callee.property) === 'resFn'
          );
          const guard = extractLocalInvocationGuard(p, fnPath, code);
          const reqFields = extractObjKeysInScope(node.arguments[1], p.scope, node.start);
          const respFields = collectResponseFieldAccesses(p, fnPath, relPath, lineOffset, unwrappedByResFn);
          apiCallSites.push({
            callStyle: 'direct_http',
            apiExportRef: null,
            directHttp: directParsed,
            methodOrHook,
            invocationGuard: guard,
            unwrappedByResFn,
            cachedByDecorator: false,
            literalArgs: [],
            requestFieldsPassed: reqFields,
            responseFieldsAccessed: respFields,
            evidence: [ev],
            line: (node.loc?.start?.line || 1) + lineOffset,
          });
        }
        return;
      }

      // 3) Internal this.method('Up') calls -> track literal args for suffix_concat expansion
      if (callee.type === 'MemberExpression' && callee.object.type === 'ThisExpression') {
        const mName = getStaticKey(callee.property);
        if (mName) {
          const lits = node.arguments.map((a) => getStringLiteral(a)).filter((v) => v !== null);
          if (lits.length > 0) {
            methodCallArgs[mName] = methodCallArgs[mName] || [];
            methodCallArgs[mName].push(...lits);
          }
          // Global drawerOpen({ type: 'toMember' | 'toUser' | 'toDepart' })
          if (mName === 'drawerOpen' && node.arguments[0]?.type === 'ObjectExpression') {
            for (const dp of node.arguments[0].properties) {
              if (dp.type === 'ObjectProperty' && getStaticKey(dp.key) === 'type') {
                const tVal = getStringLiteral(dp.value);
                if (['toUser', 'toMember', 'toDepart'].includes(tVal)) {
                  globalDrawerCalls.push({ drawerType: tVal, evidence: [ev] });
                }
              }
            }
          }
          // $emit('event', ...)
          if (mName === '$emit') {
            const evtName = getStringLiteral(node.arguments[0]);
            if (evtName) {
              optionsMeta.emits.push({
                eventName: evtName,
                payloadHint: node.arguments[1] ? code.slice(node.arguments[1].start, Math.min(node.arguments[1].end, node.arguments[1].start + 60)) : null,
                evidence: [ev],
              });
            }
          }
        }
      }

      // 4) this.$refs.xxx.open(...) or this.$refs['xxx']?.open(...)
      if (callee.type === 'MemberExpression' || callee.type === 'OptionalMemberExpression') {
        const methodCalled = getStaticKey(callee.property);
        const obj = callee.object;
        if (
          methodCalled &&
          (obj?.type === 'MemberExpression' || obj?.type === 'OptionalMemberExpression') &&
          obj.object?.type === 'MemberExpression' &&
          obj.object.object?.type === 'ThisExpression' &&
          getStaticKey(obj.object.property) === '$refs'
        ) {
          const refName = obj.computed ? getStringLiteral(obj.property) : getStaticKey(obj.property);
          if (refName) {
            refMethodCalls.push({ refName, methodName: methodCalled, methodOrHook, evidence: [ev] });
          }
        }
      }

      // 5) Router navigations: $router.push/replace/resolve/go, window.open
      if (callee.type === 'MemberExpression') {
        const prop = getStaticKey(callee.property);
        const objCode = code.slice(callee.object.start, callee.object.end);
        if ((objCode === 'this.$router' || objCode === 'router') && ['push', 'replace', 'resolve', 'go'].includes(prop)) {
          const a0 = node.arguments[0];
          let targetRaw = null;
          let queryKeys = [];
          if (a0) {
            const s = getStringLiteral(a0);
            if (s) {
              targetRaw = s;
            } else if (a0.type === 'ObjectExpression') {
              for (const rp of a0.properties) {
                if (rp.type !== 'ObjectProperty') continue;
                const rk = getStaticKey(rp.key);
                if (rk === 'path' || rk === 'name') {
                  targetRaw = getStringLiteral(rp.value) || code.slice(rp.value.start, rp.value.end);
                } else if (rk === 'query') {
                  queryKeys = extractObjKeysInScope(rp.value, p.scope, node.start);
                }
              }
            } else {
              targetRaw = code.slice(a0.start, Math.min(a0.end, a0.start + 80));
            }
          }
          if (targetRaw) {
            outboundNavigations.push({
              method: prop,
              targetRaw,
              queryKeysPassed: queryKeys,
              triggerMethod: methodOrHook,
              evidence: [ev],
            });
          }
        } else if (objCode === 'window' && prop === 'open') {
          const a0 = node.arguments[0];
          const targetRaw = a0 ? (getStringLiteral(a0) || code.slice(a0.start, Math.min(a0.end, a0.start + 80))) : 'window.open()';
          outboundNavigations.push({
            method: 'window_open',
            targetRaw,
            queryKeysPassed: [],
            triggerMethod: methodOrHook,
            evidence: [ev],
          });
        } else if (objCode === 'window' && prop === 'print') {
          externalCapabilities.push({ kind: 'print_or_pdf', detail: 'window.print()', evidence: [ev] });
        }

        // 6) Vuex commit/dispatch
        if ((objCode === 'this.$store' || objCode === 'store') && (prop === 'commit' || prop === 'dispatch')) {
          const k = getStringLiteral(node.arguments[0]) || (node.arguments[0] ? code.slice(node.arguments[0].start, node.arguments[0].end) : null);
          if (k) stateAndStorage.vuexWrites.push({ name: `${prop}:${k}`, detail: null, evidence: [ev] });
        }

        // 7) $bus.$emit / $bus.$on
        if ((objCode === 'this.$bus' || objCode === '$bus') && (prop === '$emit' || prop === '$on')) {
          const k = getStringLiteral(node.arguments[0]);
          if (k) {
            if (prop === '$emit') stateAndStorage.busEmits.push({ name: k, detail: null, evidence: [ev] });
            else stateAndStorage.busListens.push({ name: k, detail: null, evidence: [ev] });
          }
        }

        // 8) localStorage / sessionStorage / xhyStorage
        if (objCode === 'localStorage' || objCode === 'sessionStorage') {
          const k = getStringLiteral(node.arguments[0]);
          if (prop === 'getItem' && k) stateAndStorage.storageReads.push({ name: `${objCode}:${k}`, detail: null, evidence: [ev] });
          if ((prop === 'setItem' || prop === 'removeItem') && k) stateAndStorage.storageWrites.push({ name: `${objCode}:${k}`, detail: prop, evidence: [ev] });
        } else if (objCode === 'xhyStorage') {
          if (/^get/i.test(prop || '')) stateAndStorage.storageReads.push({ name: `xhyStorage.${prop}`, detail: null, evidence: [ev] });
          if (/^(set|remove|clear)/i.test(prop || '')) stateAndStorage.storageWrites.push({ name: `xhyStorage.${prop}`, detail: null, evidence: [ev] });
        }
      }

      // 9) getLocal / setLocal / mapGetters / mapState / mapMutations / mapActions / timers / clipboard / saveAs
      if (callee.type === 'Identifier') {
        const fn = callee.name;
        if (fn === 'getLocal') {
          const k = getStringLiteral(node.arguments[0]);
          if (k) stateAndStorage.storageReads.push({ name: `local:${k}`, detail: null, evidence: [ev] });
        } else if (fn === 'setLocal') {
          const k = getStringLiteral(node.arguments[0]);
          if (k) stateAndStorage.storageWrites.push({ name: `local:${k}`, detail: null, evidence: [ev] });
        } else if (fn === 'mapGetters' || fn === 'mapState') {
          const a0 = node.arguments[0];
          if (a0?.type === 'ArrayExpression') {
            for (const el of a0.elements) {
              const s = getStringLiteral(el);
              if (s) stateAndStorage.vuexReads.push({ name: `${fn}:${s}`, detail: null, evidence: [ev] });
            }
          }
        } else if (fn === 'mapActions' || fn === 'mapMutations') {
          const a0 = node.arguments[0];
          if (a0?.type === 'ArrayExpression') {
            for (const el of a0.elements) {
              const s = getStringLiteral(el);
              if (s) stateAndStorage.vuexWrites.push({ name: `${fn}:${s}`, detail: null, evidence: [ev] });
            }
          }
        } else if (fn === 'setInterval') {
          externalCapabilities.push({ kind: 'timer', detail: 'setInterval 定时轮询', evidence: [ev] });
        } else if (fn === 'saveAs' || fn === 'exportExcel') {
          externalCapabilities.push({ kind: 'file_export', detail: `调用 ${fn}`, evidence: [ev] });
        } else if (fn === 'getCurrentAdminLevel') {
          scriptFeatureFlags.push({ expression: 'getCurrentAdminLevel()', scope: methodOrHook, evidence: [ev] });
        }
      }
    },

    MemberExpression(p) {
      const node = p.node;
      if (node.computed) return;
      const prop = getStaticKey(node.property);
      const ev = makeEvidence(relPath, node.loc, lineOffset);
      const { name: methodOrHook } = findEnclosingMethodOrHook(p);

      // Feature flags on this
      if (node.object.type === 'ThisExpression' && ['$hasOverseas', '$independentBranch', '$memberTypeExist'].includes(prop)) {
        scriptFeatureFlags.push({ expression: `this.${prop}`, scope: methodOrHook, evidence: [ev] });
      }

      // this.$route.query.xxx / this.$route.params.xxx
      if (
        node.object.type === 'MemberExpression' &&
        node.object.object?.type === 'MemberExpression' &&
        node.object.object.object?.type === 'ThisExpression' &&
        getStaticKey(node.object.object.property) === '$route'
      ) {
        const sub = getStaticKey(node.object.property);
        if (sub === 'query' && prop) routeInputs.query.push({ name: prop, detail: null, evidence: [ev] });
        if (sub === 'params' && prop) routeInputs.params.push({ name: prop, detail: null, evidence: [ev] });
      }

      // this.$store.state.xxx / this.$store.getters.xxx
      if (
        node.object.type === 'MemberExpression' &&
        node.object.object?.type === 'MemberExpression' &&
        node.object.object.object?.type === 'ThisExpression' &&
        getStaticKey(node.object.object.property) === '$store'
      ) {
        const sub = getStaticKey(node.object.property);
        if ((sub === 'state' || sub === 'getters') && prop) {
          stateAndStorage.vuexReads.push({ name: `${sub}.${prop}`, detail: null, evidence: [ev] });
        }
      }

      // navigator.clipboard / document.execCommand('copy')
      if (node.object.type === 'Identifier' && node.object.name === 'navigator' && prop === 'clipboard') {
        externalCapabilities.push({ kind: 'clipboard', detail: 'navigator.clipboard', evidence: [ev] });
      }
    },

    VariableDeclarator(p) {
      // const { id, type } = this.$route.query
      if (p.node.id.type !== 'ObjectPattern' || !p.node.init) return;
      const initCode = code.slice(p.node.init.start, p.node.init.end).replace(/\s+/g, '');
      const ev = makeEvidence(relPath, p.node.loc, lineOffset);
      if (initCode.startsWith('this.$route.query')) {
        for (const pr of p.node.id.properties) {
          if (pr.type === 'ObjectProperty') {
            const k = getStaticKey(pr.key);
            if (k) routeInputs.query.push({ name: k, detail: null, evidence: [ev] });
          }
        }
      } else if (initCode.startsWith('this.$route.params')) {
        for (const pr of p.node.id.properties) {
          if (pr.type === 'ObjectProperty') {
            const k = getStaticKey(pr.key);
            if (k) routeInputs.params.push({ name: k, detail: null, evidence: [ev] });
          }
        }
      }
    },
  });

  // Also capture external capabilities from imports (COS, file-saver, ueditor, wangeditor, pdfjs)
  for (const imp of imports) {
    if (imp.spec.includes('cos-js-sdk') || imp.resolved === 'src/api/cos.js') {
      externalCapabilities.push({ kind: 'cos_upload', detail: `引入 ${imp.spec}`, evidence: [imp.evidence] });
    } else if (imp.spec.includes('file-saver')) {
      externalCapabilities.push({ kind: 'file_export', detail: '引入 file-saver', evidence: [imp.evidence] });
    } else if (imp.spec.includes('ueditor') || imp.spec.includes('wangeditor')) {
      externalCapabilities.push({ kind: 'rich_editor', detail: `引入 ${imp.spec}`, evidence: [imp.evidence] });
    } else if (imp.spec.includes('pdf') || imp.resolved === 'src/utils/htmlPdf.js' || imp.resolved === 'src/utils/print.js') {
      externalCapabilities.push({ kind: 'print_or_pdf', detail: `引入 ${imp.spec}`, evidence: [imp.evidence] });
    }
  }

  return {
    imports,
    optionsMeta,
    routeInputs,
    apiCallSites,
    methodCallArgs,
    refMethodCalls,
    globalDrawerCalls,
    outboundNavigations,
    stateAndStorage,
    formValidationRules,
    externalCapabilities,
    scriptFeatureFlags,
    staticEnums,
  };
}

module.exports = { analyzeScriptAst };
