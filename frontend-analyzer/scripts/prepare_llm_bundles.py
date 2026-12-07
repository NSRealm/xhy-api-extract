"""Phase 2: Pack self-contained frontend-llm-bundle/0.1 JSON slices and mutex shards for LLM narration.

Each bundle includes deterministic contract facts (4-layer permissions, per-callsite callIds,
invocationGuards, matched backend routeIds, shared component summaries, diagnostics), inlined
frontend crosscutting rules, and exact line-numbered source slices with explicit SLICE_TRUNCATED
diagnostics whenever budget truncation occurs.
"""
import argparse
from collections import defaultdict
import json
from pathlib import Path
import re

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
WORKSPACE_ROOT = FRONTEND_ROOT.parent
CONSOLE_ROOT = WORKSPACE_ROOT / "console-main" / "console"
OUT_DIR = FRONTEND_ROOT / "out"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
COMPONENTS_DIR = OUT_DIR / "components"
NARRATIVES_DIR = OUT_DIR / "pages" / "narratives"
BUNDLES_DIR = OUT_DIR / "llm-bundles"
RULES_PATH = FRONTEND_ROOT / "rules" / "frontend-crosscutting-rules.json"
GT_PATH = FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json"


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


SECRET_LINE_PATTERNS = [
    # Query-string / URL embedded secrets: e.g. client_secret=xxxx
    (
        re.compile(r"(\b(?:client_secret|app_?secret|secret_?key|access_?key_?secret|api_?secret)\s*=\s*)([A-Za-z0-9_\-]{8,})", re.I),
        r"\1<REDACTED_SECRET>",
    ),
    # JS object/variable string literal assignments: e.g. client_secret: 'xxxx' or appSecret = "xxxx"
    (
        re.compile(r"(\b(?:client_secret|app_?secret|secret_?key|secret_?id|private_?key|access_?key_?secret|api_?secret)\s*[:=]\s*['\"])([^'\"\n]{8,})(['\"])", re.I),
        r"\1<REDACTED_SECRET>\3",
    ),
]


def redact_source_line(line: str) -> tuple[str, int]:
    """Redact hardcoded secret values in a single line while preserving exact line count & numbering."""
    redacted = line
    count = 0
    for pat, repl in SECRET_LINE_PATTERNS:
        redacted, n = pat.subn(repl, redacted)
        count += n
    return redacted, count


def number_lines(lines: list[str], start_line: int, end_line: int) -> tuple[str, int]:
    """Format 1-based inclusive [start_line, end_line] with exact source line numbers and secret redaction."""
    out = []
    redactions = 0
    for ln in range(max(1, start_line), min(len(lines), end_line) + 1):
        clean_line, n = redact_source_line(lines[ln - 1])
        redactions += n
        out.append(f"{ln}: {clean_line}")
    return "\n".join(out), redactions


def find_vue_section_ranges(lines: list[str]) -> dict:
    """Locate 1-based line ranges of <template>, <script>, and <style> blocks in a .vue file."""
    ranges = {"template": None, "script": None, "style": []}
    n = len(lines)
    tpl_start = None
    script_start = None
    for i, raw in enumerate(lines, 1):
        s = raw.strip()
        if tpl_start is None and s.startswith("<template"):
            tpl_start = i
        if s.startswith("</template>") and tpl_start is not None:
            ranges["template"] = (tpl_start, i)
        if script_start is None and (s.startswith("<script") and not s.startswith("</script")):
            script_start = i
        if s.startswith("</script>") and script_start is not None:
            ranges["script"] = (script_start, i)
    if tpl_start is not None and ranges["template"] is None:
        ranges["template"] = (tpl_start, n)
    if script_start is not None and ranges["script"] is None:
        ranges["script"] = (script_start, n)
    return ranges


def extract_key_evidence_lines(contract: dict, rel_file: str) -> list[int]:
    """Collect 1-based line numbers referenced in deterministic facts for rel_file."""
    key_lines = set()

    def scan(obj):
        if isinstance(obj, str) and obj.startswith(f"{rel_file}#L"):
            part = obj.split("#L", 1)[1]
            s = int(part.split("-")[0])
            key_lines.add(s)
        elif isinstance(obj, list):
            for x in obj:
                scan(x)
        elif isinstance(obj, dict):
            for v in obj.values():
                scan(v)

    scan(contract)
    return sorted(key_lines)


