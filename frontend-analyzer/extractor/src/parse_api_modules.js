const fs = require('fs');
const path = require('path');
const traverse = require('@babel/traverse').default;
const {
  DEFAULT_CONSOLE_ROOT,
  parseJs,
  toPosixRel,
  makeEvidence,
  walkFiles,
  readEnvFile,
} = require('./common');
const { queryKeys, staticQueryFields } = require('./url_query');

function urlPrefixFromOriginUrl(urlStr) {
  if (!urlStr || typeof urlStr !== 'string') return '';
  try {
    const u = new URL(urlStr);
    return u.pathname.replace(/\/+$/, '');
  } catch {
    return '';
  }
}

function analyzeUrlExpr(node, code, envProd, localStrings = {}, scope) {
  const rawUrlExpr = code.slice(node.start, node.end);

  function flattenConcat(n, parts = []) {
    if (!n) return parts;
    if (n.type === 'StringLiteral') {
      parts.push({ kind: 'lit', value: n.value });
      return parts;
    }
    if (n.type === 'NumericLiteral') {
      parts.push({ kind: 'lit', value: String(n.value) });
      return parts;
    }
    if (n.type === 'TemplateLiteral') {
      for (let i = 0; i < n.quasis.length; i += 1) {
        const q = n.quasis[i].value.cooked;
        if (q) parts.push({ kind: 'lit', value: q });
        if (i < n.expressions.length) {
          flattenConcat(n.expressions[i], parts);
        }
      }
      return parts;
    }
    if (n.type === 'BinaryExpression' && n.operator === '+') {
      flattenConcat(n.left, parts);
      flattenConcat(n.right, parts);
      return parts;
    }
    if (n.type === 'Identifier') {
      const fields = staticQueryFields(n, scope);
      if (fields !== null) {
        parts.push({ kind: 'query', fields });
        return parts;
      }
      if (typeof localStrings[n.name] === 'string') {
        parts.push({ kind: 'lit', value: localStrings[n.name] });
        return parts;
      }
    }
    const exprText = code.slice(n.start, n.end);
    parts.push({ kind: 'expr', text: exprText, node: n });
    return parts;
  }

  const parts = flattenConcat(node);

  // Detect managed base URL prefix in first part
  let baseUrlSource = 'default_root_url';
  let resolvedBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_ROOT_URL) || '/admin';
  let remainingParts = parts;

  if (parts.length > 0 && parts[0].kind === 'expr') {
    const t = parts[0].text.replace(/\s+/g, '');
    if (t === 'process.env.VUE_APP_QR_URL') {
      baseUrlSource = 'env_qr_url';
      resolvedBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_QR_URL) || '/qr';
      remainingParts = parts.slice(1);
    } else if (t === 'config.resource_url' || t === 'process.env.VUE_APP_RESOURCE_URL') {
      baseUrlSource = 'config_resource_url';
      resolvedBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_RESOURCE_URL) || '/resource';
      remainingParts = parts.slice(1);
    } else if (t === 'config.inner_root_url') {
      baseUrlSource = 'config_inner_root_url';
      resolvedBasePrefix = '/admin';
      remainingParts = parts.slice(1);
    } else if (t === 'config.cert_auto_for_node_java_base') {
      baseUrlSource = 'config_cert_auto_java_base';
      resolvedBasePrefix = '';
      remainingParts = parts.slice(1);
    } else if (t === 'config.root_url' || t === 'process.env.VUE_APP_ROOT_URL') {
      baseUrlSource = 'default_root_url';
      resolvedBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_ROOT_URL) || '/admin';
      remainingParts = parts.slice(1);
    }
  } else if (parts.length > 0 && parts[0].kind === 'lit' && /^https?:\/\//i.test(parts[0].value)) {
    const lit0 = parts[0].value;
    if (envProd.VUE_APP_QR_URL && lit0.startsWith(envProd.VUE_APP_QR_URL)) {
      baseUrlSource = 'env_qr_url';
      resolvedBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_QR_URL) || '/qr';
      remainingParts = [{ kind: 'lit', value: lit0.slice(envProd.VUE_APP_QR_URL.length) }, ...parts.slice(1)];
    } else if (envProd.VUE_APP_RESOURCE_URL && lit0.startsWith(envProd.VUE_APP_RESOURCE_URL)) {
      baseUrlSource = 'config_resource_url';
      resolvedBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_RESOURCE_URL) || '/resource';
      remainingParts = [{ kind: 'lit', value: lit0.slice(envProd.VUE_APP_RESOURCE_URL.length) }, ...parts.slice(1)];
    } else if (envProd.VUE_APP_ROOT_URL && lit0.startsWith(envProd.VUE_APP_ROOT_URL)) {
      baseUrlSource = 'default_root_url';
      resolvedBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_ROOT_URL) || '/admin';
      remainingParts = [{ kind: 'lit', value: lit0.slice(envProd.VUE_APP_ROOT_URL.length) }, ...parts.slice(1)];
    } else {
      return {
        rawUrlExpr,
        baseUrlSource: 'explicit_absolute_url',
        resolvedBasePrefix: null,
        normalizedPath: null,
        urlDynamicKind: 'external',
        dynamicParts: parts.filter((p) => p.kind === 'expr').map((p) => p.text),
      };
    }
  }

  // Keep URL query expressions out of the path template.
  const dynamicParts = [];
  const queryFields = [];
  let pathNoQuery = '';
  let queryText = '';
  for (const p of remainingParts) {
    if (p.kind === 'query') {
      if (!queryText) queryFields.push(...p.fields);
      queryText += '?';
    } else if (queryText) {
      queryText += p.kind === 'lit' ? p.value : '{*}';
    } else if (p.kind === 'lit') {
      const start = p.value.indexOf('?');
      pathNoQuery += start < 0 ? p.value : p.value.slice(0, start);
      if (start >= 0) queryText = p.value.slice(start);
    } else {
      dynamicParts.push(p.text);
      pathNoQuery += '{*}';
    }
  }

  let urlDynamicKind = 'static';
  if (dynamicParts.length > 0) {
    if (pathNoQuery === '{*}' || !pathNoQuery.includes('/')) {
      urlDynamicKind = 'dynamic_unknown';
    } else if (/[^/]\{\*\}/.test(pathNoQuery)) {
      // e.g. /activity/agenda_move{*}
      urlDynamicKind = 'suffix_concat';
    } else {
      urlDynamicKind = 'path_template';
    }
  }

  let normalizedPath = null;
  if (urlDynamicKind !== 'dynamic_unknown') {
    const cleanBody = pathNoQuery.startsWith('/') ? pathNoQuery : '/' + pathNoQuery;
    normalizedPath = (resolvedBasePrefix || '') + cleanBody;
    normalizedPath = normalizedPath.replace(/\/{2,}/g, '/');
  }

  return {
    rawUrlExpr,
    baseUrlSource,
    resolvedBasePrefix,
    normalizedPath,
    urlDynamicKind,
    dynamicParts,
    queryFields: [...new Set([...queryFields, ...queryKeys(queryText)])],
  };
}

