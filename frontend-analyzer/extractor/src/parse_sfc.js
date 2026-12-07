const fs = require('fs');
const path = require('path');
const sfc = require('@vue/compiler-sfc');
const { DEFAULT_CONSOLE_ROOT, toPosixRel, walkFiles, readEnvFile } = require('./common');
const { analyzeScriptAst } = require('./analyze_script');

const VOID_TAG_WARNING_RE = /^tag <(area|base|br|col|embed|frame|hr|img|input|isindex|keygen|link|meta|param|source|track|wbr)> has no matching end tag\.$/i;

const HTML_TAGS = new Set(
  'a,abbr,address,area,article,aside,audio,b,base,bdi,bdo,blockquote,body,br,button,canvas,caption,cite,code,col,colgroup,data,datalist,dd,del,details,dfn,dialog,div,dl,dt,em,embed,fieldset,figcaption,figure,footer,form,h1,h2,h3,h4,h5,h6,head,header,hr,html,i,iframe,img,input,ins,kbd,label,legend,li,link,main,map,mark,meta,meter,nav,noscript,object,ol,optgroup,option,output,p,param,picture,pre,progress,q,rp,rt,ruby,s,samp,script,section,select,small,source,span,strong,style,sub,summary,sup,svg,path,circle,rect,line,polygon,polyline,g,defs,use,table,tbody,td,template,textarea,tfoot,th,thead,time,title,tr,track,u,ul,var,video,wbr,slot,component,transition,transition-group,keep-alive,router-view,router-link'.split(',')
);

const GUARD_KEYWORD_RE = /\$hasOverseas|\$independentBranch|\$memberTypeExist|\$isMixedMemberType|\$hasPersonalMember|\$hasCompanyMember|productLevel|branchId|adminPerm|haveBranch|role|auth|perm|can[A-Z]|is[A-Z]|status/i;

function lineNumberAtOffset(source, charOffset) {
  if (charOffset <= 0) return 1;
  let line = 1;
  for (let i = 0; i < charOffset && i < source.length; i += 1) {
    if (source.charCodeAt(i) === 10) line += 1;
  }
  return line;
}

function getNodeText(node) {
  if (!node) return '';
  if (node.type === 3) return (node.text || '').trim();
  if (node.type === 2) return (node.text || '').trim();
  if (!node.children) return '';
  return node.children.map(getNodeText).filter(Boolean).join(' ').replace(/\s+/g, ' ').trim();
}

