const fs = require('fs');
const path = require('path');

const OUT_IR = path.resolve(__dirname, '../../out/ir');
const CONSOLE_ROOT = path.resolve(__dirname, '../../../console-main/console');

// Pure-method lazy-cache mixins (no lifecycle hooks; methods only run when explicitly invoked by host or sibling mixin)
const PURE_METHOD_MIXINS = new Set([
  'src/common/mixins/requestDataMixins.js',
]);
const VUE_LIFECYCLE_HOOKS = new Set([
  'beforeCreate', 'created', 'beforeMount', 'mounted',
  'beforeUpdate', 'updated', 'activated', 'deactivated',
  'beforeDestroy', 'destroyed', 'beforeRouteEnter', 'beforeRouteUpdate', 'beforeRouteLeave',
  '<top_level>',
]);

const GLOBAL_DRAWER_MAP = {
  toMember: 'src/components/xhyDrawer/memberDrawer.vue',
  toUser: 'src/components/xhyDrawer/userDrawer.vue',
  toDepart: 'src/components/xhyDrawer/departDrawer.vue',
};

const GLOBAL_DRAWER_FILES = new Set(Object.values(GLOBAL_DRAWER_MAP));

function normalizeTag(tag) {
  return String(tag || '').replace(/[-_]/g, '').toLowerCase();
}