function inspectRequestConfigArg(argNode, code, envProd) {
  const overrides = [];
  let overrideBaseUrlSource = null;
  let overrideBasePrefix = null;
  if (!argNode || argNode.type !== 'ObjectExpression') {
    return { overrides, overrideBaseUrlSource, overrideBasePrefix };
  }
  for (const prop of argNode.properties) {
    if (prop.type !== 'ObjectProperty') continue;
    const k = prop.key.type === 'Identifier' ? prop.key.name : prop.key.value;
    if (!k) continue;
    overrides.push(k);
    if (k === 'baseURL') {
      const valText = code.slice(prop.value.start, prop.value.end).replace(/\s+/g, '');
      if (valText === 'config.inner_root_url') {
        overrideBaseUrlSource = 'config_inner_root_url';
        overrideBasePrefix = '/admin';
      } else if (valText === 'config.resource_url' || valText === 'process.env.VUE_APP_RESOURCE_URL') {
        overrideBaseUrlSource = 'config_resource_url';
        overrideBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_RESOURCE_URL) || '/resource';
      } else if (valText === 'process.env.VUE_APP_QR_URL') {
        overrideBaseUrlSource = 'env_qr_url';
        overrideBasePrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_QR_URL) || '/qr';
      } else if (valText === 'config.cert_auto_for_node_java_base') {
        overrideBaseUrlSource = 'config_cert_auto_java_base';
        overrideBasePrefix = '';
      } else {
        overrideBaseUrlSource = 'dynamic_override';
        overrideBasePrefix = null;
      }
    }
  }
  return { overrides, overrideBaseUrlSource, overrideBasePrefix };
}