function analyzeTemplateAst(ast, templateContent, relPath, templateStartLine) {
  const triggers = [];
  const inlineTemplateGuards = [];
  const mountedComponents = [];
  const tableColumnProps = [];
  const inlineEnums = [];
  const routerLinks = [];
  const slots = [];
  const templateMethodCallArgs = {};

  if (!ast) {
    return { triggers, inlineTemplateGuards, mountedComponents, tableColumnProps, inlineEnums, routerLinks, slots, templateMethodCallArgs };
  }

  function makeTplEvidence(node) {
    const startOff = typeof node.start === 'number' ? node.start : 0;
    const endOff = typeof node.end === 'number' ? node.end : startOff;
    const sLine = templateStartLine + lineNumberAtOffset(templateContent, startOff) - 1;
    const eLine = templateStartLine + lineNumberAtOffset(templateContent, endOff) - 1;
    return sLine === eLine ? `${relPath}#L${sLine}` : `${relPath}#L${sLine}-L${eLine}`;
  }

  function getAttrVal(node, name) {
    const am = node.attrsMap || {};
    if (Object.prototype.hasOwnProperty.call(am, name)) return am[name];
    if (Object.prototype.hasOwnProperty.call(am, `:${name}`)) return am[`:${name}`];
    if (Object.prototype.hasOwnProperty.call(am, `v-bind:${name}`)) return am[`v-bind:${name}`];
    return null;
  }

  function extractLiteralArgsFromHandler(handlerStr) {
    const m = handlerStr.match(/^([a-zA-Z_$][\w$]*)\s*\(([^)]*)\)$/);
    if (!m) return null;
    const fnName = m[1];
    const argsStr = m[2];
    const lits = [];
    const re = /['"]([^'"]+)['"]/g;
    let rm;
    while ((rm = re.exec(argsStr)) !== null) {
      lits.push(rm[1]);
    }
    return { fnName, lits };
  }

  function visit(node, ancestorGuards = []) {
    if (!node || node.type !== 1) return;
    const tag = node.tag || '';
    const am = node.attrsMap || {};
    const ev = makeTplEvidence(node);

    // Collect local guard from v-if / v-else-if / v-show / :disabled / v-perm
    const localGuards = [];
    if (node.if) localGuards.push(`v-if="${node.if}"`);
    else if (node.elseif) localGuards.push(`v-else-if="${node.elseif}"`);
    if (am['v-show']) localGuards.push(`v-show="${am['v-show']}"`);
    if (am[':disabled']) localGuards.push(`:disabled="${am[':disabled']}"`);
    if (am['v-perm']) localGuards.push(`v-perm="${am['v-perm']}"`);
    const nextGuards = [...ancestorGuards, ...localGuards].slice(-2);
    const guardExpr = nextGuards.length ? nextGuards.join(' && ') : null;

    // 1) Permission / feature / status guards
    for (const g of localGuards) {
      if (GUARD_KEYWORD_RE.test(g)) {
        const lbl = getNodeText(node).slice(0, 40) || tag;
        inlineTemplateGuards.push({
          expression: g,
          scope: `${tag}(${lbl})`,
          evidence: [ev],
        });
      }
    }

    // 2) Slots declared by component
    if (tag === 'slot') {
      slots.push(am.name || 'default');
    }

    // 3) Router links
    if (tag === 'router-link') {
      const toVal = getAttrVal(node, 'to');
      if (toVal) {
        routerLinks.push({
          method: 'router_link',
          targetRaw: String(toVal),
          queryKeysPassed: [],
          triggerMethod: null,
          evidence: [ev],
        });
      }
    }

    // 4) Table column props
    if (tag === 'el-table-column' && am.prop) {
      tableColumnProps.push({
        prop: am.prop,
        label: am.label || '',
        evidence: [ev],
      });
    }

    // 5) Inline enums on el-select / el-radio-group
    if (tag === 'el-select' || tag === 'el-radio-group') {
      const fieldHint = am['v-model'] || tag;
      const entries = [];
      for (const ch of node.children || []) {
        if (ch.type !== 1) continue;
        if (ch.tag === 'el-option') {
          const lbl = ch.attrsMap?.label;
          const rawVal = ch.attrsMap?.[':value'] ?? ch.attrsMap?.value;
          if (lbl && rawVal !== undefined && !/^[a-zA-Z_$]/.test(String(rawVal).trim())) {
            const num = Number(rawVal);
            entries.push({ value: Number.isNaN(num) ? String(rawVal).replace(/^['"]|['"]$/g, '') : num, label: String(lbl) });
          }
        } else if (ch.tag === 'el-radio' || ch.tag === 'el-radio-button') {
          const lbl = getNodeText(ch);
          const rawVal = ch.attrsMap?.[':label'] ?? ch.attrsMap?.label;
          if (lbl && rawVal !== undefined && !/^[a-zA-Z_$]/.test(String(rawVal).trim())) {
            const num = Number(rawVal);
            entries.push({ value: Number.isNaN(num) ? String(rawVal).replace(/^['"]|['"]$/g, '') : num, label: lbl });
          }
        }
      }
      if (entries.length >= 2) {
        inlineEnums.push({ fieldHint, entries, evidence: [ev] });
      }
    }

    // 6) Event triggers (@click, @click.native, @submit, @confirm, @command, @change on buttons/controls)
    const allEvents = { ...(node.events || {}), ...(node.nativeEvents || {}) };
    if (Object.keys(allEvents).length > 0) {
      for (const [evtName, handlerObj] of Object.entries(allEvents)) {
        const handlers = Array.isArray(handlerObj) ? handlerObj : [handlerObj];
        for (const h of handlers) {
          const hVal = (h?.value || '').trim();
          if (!hVal) continue;
          const parsedCall = extractLiteralArgsFromHandler(hVal);
          if (parsedCall && parsedCall.lits.length > 0) {
            templateMethodCallArgs[parsedCall.fnName] = templateMethodCallArgs[parsedCall.fnName] || [];
            templateMethodCallArgs[parsedCall.fnName].push(...parsedCall.lits);
          }
          if (['click', 'submit', 'confirm', 'command', 'change'].includes(evtName)) {
            const label = (getNodeText(node) || am.title || am.content || am.placeholder || tag).slice(0, 60);
            triggers.push({
              label,
              event: evtName,
              handler: hVal.length > 100 ? `${hVal.slice(0, 97)}...` : hVal,
              guardExpr,
              evidence: [ev],
            });
          }
        }
      }
    }

    // 7) Mounted custom components (non-HTML, non-Element-UI)
    const lowerTag = tag.toLowerCase();
    if (tag && !HTML_TAGS.has(lowerTag) && !lowerTag.startsWith('el-')) {
      const propsPassed = [];
      for (const k of Object.keys(am)) {
        if (k.startsWith(':') || k.startsWith('v-bind:')) {
          propsPassed.push(k.replace(/^(:|v-bind:)/, ''));
        }
      }
      const eventsBound = node.events ? Object.keys(node.events) : [];
      mountedComponents.push({
        tagName: tag,
        refName: am.ref || null,
        propsPassed,
        eventsBound,
        guardExpr,
        evidence: [ev],
      });
    }

    // Recurse children + v-if-conditions (else-if / else branches) + Vue 2 scopedSlots!
    if (node.ifConditions && node.ifConditions.length > 1) {
      for (let i = 1; i < node.ifConditions.length; i += 1) {
        visit(node.ifConditions[i].block, ancestorGuards);
      }
    }
    for (const ch of node.children || []) {
      visit(ch, nextGuards);
    }
    if (node.scopedSlots) {
      for (const slotBlock of Object.values(node.scopedSlots)) {
        visit(slotBlock, nextGuards);
      }
    }
  }

  visit(ast, []);
  return {
    triggers,
    inlineTemplateGuards,
    mountedComponents,
    tableColumnProps,
    inlineEnums,
    routerLinks,
    slots: [...new Set(slots)],
    templateMethodCallArgs,
  };
}

function parseAllSfcs(consoleRoot = DEFAULT_CONSOLE_ROOT) {
  const srcRoot = path.join(consoleRoot, 'src');
  const vueFiles = walkFiles(srcRoot, ['.vue']).sort();
  const envProd = readEnvFile(consoleRoot, '.env.prod');

  const filesMap = {};
  const parseErrors = [];

  for (const absFile of vueFiles) {
    const rel = toPosixRel(consoleRoot, absFile);
    const source = fs.readFileSync(absFile, 'utf8');
    const totalLines = source.split(/\r?\n/).length;

    let desc;
    try {
      desc = sfc.parse({ source, filename: absFile, needMap: false });
    } catch (e) {
      parseErrors.push({ file: rel, stage: 'sfc_parse', message: e.message });
      continue;
    }

    const realSfcErrors = (desc.errors || []).map(String).filter((m) => !VOID_TAG_WARNING_RE.test(m));
    if (realSfcErrors.length > 0) {
      parseErrors.push({ file: rel, stage: 'sfc_errors', message: realSfcErrors[0] });
      continue;
    }

    let tplFacts = {
      triggers: [],
      inlineTemplateGuards: [],
      mountedComponents: [],
      tableColumnProps: [],
      inlineEnums: [],
      routerLinks: [],
      slots: [],
      templateMethodCallArgs: {},
    };

    if (desc.template && desc.template.content) {
      const tplStartLine = lineNumberAtOffset(source, desc.template.start);
      try {
        const compiled = sfc.compileTemplate({
          source: desc.template.content,
          filename: absFile,
          isProduction: false,
          compilerOptions: { outputSourceRange: true },
        });
        tplFacts = analyzeTemplateAst(compiled.ast, desc.template.content, rel, tplStartLine);
      } catch (e) {
        parseErrors.push({ file: rel, stage: 'template_compile', message: e.message });
      }
    }

    const scriptBlock = desc.script || desc.scriptSetup;
    let scriptFacts = null;
    if (scriptBlock && scriptBlock.content) {
      const scriptLineOffset = lineNumberAtOffset(source, scriptBlock.start) - 1;
      try {
        scriptFacts = analyzeScriptAst(scriptBlock.content, absFile, rel, consoleRoot, envProd, scriptLineOffset);
      } catch (e) {
        parseErrors.push({ file: rel, stage: 'script_babel', message: e.message });
      }
    }

    // Merge templateMethodCallArgs into script methodCallArgs
    const mergedMethodCallArgs = { ...(scriptFacts?.methodCallArgs || {}) };
    for (const [fnName, lits] of Object.entries(tplFacts.templateMethodCallArgs)) {
      mergedMethodCallArgs[fnName] = [...(mergedMethodCallArgs[fnName] || []), ...lits];
    }

    // Combine router-links with script outboundNavigations
    const outboundNavigations = [
      ...(scriptFacts?.outboundNavigations || []),
      ...tplFacts.routerLinks,
    ];

    filesMap[rel] = {
      file: rel,
      totalLines,
      isScriptSetup: Boolean(desc.scriptSetup && !desc.script),
      optionsMeta: {
        ...(scriptFacts?.optionsMeta || { name: null, mixins: [], components: {}, props: [], emits: [] }),
        slots: tplFacts.slots,
      },
      imports: scriptFacts?.imports || [],
      routeInputs: scriptFacts?.routeInputs || { query: [], params: [] },
      apiCallSites: scriptFacts?.apiCallSites || [],
      methodCallArgs: mergedMethodCallArgs,
      refMethodCalls: scriptFacts?.refMethodCalls || [],
      globalDrawerCalls: scriptFacts?.globalDrawerCalls || [],
      outboundNavigations,
      stateAndStorage: scriptFacts?.stateAndStorage || {
        vuexReads: [], vuexWrites: [], storageReads: [], storageWrites: [], busEmits: [], busListens: [],
      },
      uiSemantics: {
        triggers: tplFacts.triggers,
        formValidationRules: scriptFacts?.formValidationRules || [],
        inlineEnums: [...tplFacts.inlineEnums, ...(scriptFacts?.staticEnums || [])],
        externalCapabilities: scriptFacts?.externalCapabilities || [],
        tableColumnProps: tplFacts.tableColumnProps,
      },
      mountedComponents: tplFacts.mountedComponents,
      inlineTemplateGuards: tplFacts.inlineTemplateGuards,
      scriptFeatureFlags: scriptFacts?.scriptFeatureFlags || [],
    };
  }

  let totalApiCallSites = 0;
  let totalDirectHttp = 0;
  let totalTriggers = 0;
  let totalInlineEnums = 0;
  for (const f of Object.values(filesMap)) {
    totalApiCallSites += f.apiCallSites.length;
    totalDirectHttp += f.apiCallSites.filter((c) => c.callStyle === 'direct_http').length;
    totalTriggers += f.uiSemantics.triggers.length;
    totalInlineEnums += f.uiSemantics.inlineEnums.length;
  }

  return {
    schemaVersion: 'frontend-sfc-facts-ir/0.1',
    counts: {
      vueFiles: vueFiles.length,
      parsedFiles: Object.keys(filesMap).length,
      parseErrors: parseErrors.length,
      totalApiCallSites,
      totalDirectHttp,
      totalTriggers,
      totalInlineEnums,
    },
    parseErrors,
    files: filesMap,
  };
}

if (require.main === module) {
  const outPath = process.argv[2];
  const res = parseAllSfcs(DEFAULT_CONSOLE_ROOT);
  if (outPath) {
    fs.mkdirSync(path.dirname(outPath), { recursive: true });
    fs.writeFileSync(outPath, JSON.stringify(res, null, 2), 'utf8');
  }
  console.log(JSON.stringify(res.counts, null, 2));
  if (res.counts.parseErrors > 0) process.exitCode = 1;
}

module.exports = { parseAllSfcs };
