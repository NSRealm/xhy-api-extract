const fs = require('fs');
const path = require('path');
const parser = require('@babel/parser');

const DEFAULT_CONSOLE_ROOT = path.resolve(__dirname, '../../../console-main/console');

const BABEL_PLUGINS = [
  'jsx',
  'objectRestSpread',
  'optionalChaining',
  'nullishCoalescingOperator',
  'classProperties',
  'classPrivateProperties',
  'classPrivateMethods',
  'decorators-legacy',
  'dynamicImport',
  'exportDefaultFrom',
  'exportNamespaceFrom',
  'numericSeparator',
  'optionalCatchBinding',
  'topLevelAwait',
];

function parseJs(code, filename = '<unknown>') {
  return parser.parse(code, {
    sourceType: 'unambiguous',
    allowReturnOutsideFunction: true,
    allowImportExportEverywhere: true,
    errorRecovery: false,
    sourceFilename: filename,
    plugins: BABEL_PLUGINS,
  });
}

function toPosixRel(consoleRoot, absPath) {
  return path.relative(consoleRoot, absPath).split(path.sep).join('/');
}

function makeEvidence(relPath, loc, lineOffset = 0) {
  if (!loc || !loc.start) return `${relPath}#L1`;
  const start = loc.start.line + lineOffset;
  const end = (loc.end ? loc.end.line : loc.start.line) + lineOffset;
  return start === end ? `${relPath}#L${start}` : `${relPath}#L${start}-L${end}`;
}

function walkFiles(dir, exts, out = []) {
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  for (const entry of entries) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (entry.name === 'node_modules' || entry.name === '.git' || entry.name === 'dist') continue;
      walkFiles(full, exts, out);
    } else if (exts.includes(path.extname(entry.name))) {
      out.push(full);
    }
  }
  return out;
}

function resolveImportPath(consoleRoot, fromAbsFile, spec) {
  if (!spec || typeof spec !== 'string') return null;
  let base;
  if (spec.startsWith('@/')) {
    base = path.join(consoleRoot, 'src', spec.slice(2));
  } else if (spec.startsWith('./') || spec.startsWith('../')) {
    base = path.resolve(path.dirname(fromAbsFile), spec);
  } else {
    return null;
  }

  const candidates = [
    base,
    `${base}.vue`,
    `${base}.js`,
    `${base}.json`,
    path.join(base, 'index.vue'),
    path.join(base, 'index.js'),
  ];
  for (const c of candidates) {
    if (fs.existsSync(c) && fs.statSync(c).isFile()) {
      return toPosixRel(consoleRoot, c);
    }
  }
  return null;
}

function readEnvFile(consoleRoot, filename = '.env.prod') {
  const p = path.join(consoleRoot, filename);
  const env = {};
  if (!fs.existsSync(p)) return env;
  const lines = fs.readFileSync(p, 'utf8').split(/\r?\n/);
  for (const raw of lines) {
    const line = raw.trim();
    if (!line || line.startsWith('#')) continue;
    const eq = line.indexOf('=');
    if (eq < 0) continue;
    const key = line.slice(0, eq).trim();
    let val = line.slice(eq + 1).trim();
    if ((val.startsWith("'") && val.endsWith("'")) || (val.startsWith('"') && val.endsWith('"'))) {
      val = val.slice(1, -1);
    }
    env[key] = val;
  }
  return env;
}

module.exports = {
  DEFAULT_CONSOLE_ROOT,
  parseJs,
  toPosixRel,
  makeEvidence,
  walkFiles,
  resolveImportPath,
  readEnvFile,
};