def merge_windows(lines_idx: list[int], total: int, radius: int = 8) -> list[tuple[int, int]]:
    if not lines_idx:
        return []
    wins = []
    for ln in sorted(lines_idx):
        lo = max(1, ln - radius)
        hi = min(total, ln + radius)
        if wins and lo <= wins[-1][1] + 2:
            wins[-1] = (wins[-1][0], max(wins[-1][1], hi))
        else:
            wins.append((lo, hi))
    return wins


def slice_source_file(rel_file: str, contract: dict, budget_lines: int) -> tuple[dict, bool]:
    abs_path = CONSOLE_ROOT / rel_file
    if not abs_path.is_file():
        return {"file": rel_file, "totalLines": 0, "truncated": True, "includedRanges": [], "content": ""}, True

    lines = abs_path.read_text(encoding="utf-8", errors="replace").splitlines()
    total = len(lines)

    # Strip <style> blocks for .vue files to save huge irrelevant CSS lines
    if rel_file.endswith(".vue"):
        secs = find_vue_section_ranges(lines)
        useful_ranges = []
        if secs["template"]:
            useful_ranges.append(secs["template"])
        if secs["script"]:
            useful_ranges.append(secs["script"])
        if not useful_ranges:
            useful_ranges = [(1, total)]
    else:
        useful_ranges = [(1, total)]

    useful_len = sum(hi - lo + 1 for lo, hi in useful_ranges)
    if useful_len <= budget_lines:
        chunks = []
        redacted_count = 0
        for lo, hi in useful_ranges:
            ch, rc = number_lines(lines, lo, hi)
            chunks.append(ch)
            redacted_count += rc
        return {
            "file": rel_file,
            "totalLines": total,
            "truncated": False,
            "redactedSecretsCount": redacted_count,
            "includedRanges": [f"L{lo}-L{hi}" for lo, hi in useful_ranges],
            "content": "\n// ---\n".join(chunks),
        }, False

    # Exceeds budget -> prioritize evidence-anchored windows (all API call sites, triggers, guards, navs) + script header
    key_lines = extract_key_evidence_lines(contract, rel_file)
    if rel_file.endswith(".vue"):
        secs = find_vue_section_ranges(lines)
        if secs["script"]:
            # Always include top 60 lines of <script> (imports, mixins, components, data, created/mounted)
            key_lines.extend(range(secs["script"][0], min(secs["script"][1], secs["script"][0] + 60)))
    else:
        key_lines.extend(range(1, min(total, 60)))

    windows = merge_windows(key_lines, total, radius=10)
    selected = []
    used = 0
    for lo, hi in windows:
        wlen = hi - lo + 1
        if used + wlen > budget_lines:
            rem = budget_lines - used
            if rem >= 5:
                selected.append((lo, lo + rem - 1))
                used += rem
            break
        selected.append((lo, hi))
        used += wlen

    if not selected:
        selected = [(1, min(total, budget_lines))]

    chunks = []
    redacted_count = 0
    for lo, hi in selected:
        ch, rc = number_lines(lines, lo, hi)
        chunks.append(ch)
        redacted_count += rc
    return {
        "file": rel_file,
        "totalLines": total,
        "truncated": True,
        "redactedSecretsCount": redacted_count,
        "includedRanges": [f"L{lo}-L{hi}" for lo, hi in selected],
        "content": "\n// ... [SLICE_TRUNCATED] ...\n".join(chunks),
    }, True


