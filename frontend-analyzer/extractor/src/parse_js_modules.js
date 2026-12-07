const fs = require('fs');
const path = require('path');
const { DEFAULT_CONSOLE_ROOT, toPosixRel, walkFiles, readEnvFile } = require('./common');
const { analyzeScriptAst } = require('./analyze_script');

function parseJsModules(consoleRoot = DEFAULT_CONSOLE_ROOT) {
  const srcRoot = path.join(consoleRoot, 'src');
  const allJs = walkFiles(srcRoot, ['.js']).sort();
  const envProd = readEnvFile(consoleRoot, '.env.prod');

  const filesMap = {};
  const parseErrors = [];

  for (const absFile of allJs) {
    const rel = toPosixRel(consoleRoot, absFile);
    // Skip src/api/*.js (handled by parse_api_modules.js) and src/router/index.js (handled by parse_router.js)
    if (rel.startsWith('src/api/') || rel === 'src/router/index.js' || rel === 'src/plugins/axios.js') {
      continue;
    }
    const source = fs.readFileSync(absFile, 'utf8');
    const totalLines = source.split(/\r?\n/).length;
    try {
      const facts = analyzeScriptAst(source, absFile, rel, consoleRoot, envProd, 0);
      filesMap[rel] = {
        file: rel,
        totalLines,
        ...facts,
      };
    } catch (e) {
      parseErrors.push({ file: rel, message: e.message });
    }
  }

  let totalApiCallSites = 0;
  let totalStaticEnums = 0;
  for (const f of Object.values(filesMap)) {
    totalApiCallSites += f.apiCallSites.length;
    totalStaticEnums += f.staticEnums.length;
  }

  return {
    schemaVersion: 'frontend-js-modules-ir/0.1',
    counts: {
      parsedFiles: Object.keys(filesMap).length,
      parseErrors: parseErrors.length,
      totalApiCallSites,
      totalStaticEnums,
    },
    parseErrors,
    files: filesMap,
  };
}

if (require.main === module) {
  const outPath = process.argv[2];
  const res = parseJsModules(DEFAULT_CONSOLE_ROOT);
  if (outPath) {
    fs.mkdirSync(path.dirname(outPath), { recursive: true });
    fs.writeFileSync(outPath, JSON.stringify(res, null, 2), 'utf8');
  }
  console.log(JSON.stringify(res.counts, null, 2));
  if (res.counts.parseErrors > 0) process.exitCode = 1;
}

module.exports = { parseJsModules };