function makeComponentId(relPath) {
  const clean = relPath
    .replace(/^src\//, '')
    .replace(/\.vue$/i, '')
    .replace(/[^a-zA-Z0-9_]+/g, '__');
  return `comp__${clean}`;
}

function inferComponentKind(relPath, sfcFact) {
  const lower = relPath.toLowerCase();
  if (lower.includes('drawer')) return 'drawer';
  if (lower.includes('dialog') || lower.includes('modal') || lower.includes('pop') || lower.includes('box')) return 'dialog';
  if (lower.includes('select') || lower.includes('choose') || lower.includes('picker')) return 'selector';
  if (lower.includes('table') || lower.includes('list') || lower.includes('agenda')) return 'table_widget';
  if (lower.includes('form') || lower.includes('edit') || lower.includes('input')) return 'form_widget';
  if (lower.includes('layout') || lower.includes('home.vue')) return 'layout';
  if ((sfcFact?.uiSemantics?.tableColumnProps?.length || 0) > 0) return 'table_widget';
  return 'other';
}

function shortCallName(callSite) {
  if (callSite.apiExportRef) {
    return callSite.apiExportRef.split('#').pop().replace(/[^a-zA-Z0-9_]/g, '_');
  }
  const p = callSite.directHttp?.normalizedPath || 'direct';
  const seg = p.split('/').filter(Boolean).slice(-1)[0] || 'direct';
  return seg.replace(/[^a-zA-Z0-9_]/g, '_') || 'direct';
}

function buildDependencyGraph(irDir = OUT_IR) {
  const routerIr = JSON.parse(fs.readFileSync(path.join(irDir, 'router.json'), 'utf8'));
  const apiIr = JSON.parse(fs.readFileSync(path.join(irDir, 'api-modules.json'), 'utf8'));
  const sfcIr = JSON.parse(fs.readFileSync(path.join(irDir, 'sfc-facts.json'), 'utf8'));
  const jsIr = JSON.parse(fs.readFileSync(path.join(irDir, 'js-modules.json'), 'utf8'));

  const sfcFiles = sfcIr.files;
  const jsFiles = jsIr.files;

  // Map only genuine HTTP API exports (ignore FetchCache & non-HTTP cos utilities)
  const httpApiByRef = {};
  for (const exp of apiIr.exports) {
    if (exp.httpCalls && exp.httpCalls.length > 0) {
      httpApiByRef[exp.apiExportRef] = exp;
    }
  }

  // Router lookups for resolving outboundNavigations
  const routeByPath = {};
  const routeByName = {};
  const routeComponentFiles = new Set();
  for (const r of routerIr.routes) {
    if (!routeByPath[r.fullPath]) routeByPath[r.fullPath] = r.pageId;
    if (r.routeName && !routeByName[r.routeName]) routeByName[r.routeName] = r.pageId;
    if (r.routeKind === 'page' && r.componentFile) {
      routeComponentFiles.add(r.componentFile);
    }
  }

  // Count how many layout routes share the same layout shell component (e.g. src/views/Home.vue used by 23 layouts)
  const layoutComponentCount = new Map();
  for (const r of routerIr.routes) {
    if (r.routeKind === 'layout' && r.componentFile) {
      layoutComponentCount.set(r.componentFile, (layoutComponentCount.get(r.componentFile) || 0) + 1);
    }
  }
  const sharedLayoutShellFiles = new Set(
    [...layoutComponentCount.entries()].filter(([, cnt]) => cnt >= 3).map(([f]) => f)
  );

  function resolveChildComponents(sfcFact) {
    if (!sfcFact) return [];
    const tagToFile = {};
    // From optionsMeta.components
    for (const [k, info] of Object.entries(sfcFact.optionsMeta?.components || {})) {
      if (info?.filePath) tagToFile[normalizeTag(k)] = { filePath: info.filePath, evidence: info.evidence };
    }
    // From imports (.vue) — covers <script setup> and implicit imports
    for (const imp of sfcFact.imports || []) {
      if (imp.resolved && imp.resolved.endsWith('.vue')) {
        const nk = normalizeTag(imp.local);
        if (!tagToFile[nk]) tagToFile[nk] = { filePath: imp.resolved, evidence: imp.evidence };
      }
    }

    const result = [];
    const mountedByFile = new Map();
    for (const mc of sfcFact.mountedComponents || []) {
      const hit = tagToFile[normalizeTag(mc.tagName)];
      if (!hit) continue;
      if (!mountedByFile.has(hit.filePath)) {
        mountedByFile.set(hit.filePath, {
          filePath: hit.filePath,
          tagName: mc.tagName,
          mountStatus: 'mounted',
          refNames: [],
          guardExprs: [],
          evidence: [],
        });
      }
      const entry = mountedByFile.get(hit.filePath);
      if (mc.refName && !entry.refNames.includes(mc.refName)) entry.refNames.push(mc.refName);
      if (mc.guardExpr && !entry.guardExprs.includes(mc.guardExpr)) entry.guardExprs.push(mc.guardExpr);
      entry.evidence.push(...mc.evidence);
    }

    // Registered in optionsMeta.components but NOT statically mounted in <template>:
    // keep as registered_only -> candidate certainty (never confirmed!)
    for (const [tag, info] of Object.entries(sfcFact.optionsMeta?.components || {})) {
      if (info?.filePath && !mountedByFile.has(info.filePath)) {
        mountedByFile.set(info.filePath, {
          filePath: info.filePath,
          tagName: tag,
          mountStatus: 'registered_only',
          refNames: [],
          guardExprs: [],
          evidence: [info.evidence],
        });
      }
    }

    // Match refMethodCalls to each child component
    for (const entry of mountedByFile.values()) {
      const refMethods = [];
      for (const rc of sfcFact.refMethodCalls || []) {
        if (entry.refNames.includes(rc.refName)) {
          if (!refMethods.includes(rc.methodName)) refMethods.push(rc.methodName);
        }
      }
      result.push({
        ...entry,
        refMethodsCalled: refMethods,
        evidence: [...new Set(entry.evidence)],
      });
    }
    return result;
  }

  const sourceTextCache = new Map();
  function readConsoleSource(relPath) {
    if (!relPath) return '';
    if (!sourceTextCache.has(relPath)) {
      const full = path.join(CONSOLE_ROOT, relPath);
      sourceTextCache.set(relPath, fs.existsSync(full) ? fs.readFileSync(full, 'utf8') : '');
    }
    return sourceTextCache.get(relPath);
  }

  function getReachableMixinCalls(relFile, hostSfc, mx, jf) {
    const sites = jf?.apiCallSites || [];
    if (!PURE_METHOD_MIXINS.has(mx.mixinPath)) return sites;
    const parts = [readConsoleSource(relFile)];
    for (const otherMx of hostSfc?.optionsMeta?.mixins || []) {
      if (otherMx.mixinPath && otherMx.mixinPath !== mx.mixinPath) {
        parts.push(readConsoleSource(otherMx.mixinPath));
      }
    }
    const combined = parts.join('\n');
    return sites.filter((cs) => {
      const m = cs.methodOrHook;
      if (!m || VUE_LIFECYCLE_HOOKS.has(m)) return true;
      const re = new RegExp(`\\b${m.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}\\b`);
      return re.test(combined);
    });
  }

  // Helper: check if a vue file has direct or transitive HTTP API calls
  const hasApiMemo = new Map();
  function fileHasHttpApi(relFile, visiting = new Set()) {
    if (hasApiMemo.has(relFile)) return hasApiMemo.get(relFile);
    if (visiting.has(relFile)) return false;
    visiting.add(relFile);
    const f = sfcFiles[relFile];
    if (!f) {
      hasApiMemo.set(relFile, false);
      return false;
    }
    const directHas = (f.apiCallSites || []).some((c) => c.callStyle === 'direct_http' || Boolean(httpApiByRef[c.apiExportRef]));
    if (directHas) {
      hasApiMemo.set(relFile, true);
      return true;
    }
    for (const mx of f.optionsMeta?.mixins || []) {
      const jf = jsFiles[mx.mixinPath];
      const reachable = getReachableMixinCalls(relFile, f, mx, jf);
      if (reachable.some((c) => c.callStyle === 'direct_http' || Boolean(httpApiByRef[c.apiExportRef]))) {
        hasApiMemo.set(relFile, true);
        return true;
      }
    }
    for (const ch of resolveChildComponents(f)) {
      if (fileHasHttpApi(ch.filePath, visiting)) {
        hasApiMemo.set(relFile, true);
        return true;
      }
    }
    hasApiMemo.set(relFile, false);
    return false;
  }

  const CERTAINTY_RANK = { candidate: 0, conditional: 1, confirmed: 2 };
  function minCertainty(a, b) {
    return CERTAINTY_RANK[a] <= CERTAINTY_RANK[b] ? a : b;
  }

  // Pass 1: Walk from every page/layout route to compute referencedByPages for every referenced .vue component
  // Propagates ancestor certainty (e.g. candidate from registered_only) down to all descendants!
  const compRefPages = new Map(); // relFile -> Map<pageId, { viaGlobalMixin, triggerHint, invocationChain, impactCertainty, evidence }>
  function recordCompRef(compFile, pageId, info) {
    if (!compRefPages.has(compFile)) compRefPages.set(compFile, new Map());
    const m = compRefPages.get(compFile);
    const existing = m.get(pageId);
    if (!existing || CERTAINTY_RANK[info.impactCertainty] > CERTAINTY_RANK[existing.impactCertainty]) {
      m.set(pageId, {
        pageId,
        viaGlobalMixin: info.viaGlobalMixin,
        triggerHint: info.triggerHint || null,
        invocationChain: info.invocationChain,
        impactCertainty: info.impactCertainty,
        evidence: [...new Set(info.evidence)],
      });
    }
  }

  for (const r of routerIr.routes) {
    if ((r.routeKind !== 'page' && r.routeKind !== 'layout') || !r.componentFile || !sfcFiles[r.componentFile]) continue;

    const bestVisitedRank = new Map([[r.componentFile, CERTAINTY_RANK.confirmed]]);

    function dfs(curFile, chain, depth, ancestorCertainty, fromLayoutShell = false) {
      if (depth > 8) return;
      const f = sfcFiles[curFile];
      if (!f) return;

      // Global drawer calls via commonMixins.drawerOpen
      for (const gd of f.globalDrawerCalls || []) {
        const dFile = GLOBAL_DRAWER_MAP[gd.drawerType];
        if (dFile && sfcFiles[dFile]) {
          recordCompRef(dFile, r.pageId, {
            viaGlobalMixin: true,
            triggerHint: `drawerOpen(${gd.drawerType})`,
            invocationChain: [...chain, makeComponentId(dFile)],
            impactCertainty: minCertainty(ancestorCertainty, 'conditional'),
            evidence: gd.evidence,
          });
        }
      }

      for (const ch of resolveChildComponents(f)) {
        if (!sfcFiles[ch.filePath] || ch.filePath === r.componentFile) continue;
        let localCertainty;
        let triggerHint;
        if (ch.mountStatus === 'registered_only') {
          localCertainty = 'candidate';
          triggerHint = `${ch.tagName} (registered_only)`;
        } else {
          const isGuarded = ch.guardExprs.length > 0 || ch.refMethodsCalled.length > 0;
          localCertainty = isGuarded ? 'conditional' : 'confirmed';
          triggerHint = ch.refMethodsCalled.length > 0
            ? `$refs.${ch.refNames[0] || ch.tagName}.${ch.refMethodsCalled[0]}()`
            : ch.tagName;
        }
        const effCertainty = minCertainty(ancestorCertainty, localCertainty);
        // When propagating through a shared layout shell (e.g. Home.vue), only record API-bearing
        // or global-drawer descendants so private pure-UI layout chrome remains folded inside Home.vue.
        if (!fromLayoutShell || fileHasHttpApi(ch.filePath) || GLOBAL_DRAWER_FILES.has(ch.filePath)) {
          recordCompRef(ch.filePath, r.pageId, {
            viaGlobalMixin: false,
            triggerHint,
            invocationChain: [...chain, makeComponentId(ch.filePath)],
            impactCertainty: effCertainty,
            evidence: ch.evidence,
          });
        }
        const prevRank = bestVisitedRank.has(ch.filePath) ? bestVisitedRank.get(ch.filePath) : -1;
        if (CERTAINTY_RANK[effCertainty] > prevRank) {
          bestVisitedRank.set(ch.filePath, CERTAINTY_RANK[effCertainty]);
          dfs(ch.filePath, [...chain, ch.tagName], depth + 1, effCertainty, fromLayoutShell);
        }
      }
    }

    // Shared layout shells (e.g. Home.vue used by 23 layout routes): record both the layout shell
    // and propagate references to its mounted API-bearing child components (e.g. messageCenter, SearchPopup).
    if (r.routeKind === 'layout' && sharedLayoutShellFiles.has(r.componentFile)) {
      const shellCompId = makeComponentId(r.componentFile);
      recordCompRef(r.componentFile, r.pageId, {
        viaGlobalMixin: false,
        triggerHint: 'layout shell',
        invocationChain: [r.pageId, shellCompId],
        impactCertainty: 'confirmed',
        evidence: r.evidence,
      });
      dfs(r.componentFile, [r.pageId, shellCompId], 1, 'confirmed', true);
      continue;
    }

    dfs(r.componentFile, [r.pageId], 0, 'confirmed');
  }

  // Pass 2: Classify shared business components vs folded local sub-components
  const sharedComponentFiles = new Set();
  for (const relFile of Object.keys(sfcFiles)) {
    const refCount = compRefPages.get(relFile)?.size || 0;
    const hasApi = fileHasHttpApi(relFile);

    // 1) Shared layout shells (e.g. Home.vue)
    if (sharedLayoutShellFiles.has(relFile)) {
      sharedComponentFiles.add(relFile);
      continue;
    }
    // 2) Route page components that are ALSO mounted as child components by other routes (e.g. chamberActivityEdit.vue mounted by activityEditLive.vue)
    if (routeComponentFiles.has(relFile)) {
      if (refCount >= 1) {
        sharedComponentFiles.add(relFile);
      }
      continue;
    }
    // 3) Global mixin drawers & shared components
    if (GLOBAL_DRAWER_FILES.has(relFile)) {
      sharedComponentFiles.add(relFile);
    } else if (relFile.startsWith('src/components/') && (hasApi || refCount >= 2)) {
      sharedComponentFiles.add(relFile);
    } else if (relFile.startsWith('src/views/') && refCount >= 3) {
      sharedComponentFiles.add(relFile);
    }
  }

  // Helper: map method name -> triggerLabel from a component's uiSemantics.triggers
  function resolveTriggerLabel(methodOrHook, sfcFact) {
    if (['created', 'mounted', 'activated', 'beforeRouteEnter'].includes(methodOrHook)) {
      return '初始化';
    }
    if (!sfcFact) return null;
    for (const tr of sfcFact.uiSemantics?.triggers || []) {
      if (tr.handler === methodOrHook || tr.handler.startsWith(`${methodOrHook}(`)) {
        return tr.label || tr.handler;
      }
    }
    if (/^(get|load|init|fetch).*Detail$|^init|^getList$/i.test(methodOrHook)) {
      return '初始化/加载';
    }
    return null;
  }

  function resolveQuerySuffix(callSite, request, parameters = []) {
    const path = request.normalizedPath;
    if (request.urlDynamicKind !== 'suffix_concat' || !path?.endsWith('{*}') || request.dynamicParts.length !== 1) {
      return request;
    }
    const source = request.dynamicParts[0].replace(/\s+/g, '');
    const parts = source.match(/^([A-Za-z_$][\w$]*)(?:\.([A-Za-z_$][\w$]*))?$/);
    if (!parts) return request;

    const index = parameters.indexOf(parts[1]);
    const argument = callSite.urlQueryArgs?.find((arg) => arg.index === index && arg.property === parts[2]);
    if (!argument) return request;
    return {
      ...request,
      effectiveRequest: { ...request.effectiveRequest, queryFields: argument.fields },
      normalizedPath: path.slice(0, -3),
      urlDynamicKind: 'static',
      dynamicParts: [],
    };
  }

  // Helper: expand suffix_concat variants for a callSite using caller file's methodCallArgs + literalArgs
  function computeExpandedVariants(callSite, apiCallDef, hostSfc) {
    if (!apiCallDef || apiCallDef.urlDynamicKind !== 'suffix_concat' || !apiCallDef.normalizedPath) {
      return { expandedVariants: [], partial: false };
    }
    const candidates = new Set();
    // 1) Direct literal args on callSite (beyond arg 0)
    for (let i = 1; i < (callSite.literalArgs || []).length; i += 1) {
      if (typeof callSite.literalArgs[i] === 'string' && callSite.literalArgs[i]) {
        candidates.add(callSite.literalArgs[i]);
      }
    }
    // 2) Method call args from template/script for enclosing method (e.g., move('Up'), move('Down'))
    const mArgs = hostSfc?.methodCallArgs?.[callSite.methodOrHook] || [];
    for (const a of mArgs) {
      if (typeof a === 'string' && a && !a.includes(' ')) {
        candidates.add(a);
      }
    }

    const variants = [];
    for (const v of candidates) {
      // If v starts with '?', strip query part for path matching
      const suffixPath = v.includes('?') ? v.split('?')[0] : v;
      variants.push({
        variantKey: v,
        candidatePath: apiCallDef.normalizedPath.replace('{*}', suffixPath),
      });
    }
    return {
      expandedVariants: variants,
      partial: variants.length === 0,
    };
  }

  // Collect HTTP calls from a single file + its local mixins
  function collectFileHttpCalls(relFile, viaFoldedSubComponent, hostSfcForTrigger) {
    const f = sfcFiles[relFile];
    if (!f) return [];
    const rawCalls = [];

    function pushSites(sites, sourceFile, sourceSfc) {
      for (const cs of sites || []) {
        if (cs.callStyle === 'direct_http') {
          rawCalls.push({
            ...cs,
            sourceFile,
            viaFoldedSubComponent,
            apiCallDef: cs.directHttp,
            triggerLabel: resolveTriggerLabel(cs.methodOrHook, sourceSfc || hostSfcForTrigger),
            expandedVariants: [],
            suffixPartial: false,
          });
        } else if (httpApiByRef[cs.apiExportRef]) {
          const exp = httpApiByRef[cs.apiExportRef];
          for (const hc of exp.httpCalls) {
            const apiCallDef = resolveQuerySuffix(cs, hc, exp.params);
            const { expandedVariants, partial } = computeExpandedVariants(cs, apiCallDef, sourceSfc);
            rawCalls.push({
              ...cs,
              sourceFile,
              viaFoldedSubComponent,
              apiCallDef,
              triggerLabel: resolveTriggerLabel(cs.methodOrHook, sourceSfc || hostSfcForTrigger),
              expandedVariants,
              suffixPartial: partial,
            });
          }
        }
      }
    }

    pushSites(f.apiCallSites, relFile, f);

    // Local mixins (skip uninvoked methods of pure-method lazy-cache mixins)
    for (const mx of f.optionsMeta?.mixins || []) {
      const jf = jsFiles[mx.mixinPath];
      if (jf) {
        pushSites(getReachableMixinCalls(relFile, f, mx, jf), mx.mixinPath, f);
      }
    }
    return rawCalls;
  }

  function resolveOutboundNav(nav) {
    let targetPageId = null;
    if (nav.targetRaw && typeof nav.targetRaw === 'string') {
      const cleanPath = nav.targetRaw.split('?')[0];
      if (routeByPath[cleanPath]) targetPageId = routeByPath[cleanPath];
      else if (routeByName[cleanPath]) targetPageId = routeByName[cleanPath];
    }
    return {
      method: nav.method,
      targetRaw: nav.targetRaw,
      targetPageId,
      queryKeysPassed: nav.queryKeysPassed || [],
      triggerMethod: nav.triggerMethod || null,
      evidence: nav.evidence,
    };
  }

  function mergeState(target, src) {
    if (!src) return;
    for (const k of ['vuexReads', 'vuexWrites', 'storageReads', 'storageWrites', 'busEmits', 'busListens']) {
      target[k].push(...(src[k] || []));
    }
  }

  function dedupeNamed(arr) {
    const seen = new Set();
    const out = [];
    for (const item of arr) {
      const k = `${item.name}|${item.evidence[0]}`;
      if (seen.has(k)) continue;
      seen.add(k);
      out.push(item);
    }
    return out;
  }

  // Pass 3: Build Shared Business Components graph
  const sharedComponents = {};
  for (const compFile of [...sharedComponentFiles].sort()) {
    const compId = makeComponentId(compFile);
    const f = sfcFiles[compFile];
    const visited = new Set([compFile]);
    const collectedCalls = [];
    const state = { vuexReads: [], vuexWrites: [], storageReads: [], storageWrites: [], busEmits: [], busListens: [] };
    const navs = [];
    const triggers = [];
    const rules = [];
    const enums = [];
    const caps = [];

    function walkComp(curFile, depth) {
      if (depth > 6) return;
      const cf = sfcFiles[curFile];
      if (!cf) return;
      collectedCalls.push(...collectFileHttpCalls(curFile, curFile === compFile ? null : curFile, cf));
      mergeState(state, cf.stateAndStorage);
      navs.push(...(cf.outboundNavigations || []).map(resolveOutboundNav));
      triggers.push(...(cf.uiSemantics?.triggers || []));
      rules.push(...(cf.uiSemantics?.formValidationRules || []));
      enums.push(...(cf.uiSemantics?.inlineEnums || []));
      caps.push(...(cf.uiSemantics?.externalCapabilities || []));

      for (const ch of resolveChildComponents(cf)) {
        if (!sfcFiles[ch.filePath] || sharedComponentFiles.has(ch.filePath) || visited.has(ch.filePath)) continue;
        visited.add(ch.filePath);
        walkComp(ch.filePath, depth + 1);
      }
    }
    walkComp(compFile, 0);

    // Sort and assign deterministic callIds
    collectedCalls.sort((a, b) => a.sourceFile.localeCompare(b.sourceFile) || a.line - b.line || (a.apiExportRef || '').localeCompare(b.apiExportRef || ''));
    const apiCalls = collectedCalls.map((c, idx) => ({
      callId: `${compId}__c${String(idx + 1).padStart(3, '0')}__${shortCallName(c)}`,
      ...c,
    }));

    // Exposed ref methods collected from callers across all SFCs
    const refMethodCounts = {};
    for (const otherSfc of Object.values(sfcFiles)) {
      for (const ch of resolveChildComponents(otherSfc)) {
        if (ch.filePath !== compFile) continue;
        for (const m of ch.refMethodsCalled) {
          if (!refMethodCounts[m]) refMethodCounts[m] = { methodName: m, calledByCount: 0, evidence: [] };
          refMethodCounts[m].calledByCount += 1;
          refMethodCounts[m].evidence.push(...ch.evidence);
        }
      }
    }

    const refs = compRefPages.get(compFile) ? [...compRefPages.get(compFile).values()] : [];
    const registrationScope = GLOBAL_DRAWER_FILES.has(compFile) ? 'global_mixin' : 'local_import';

    sharedComponents[compId] = {
      componentId: compId,
      filePath: compFile,
      kind: inferComponentKind(compFile, f),
      registrationScope,
      publicInterface: {
        props: f.optionsMeta?.props || [],
        emits: f.optionsMeta?.emits || [],
        slots: f.optionsMeta?.slots || [],
        exposedRefMethods: Object.values(refMethodCounts).map((x) => ({
          methodName: x.methodName,
          calledByCount: x.calledByCount,
          evidence: [...new Set(x.evidence)].slice(0, 10),
        })),
      },
      referencedByPages: refs,
      apiCalls,
      stateAndStorage: Object.fromEntries(Object.entries(state).map(([k, v]) => [k, dedupeNamed(v)])),
      outboundNavigations: navs,
      uiSemantics: { triggers, formValidationRules: rules, inlineEnums: enums, externalCapabilities: caps },
      evidence: [`${compFile}#L1-L${f.totalLines}`],
    };
  }

  // Pass 4: Build Page Closures for all 458 routes
  const pages = {};
  for (const r of routerIr.routes) {
    const foldedSub = [];
    const sharedRefs = [];
    const mixinsApplied = [];
    const globalDrawers = [];
    const collectedCalls = [];
    const state = { vuexReads: [], vuexWrites: [], storageReads: [], storageWrites: [], busEmits: [], busListens: [] };
    const navs = [];
    const triggers = [];
    const rules = [];
    const enums = [];
    const caps = [];
    const inlineGuards = [];
    const featureFlags = [];
    const queryReads = [];
    const paramReads = [];
    let truncated = false;

    if (r.redirectTarget) {
      navs.push(resolveOutboundNav({
        method: 'route_redirect',
        targetRaw: r.redirectTarget,
        queryKeysPassed: [],
        triggerMethod: null,
        evidence: r.evidence,
      }));
    }

    if (r.routeKind === 'layout' && r.componentFile && sharedLayoutShellFiles.has(r.componentFile)) {
      // Shared layout shell (e.g. Home.vue): link as shared layout component instead of duplicating calls 23x
      sharedRefs.push({
        componentId: makeComponentId(r.componentFile),
        filePath: r.componentFile,
        tagName: path.basename(r.componentFile, '.vue'),
        refMethodsCalled: [],
        impactCertainty: 'confirmed',
        evidence: r.evidence,
      });
    } else if ((r.routeKind === 'page' || r.routeKind === 'layout') && r.componentFile && sfcFiles[r.componentFile]) {
      const entryFile = r.componentFile;
      const visited = new Set([entryFile]);
      const sharedRefSeen = new Set();
      const drawerSeen = new Set();
      const mixinSeen = new Set();

      function walkPage(curFile, depth) {
        if (depth > 8) {
          truncated = true;
          return;
        }
        const f = sfcFiles[curFile];
        if (!f) return;

        collectedCalls.push(...collectFileHttpCalls(curFile, curFile === entryFile ? null : curFile, f));
        mergeState(state, f.stateAndStorage);
        navs.push(...(f.outboundNavigations || []).map(resolveOutboundNav));
        triggers.push(...(f.uiSemantics?.triggers || []));
        rules.push(...(f.uiSemantics?.formValidationRules || []));
        enums.push(...(f.uiSemantics?.inlineEnums || []));
        caps.push(...(f.uiSemantics?.externalCapabilities || []));
        inlineGuards.push(...(f.inlineTemplateGuards || []));
        featureFlags.push(...(f.scriptFeatureFlags || []));
        queryReads.push(...(f.routeInputs?.query || []));
        paramReads.push(...(f.routeInputs?.params || []));

        for (const mx of f.optionsMeta?.mixins || []) {
          if (!mixinSeen.has(mx.mixinPath)) {
            mixinSeen.add(mx.mixinPath);
            mixinsApplied.push(mx);
          }
        }
        for (const gd of f.globalDrawerCalls || []) {
          const dFile = GLOBAL_DRAWER_MAP[gd.drawerType];
          const compId = makeComponentId(dFile);
          if (!drawerSeen.has(gd.drawerType)) {
            drawerSeen.add(gd.drawerType);
            globalDrawers.push({ drawerType: gd.drawerType, componentId: compId, evidence: gd.evidence });
          }
          if (!mixinSeen.has('src/common/mixins/commonMixins.js')) {
            mixinSeen.add('src/common/mixins/commonMixins.js');
            mixinsApplied.push({
              mixinPath: 'src/common/mixins/commonMixins.js',
              scope: 'global_invoked',
              evidence: gd.evidence,
            });
          }
        }

        for (const ch of resolveChildComponents(f)) {
          if (!sfcFiles[ch.filePath] || ch.filePath === entryFile) continue;
          if (sharedComponentFiles.has(ch.filePath)) {
            const compId = makeComponentId(ch.filePath);
            if (!sharedRefSeen.has(compId)) {
              sharedRefSeen.add(compId);
              let certainty;
              if (ch.mountStatus === 'registered_only') {
                certainty = 'candidate';
              } else {
                const isGuarded = ch.guardExprs.length > 0 || ch.refMethodsCalled.length > 0 || (sharedComponents[compId]?.apiCalls || []).some((c) => Boolean(c.invocationGuard));
                certainty = isGuarded ? 'conditional' : 'confirmed';
              }
              sharedRefs.push({
                componentId: compId,
                filePath: ch.filePath,
                tagName: ch.tagName,
                refMethodsCalled: ch.refMethodsCalled,
                impactCertainty: certainty,
                evidence: ch.evidence,
              });
            }
          } else if (!visited.has(ch.filePath) && ch.mountStatus === 'mounted') {
            visited.add(ch.filePath);
            foldedSub.push({
              filePath: ch.filePath,
              tagName: ch.tagName,
              refNames: ch.refNames,
              evidence: ch.evidence,
            });
            walkPage(ch.filePath, depth + 1);
          }
        }
      }

      walkPage(entryFile, 0);
    }

    collectedCalls.sort((a, b) => a.sourceFile.localeCompare(b.sourceFile) || a.line - b.line || (a.apiExportRef || '').localeCompare(b.apiExportRef || ''));
    const apiCalls = collectedCalls.map((c, idx) => ({
      callId: `${r.pageId}__c${String(idx + 1).padStart(3, '0')}__${shortCallName(c)}`,
      ...c,
    }));

    pages[r.pageId] = {
      route: r,
      queryParamsRead: dedupeNamed(queryReads),
      routeParamsRead: dedupeNamed(paramReads),
      componentClosure: {
        entryFile: r.componentFile,
        foldedLocalSubComponents: foldedSub,
        sharedComponentsReferenced: sharedRefs,
        mixinsApplied,
        globalDrawersInvoked: globalDrawers,
        truncated,
      },
      apiCalls,
      stateAndStorage: Object.fromEntries(Object.entries(state).map(([k, v]) => [k, dedupeNamed(v)])),
      outboundNavigations: navs,
      uiSemantics: { triggers, formValidationRules: rules, inlineEnums: enums, externalCapabilities: caps },
      inlineTemplateGuards: inlineGuards,
      scriptFeatureFlags: featureFlags,
    };
  }

  // Track which apiExportRefs are used anywhere in SFCs or JS modules (for dead-API audit)
  const usedApiExportRefs = new Set();
  for (const f of Object.values(sfcFiles)) {
    for (const c of f.apiCallSites || []) {
      if (c.apiExportRef) usedApiExportRefs.add(c.apiExportRef);
    }
    for (const imp of f.imports || []) {
      if (imp.resolved?.startsWith('src/api/') && imp.imported && imp.imported !== '*') {
        usedApiExportRefs.add(`${imp.resolved}#${imp.imported}`);
      }
    }
  }
  for (const f of Object.values(jsFiles)) {
    for (const c of f.apiCallSites || []) {
      if (c.apiExportRef) usedApiExportRefs.add(c.apiExportRef);
    }
    for (const imp of f.imports || []) {
      if (imp.resolved?.startsWith('src/api/') && imp.imported && imp.imported !== '*') {
        usedApiExportRefs.add(`${imp.resolved}#${imp.imported}`);
      }
    }
  }

  const totalPageCalls = Object.values(pages).reduce((acc, p) => acc + p.apiCalls.length, 0);
  const totalCompCalls = Object.values(sharedComponents).reduce((acc, c) => acc + c.apiCalls.length, 0);
  const totalFolded = Object.values(pages).reduce((acc, p) => acc + p.componentClosure.foldedLocalSubComponents.length, 0);

  return {
    schemaVersion: 'frontend-dependency-graph/0.1',
    counts: {
      totalPages: Object.keys(pages).length,
      sharedComponents: Object.keys(sharedComponents).length,
      totalFoldedLocalSubComponents: totalFolded,
      totalPageApiCalls: totalPageCalls,
      totalSharedComponentApiCalls: totalCompCalls,
      usedApiExportRefs: usedApiExportRefs.size,
      totalHttpApiExports: Object.keys(httpApiByRef).length,
    },
    permissionFacts: routerIr.permissionFacts,
    usedApiExportRefs: [...usedApiExportRefs].sort(),
    pages,
    sharedComponents,
  };
}

if (require.main === module) {
  const outPath = process.argv[2] || path.join(OUT_IR, 'dependency-graph.json');
  const res = buildDependencyGraph(OUT_IR);
  fs.mkdirSync(path.dirname(outPath), { recursive: true });
  fs.writeFileSync(outPath, JSON.stringify(res, null, 2), 'utf8');
  console.log(JSON.stringify(res.counts, null, 2));
}

module.exports = { buildDependencyGraph };
