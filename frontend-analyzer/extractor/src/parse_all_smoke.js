const fs = require('fs');
const path = require('path');
const sfc = require('@vue/compiler-sfc');
const { DEFAULT_CONSOLE_ROOT, parseJs, toPosixRel, walkFiles } = require('./common');

const VOID_TAG_WARNING_RE = /^tag <(area|base|br|col|embed|frame|hr|img|input|isindex|keygen|link|meta|param|source|track|wbr)> has no matching end tag\.$/i;

function runSmokeParse(consoleRoot = DEFAULT_CONSOLE_ROOT) {
  const srcRoot = path.join(consoleRoot, 'src');
  const vueFiles = walkFiles(srcRoot, ['.vue']).sort();
  const jsFiles = walkFiles(srcRoot, ['.js']).sort();

  const errors = [];
  const sfcVoidTagWarnings = [];
  let templateBlocks = 0;
  let scriptBlocks = 0;
  let scriptSetupBlocks = 0;

  for (const absFile of vueFiles) {
    const rel = toPosixRel(consoleRoot, absFile);
    const source = fs.readFileSync(absFile, 'utf8');
    let parsed;
    try {
      parsed = sfc.parse({ source, filename: absFile, needMap: false });
    } catch (e) {
      errors.push({ file: rel, stage: 'sfc_parse', message: e.message });
      continue;
    }

    if (parsed.errors && parsed.errors.length > 0) {
      const realErrors = [];
      for (const err of parsed.errors) {
        const msg = String(err);
        if (VOID_TAG_WARNING_RE.test(msg)) {
          sfcVoidTagWarnings.push({ file: rel, message: msg });
        } else {
          realErrors.push(msg);
        }
      }
      if (realErrors.length > 0) {
        errors.push({ file: rel, stage: 'sfc_errors', message: realErrors[0] });
        continue;
      }
    }

    if (parsed.template && parsed.template.content) {
      templateBlocks += 1;
      try {
        const compiled = sfc.compileTemplate({
          source: parsed.template.content,
          filename: absFile,
          isProduction: false,
        });
        if (compiled.errors && compiled.errors.length > 0) {
          errors.push({ file: rel, stage: 'template_compile', message: String(compiled.errors[0]) });
        }
      } catch (e) {
        errors.push({ file: rel, stage: 'template_compile_throw', message: e.message });
      }
    }

    if (parsed.script && parsed.script.content) {
      scriptBlocks += 1;
      try {
        parseJs(parsed.script.content, absFile);
      } catch (e) {
        errors.push({ file: rel, stage: 'script_babel_parse', message: e.message });
      }
    }

    if (parsed.scriptSetup && parsed.scriptSetup.content) {
      scriptSetupBlocks += 1;
      try {
        parseJs(parsed.scriptSetup.content, absFile);
      } catch (e) {
        errors.push({ file: rel, stage: 'script_setup_babel_parse', message: e.message });
      }
    }
  }

  for (const absFile of jsFiles) {
    const rel = toPosixRel(consoleRoot, absFile);
    const source = fs.readFileSync(absFile, 'utf8');
    try {
      parseJs(source, absFile);
    } catch (e) {
      errors.push({ file: rel, stage: 'js_babel_parse', message: e.message });
    }
  }

  return {
    schemaVersion: 'frontend-phase0-smoke/0.1',
    compilerSfcVersion: require('@vue/compiler-sfc/package.json').version,
    counts: {
      vueFiles: vueFiles.length,
      jsFiles: jsFiles.length,
      templateBlocks,
      scriptBlocks,
      scriptSetupBlocks,
      sfcVoidTagWarnings: sfcVoidTagWarnings.length,
      parseErrors: errors.length,
    },
    errors,
  };
}

if (require.main === module) {
  const outPath = process.argv[2];
  const res = runSmokeParse(DEFAULT_CONSOLE_ROOT);
  if (outPath) {
    fs.mkdirSync(path.dirname(outPath), { recursive: true });
    fs.writeFileSync(outPath, JSON.stringify(res, null, 2), 'utf8');
  }
  console.log(JSON.stringify({ compilerSfcVersion: res.compilerSfcVersion, counts: res.counts, sampleErrors: res.errors.slice(0, 10) }, null, 2));
  if (res.counts.parseErrors > 0) process.exitCode = 1;
}

module.exports = { runSmokeParse };