def build_bundle(contract: dict, rules_by_id: dict, comps_by_id: dict, max_lines: int) -> dict:
    pid = contract["pageId"]
    entry_file = contract["route"]["componentFile"]
    folded = [s["filePath"] for s in contract["componentClosure"]["foldedLocalSubComponents"]]
    local_mixins = [m["mixinPath"] for m in contract["componentClosure"]["mixinsApplied"] if m["scope"] == "local"]

    source_slices = []
    any_truncated = False
    remaining = max_lines

    files_to_slice = []
    if entry_file:
        files_to_slice.append(("entry", entry_file, int(max_lines * 0.85)))
    for f in folded:
        files_to_slice.append(("folded_subcomponent", f, max(300, int(max_lines * 0.30 // max(1, len(folded))))))
    for m in local_mixins:
        files_to_slice.append(("local_mixin", m, 950))

    for role, rel_file, cap in files_to_slice:
        alloc = min(cap, max(80, remaining))
        sl, trunc = slice_source_file(rel_file, contract, alloc)
        sl["role"] = role
        source_slices.append(sl)
        remaining -= sum(
            int(r.split("-L")[1]) - int(r.split("-L")[0][1:]) + 1
            for r in sl["includedRanges"]
        ) if sl["includedRanges"] else 0
        if trunc:
            any_truncated = True

    diagnostics = list(contract["diagnostics"])
    if any_truncated and not any(d["code"] == "SLICE_TRUNCATED" for d in diagnostics):
        trunc_files = [s["file"] for s in source_slices if s["truncated"]]
        diagnostics.append({
            "diagnosticId": f"{pid}__d_slice_truncated",
            "code": "SLICE_TRUNCATED",
            "severity": "warning",
            "message": f"因上下文切片预算限制，以下源码按关键证据窗口截断：{', '.join(trunc_files)}",
            "relatedCallId": None,
            "evidence": [f"{trunc_files[0]}#L1"],
        })

    # Compact shared component summaries so LLM knows what each referenced component does
    shared_summaries = []
    for ref in contract["componentClosure"]["sharedComponentsReferenced"]:
        cid = ref["componentId"]
        comp = comps_by_id.get(cid)
        shared_summaries.append({
            "componentId": cid,
            "filePath": ref["filePath"],
            "tagName": ref["tagName"],
            "refMethodsCalled": ref["refMethodsCalled"],
            "impactCertainty": ref["impactCertainty"],
            "kind": comp["kind"] if comp else "other",
            "apiCallCount": len(comp["apiCalls"]) if comp else 0,
            "topApiExports": [c["apiExportRef"] or c["normalizedPath"] for c in (comp["apiCalls"][:8] if comp else [])],
            "evidence": ref["evidence"],
        })

    inlined_rules = [rules_by_id[rid] for rid in contract["crosscuttingRuleIds"] if rid in rules_by_id]

    return {
        "bundleSchema": "frontend-llm-bundle/0.1",
        "pageId": pid,
        "menuDomain": contract["menuDomain"],
        "complexity": contract["complexity"],
        "sourceSnapshot": contract["sourceSnapshot"],
        "route": contract["route"],
        "visibilityAndPermissions": contract["visibilityAndPermissions"],
        "crosscuttingRules": inlined_rules,
        "componentClosure": {
            "entryFile": entry_file,
            "foldedLocalSubComponents": contract["componentClosure"]["foldedLocalSubComponents"],
            "sharedComponentsReferenced": shared_summaries,
            "mixinsApplied": contract["componentClosure"]["mixinsApplied"],
            "globalDrawersInvoked": contract["componentClosure"]["globalDrawersInvoked"],
        },
        "apiCalls": contract["apiCalls"],
        "stateAndStorage": contract["stateAndStorage"],
        "outboundNavigations": contract["outboundNavigations"],
        "uiSemantics": contract["uiSemantics"],
        "diagnostics": diagnostics,
        "sliceTruncated": any_truncated,
        "sourceSlices": source_slices,
    }


def main():
    ap = argparse.ArgumentParser(description="Pack self-contained frontend-llm-bundle/0.1 slices and shards")
    ap.add_argument("--scope", choices=["phase2", "all", "golden30"], default="phase2")
    ap.add_argument("--max-lines", type=int, default=3500, help="Max source lines per bundle before window truncation")
    args = ap.parse_args()

    rules_doc = read_json(RULES_PATH)
    rules_by_id = {r["ruleId"]: r for r in rules_doc["rules"]}
    comps_by_id = {p.stem: read_json(p) for p in sorted(COMPONENTS_DIR.glob("*.json"))}
    gt_doc = read_json(GT_PATH)
    golden_ids = {p["pageId"] for p in gt_doc["pages"]}
    canary_ids = {p["pageId"] for p in gt_doc["pages"] if p["group"] == "canary-10"}

    # Identify existing deterministic_auto narratives (skip LLM queue)
    auto_ids = set()
    for np in NARRATIVES_DIR.glob("*.json"):
        doc = read_json(np)
        if doc.get("generationMode") == "deterministic_auto":
            auto_ids.add(np.stem)

    all_contracts = [read_json(p) for p in sorted(CONTRACTS_DIR.glob("*.json"))]
    selected = []
    for c in all_contracts:
        pid = c["pageId"]
        if args.scope == "golden30" and pid not in golden_ids:
            continue
        if args.scope == "phase2" and not (c["menuDomain"] in ("activitySet", "user") or pid in canary_ids):
            continue
        selected.append(c)

    pages_out_dir = BUNDLES_DIR / "pages"
    shards_dir = BUNDLES_DIR / "shards"
    pages_out_dir.mkdir(parents=True, exist_ok=True)
    shards_dir.mkdir(parents=True, exist_ok=True)

    manifest_items = []
    truncated_count = 0
    for c in selected:
        pid = c["pageId"]
        if pid in auto_ids:
            continue
        bundle = build_bundle(c, rules_by_id, comps_by_id, max_lines=args.max_lines)
        bpath = pages_out_dir / f"{pid}.json"
        write_json(bpath, bundle)
        if bundle["sliceTruncated"]:
            truncated_count += 1
        manifest_items.append({
            "pageId": pid,
            "menuDomain": c["menuDomain"],
            "complexity": c["complexity"],
            "apiCallCount": len(c["apiCalls"]),
            "sliceTruncated": bundle["sliceTruncated"],
            "inGolden30": pid in golden_ids,
            "inCanary10": pid in canary_ids,
            "bundlePath": bpath.relative_to(FRONTEND_ROOT).as_posix(),
        })

    # Write manifest and Phase 2 mutex shards
    write_json(BUNDLES_DIR / "manifest.json", {
        "schemaVersion": "frontend-llm-bundle-manifest/0.1",
        "scope": args.scope,
        "maxLinesPerBundle": args.max_lines,
        "counts": {
            "totalSelectedRoutes": len(selected),
            "skippedAutoNarratives": sum(1 for c in selected if c["pageId"] in auto_ids),
            "bundlesGenerated": len(manifest_items),
            "sliceTruncated": truncated_count,
        },
        "items": manifest_items,
    })

    # Mutex shards for Phase 2 (P2-golden30, P2-activitySet-rest, P2-user-rest)
    p2_golden = [x["pageId"] for x in manifest_items if x["inGolden30"]]
    p2_act_rest = [x["pageId"] for x in manifest_items if not x["inGolden30"] and x["menuDomain"] == "activitySet"]
    p2_user_rest = [x["pageId"] for x in manifest_items if not x["inGolden30"] and x["menuDomain"] == "user"]

    write_json(shards_dir / "P2-golden30.json", {"shardId": "P2-golden30", "pageIds": p2_golden})
    write_json(shards_dir / "P2-activitySet-rest.json", {"shardId": "P2-activitySet-rest", "pageIds": p2_act_rest})
    write_json(shards_dir / "P2-user-rest.json", {"shardId": "P2-user-rest", "pageIds": p2_user_rest})
    write_json(shards_dir / "P2-all.json", {"shardId": "P2-all", "pageIds": sorted(set(p2_golden) | set(p2_act_rest) | set(p2_user_rest))})

    print(json.dumps({
        "scope": args.scope,
        "bundlesGenerated": len(manifest_items),
        "sliceTruncated": truncated_count,
        "shards": {
            "P2-golden30": len(p2_golden),
            "P2-activitySet-rest": len(p2_act_rest),
            "P2-user-rest": len(p2_user_rest),
        },
    }, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