function parseHttpCallFromNode(callNode, parentChain, code, relPath, envProd, localStrings, scope) {
  if (!callNode || callNode.type !== 'CallExpression') return null;
  const callee = callNode.callee;

  let method = null;
  let contentType = 'unknown';
  let urlArg = null;
  let reqCfgArg = null;

  if (callee.type === 'MemberExpression' && !callee.computed) {
    const objName = callee.object.type === 'Identifier' ? callee.object.name
      : (callee.object.type === 'MemberExpression' ? code.slice(callee.object.start, callee.object.end) : null);
    const propName = callee.property.name;

    if (objName === 'http' || objName === 'axios' || objName === 'this.$http' || objName === 'http.http') {
      if (propName === 'get') {
        method = 'GET';
        contentType = 'query';
        urlArg = callNode.arguments[0];
        reqCfgArg = callNode.arguments[4]; // http.get(url, params, timeout, extraHeaders, requestConfig)
      } else if (propName === 'post') {
        method = 'POST';
        contentType = 'application/x-www-form-urlencoded';
        urlArg = callNode.arguments[0];
        reqCfgArg = callNode.arguments[3]; // http.post(url, data, timeout, requestConfig)
      } else if (propName === 'json') {
        method = 'POST';
        contentType = 'application/json';
        urlArg = callNode.arguments[0];
        reqCfgArg = callNode.arguments[3]; // http.json(url, data, timeout, requestConfig)
      } else if (propName === 'upload') {
        method = 'POST';
        contentType = 'multipart/form-data';
        urlArg = callNode.arguments[0];
      } else if (propName === 'put' || propName === 'delete' || propName === 'patch') {
        method = propName.toUpperCase();
        contentType = 'application/json';
        urlArg = callNode.arguments[0];
      } else if (propName === 'http' && callNode.arguments[0]?.type === 'ObjectExpression') {
        return parseAxiosObjectCall(callNode, callNode.arguments[0], code, relPath, envProd, localStrings, scope);
      }
    }
  } else if (callee.type === 'Identifier' && callee.name === 'axios' && callNode.arguments[0]?.type === 'ObjectExpression') {
    return parseAxiosObjectCall(callNode, callNode.arguments[0], code, relPath, envProd, localStrings, scope);
  }

  if (!method || !urlArg) return null;

  const urlInfo = analyzeUrlExpr(urlArg, code, envProd, localStrings, scope);
  const cfgInfo = inspectRequestConfigArg(reqCfgArg, code, envProd);

  let baseUrlSource = urlInfo.baseUrlSource;
  let resolvedBasePrefix = urlInfo.resolvedBasePrefix;
  let normalizedPath = urlInfo.normalizedPath;

  if (cfgInfo.overrideBaseUrlSource && baseUrlSource === 'default_root_url') {
    baseUrlSource = cfgInfo.overrideBaseUrlSource;
    resolvedBasePrefix = cfgInfo.overrideBasePrefix;
    if (normalizedPath && resolvedBasePrefix !== null) {
      const defaultPrefix = urlPrefixFromOriginUrl(envProd.VUE_APP_ROOT_URL) || '/admin';
      const stripped = normalizedPath.startsWith(defaultPrefix) ? normalizedPath.slice(defaultPrefix.length) : normalizedPath;
      normalizedPath = ((resolvedBasePrefix || '') + (stripped.startsWith('/') ? stripped : '/' + stripped)).replace(/\/{2,}/g, '/');
    } else if (resolvedBasePrefix === null) {
      normalizedPath = null;
    }
  }

  // Detect postTransformFn in chained .then(...)
  let postTransformFn = null;
  if (parentChain?.thenNode) {
    const thenCode = code.slice(parentChain.thenNode.start, parentChain.thenNode.end);
    const m = thenCode.match(/res\.data\s*=\s*([a-zA-Z_$][\w$]*)\s*\(/);
    if (m) postTransformFn = m[1];
  }

  return {
    effectiveRequest: {
      httpMethod: method,
      contentType,
      baseUrlSource,
      resolvedBasePrefix,
      requestConfigOverrides: cfgInfo.overrides,
      ...(urlInfo.queryFields?.length && { queryFields: urlInfo.queryFields }),
    },
    rawUrlExpr: urlInfo.rawUrlExpr,
    normalizedPath,
    urlDynamicKind: urlInfo.urlDynamicKind,
    dynamicParts: urlInfo.dynamicParts,
    postTransformFn,
    evidence: makeEvidence(relPath, callNode.loc),
  };
}

function parseAxiosObjectCall(callNode, objNode, code, relPath, envProd, localStrings, scope) {
  let method = 'GET';
  let urlArg = null;
  let contentType = 'unknown';
  let baseUrlOverrideNode = null;
  const overrides = [];

  for (const prop of objNode.properties) {
    if (prop.type !== 'ObjectProperty') continue;
    const k = prop.key.type === 'Identifier' ? prop.key.name : prop.key.value;
    if (k === 'method' && prop.value.type === 'StringLiteral') {
      method = prop.value.value.toUpperCase();
    } else if (k === 'url') {
      urlArg = prop.value;
    } else if (k === 'baseURL') {
      baseUrlOverrideNode = prop.value;
      overrides.push('baseURL');
    } else if (k === 'responseType' || k === 'headers') {
      overrides.push(k);
    }
  }
  if (!urlArg) return null;

  const urlInfo = analyzeUrlExpr(urlArg, code, envProd, localStrings, scope);
  if (baseUrlOverrideNode) {
    const cfgInfo = inspectRequestConfigArg({ type: 'ObjectExpression', properties: [{ type: 'ObjectProperty', key: { type: 'Identifier', name: 'baseURL' }, value: baseUrlOverrideNode }] }, code, envProd);
    if (cfgInfo.overrideBaseUrlSource) {
      urlInfo.baseUrlSource = cfgInfo.overrideBaseUrlSource;
      urlInfo.resolvedBasePrefix = cfgInfo.overrideBasePrefix;
    }
  }

  return {
    effectiveRequest: {
      httpMethod: method,
      contentType,
      baseUrlSource: urlInfo.baseUrlSource,
      resolvedBasePrefix: urlInfo.resolvedBasePrefix,
      requestConfigOverrides: overrides,
      ...(urlInfo.queryFields?.length && { queryFields: urlInfo.queryFields }),
    },
    rawUrlExpr: urlInfo.rawUrlExpr,
    normalizedPath: urlInfo.normalizedPath,
    urlDynamicKind: urlInfo.urlDynamicKind,
    dynamicParts: urlInfo.dynamicParts,
    postTransformFn: null,
    evidence: makeEvidence(relPath, callNode.loc),
  };
}

function parseApiModules(consoleRoot = DEFAULT_CONSOLE_ROOT) {
  const apiDir = path.join(consoleRoot, 'src/api');
  const files = walkFiles(apiDir, ['.js']).sort();
  const envProd = readEnvFile(consoleRoot, '.env.prod');

  const exportsList = [];
  const parseErrors = [];

  for (const absFile of files) {
    const relPath = toPosixRel(consoleRoot, absFile);
    const code = fs.readFileSync(absFile, 'utf8');
    let ast;
    try {
      ast = parseJs(code, absFile);
    } catch (e) {
      parseErrors.push({ file: relPath, message: e.message });
      continue;
    }

    // Collect top-level string constants in this api file (e.g. const BASE = '/...')
    const localStrings = {};
    for (const stmt of ast.program.body) {
      if (stmt.type === 'VariableDeclaration') {
        for (const decl of stmt.declarations) {
          if (decl.id.type === 'Identifier' && decl.init?.type === 'StringLiteral') {
            localStrings[decl.id.name] = decl.init.value;
          }
        }
      }
    }

    function extractCallsInSubtree(nodePath) {
      const calls = [];
      nodePath.traverse({
        CallExpression(cp) {
          let thenNode = null;
          if (
            cp.parentPath?.node?.type === 'MemberExpression' &&
            cp.parentPath.node.property?.name === 'then' &&
            cp.parentPath.parentPath?.node?.type === 'CallExpression'
          ) {
            thenNode = cp.parentPath.parentPath.node;
          }
          const parsed = parseHttpCallFromNode(cp.node, { thenNode }, code, relPath, envProd, localStrings, cp.scope);
          if (parsed) calls.push(parsed);
        },
      });
      return calls;
    }

    traverse(ast, {
      ExportNamedDeclaration(p) {
        const decl = p.node.declaration;
        if (!decl) return;
        if (decl.type === 'FunctionDeclaration' && decl.id) {
          const calls = extractCallsInSubtree(p.get('declaration'));
          exportsList.push({
            apiExportRef: `${relPath}#${decl.id.name}`,
            file: relPath,
            exportName: decl.id.name,
            exportKind: 'function',
            params: decl.params.map((pr) => code.slice(pr.start, pr.end)),
            httpCalls: calls,
            resolved: calls.length > 0,
            evidence: makeEvidence(relPath, decl.loc),
          });
        } else if (decl.type === 'VariableDeclaration') {
          const declPaths = p.get('declaration.declarations');
          for (let i = 0; i < decl.declarations.length; i += 1) {
            const d = decl.declarations[i];
            if (d.id.type !== 'Identifier') continue;
            const dPath = declPaths[i];
            const isFn = d.init && (d.init.type === 'ArrowFunctionExpression' || d.init.type === 'FunctionExpression');
            const calls = extractCallsInSubtree(dPath);
            exportsList.push({
              apiExportRef: `${relPath}#${d.id.name}`,
              file: relPath,
              exportName: d.id.name,
              exportKind: isFn ? 'const_function' : 'const_value',
              params: isFn ? d.init.params.map((pr) => code.slice(pr.start, pr.end)) : [],
              httpCalls: calls,
              resolved: calls.length > 0 || !isFn,
              evidence: makeEvidence(relPath, d.loc),
            });
          }
        }
      },
      ExportDefaultDeclaration(p) {
        const decl = p.node.declaration;
        if (decl.type === 'ObjectExpression') {
          const propPaths = p.get('declaration.properties');
          for (let i = 0; i < decl.properties.length; i += 1) {
            const prop = decl.properties[i];
            if (prop.type !== 'ObjectProperty' && prop.type !== 'ObjectMethod') continue;
            const k = prop.key.type === 'Identifier' ? prop.key.name : prop.key.value;
            if (!k) continue;
            const calls = extractCallsInSubtree(propPaths[i]);
            exportsList.push({
              apiExportRef: `${relPath}#default.${k}`,
              file: relPath,
              exportName: `default.${k}`,
              exportKind: 'default_object_member',
              params: [],
              httpCalls: calls,
              resolved: calls.length > 0,
              evidence: makeEvidence(relPath, prop.loc),
            });
          }
        }
      },
    });
  }

  const fnExports = exportsList.filter((e) => e.exportKind !== 'const_value');
  const resolvedFnExports = fnExports.filter((e) => e.httpCalls.length > 0);
  const allHttpCalls = exportsList.flatMap((e) => e.httpCalls);

  const byBaseUrlSource = {};
  const byDynamicKind = {};
  for (const c of allHttpCalls) {
    byBaseUrlSource[c.effectiveRequest.baseUrlSource] = (byBaseUrlSource[c.effectiveRequest.baseUrlSource] || 0) + 1;
    byDynamicKind[c.urlDynamicKind] = (byDynamicKind[c.urlDynamicKind] || 0) + 1;
  }

  return {
    schemaVersion: 'frontend-api-modules-ir/0.1',
    counts: {
      apiFiles: files.length,
      parseErrors: parseErrors.length,
      totalExports: exportsList.length,
      functionExports: fnExports.length,
      functionExportsWithHttpCall: resolvedFnExports.length,
      httpCallResolutionRate: fnExports.length ? Number((resolvedFnExports.length / fnExports.length).toFixed(4)) : 1,
      totalHttpCalls: allHttpCalls.length,
      byBaseUrlSource,
      byDynamicKind,
    },
    parseErrors,
    exports: exportsList,
  };
}

if (require.main === module) {
  const outPath = process.argv[2];
  const res = parseApiModules(DEFAULT_CONSOLE_ROOT);
  if (outPath) {
    fs.mkdirSync(path.dirname(outPath), { recursive: true });
    fs.writeFileSync(outPath, JSON.stringify(res, null, 2), 'utf8');
  }
  console.log(JSON.stringify(res.counts, null, 2));
}

module.exports = { parseApiModules, analyzeUrlExpr, parseHttpCallFromNode };
