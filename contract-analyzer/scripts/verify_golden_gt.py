"""自检 100 份独立标注的 Ground Truth（benchmark/golden-100/ground-truth/G-*.json）：
1. 核查 100 个 goldenId 是否全部齐全且与 manifest.json 一致；
2. 核查每条 evidenceSpan 的文件是否存在于 xhy-5.11/xhy 且行号不越界；
3. 拦截 notes 中遗留的生成过程自纠文本，输出质量统计与待修条目。
"""
import json
import re
from collections import Counter
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
REPO = BASE.parent / "xhy-5.11" / "xhy"
GDIR = BASE / "benchmark" / "golden-100"
MANIFEST = GDIR / "manifest.json"
GT_DIR = GDIR / "ground-truth"

_LINE_CACHE = {}
SELF_CORRECTION = re.compile(
    r"\bwait[-\s:]+(?:check|unable to undo)\b"
    r"|\b(?:unable to|cannot|can't) (?:undo|revise|edit) (?:the )?(?:prior|previous|already emitted)\b"
    r"|\bcorrection on tables(?:Read|Written)\b|\bfinish already execute[ds]?\b"
    r"|无法(?:回改|撤回)(?:前面|已经输出|已输出)|(?:前面|刚才)(?:把.+)?写错了",
    re.IGNORECASE,
)


def line_count(rel_file: str):
    if rel_file not in _LINE_CACHE:
        p = (REPO / rel_file).resolve()
        if not p.is_file() or REPO.resolve() not in p.parents:
            _LINE_CACHE[rel_file] = None
        else:
            _LINE_CACHE[rel_file] = len(p.read_text(encoding="utf-8-sig", errors="replace").splitlines())
    return _LINE_CACHE[rel_file]


def main():
    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    missing = []
    errors = []
    stats = Counter()
    span_errors = 0

    for ep in manifest["endpoints"]:
        gid = ep["goldenId"]
        p = GT_DIR / f"{gid}.json"
        if not p.is_file():
            missing.append(gid)
            continue
        gt = json.loads(p.read_text(encoding="utf-8"))
        stats["present"] += 1
        stats["inputs"] += len(gt.get("inputs") or [])
        stats["tablesRead"] += len((gt.get("effects") or {}).get("tablesRead") or [])
        stats["tablesWritten"] += len((gt.get("effects") or {}).get("tablesWritten") or [])
        stats["outboundFeign"] += len((gt.get("effects") or {}).get("outboundFeign") or [])
        notes = gt.get("notes")
        if not isinstance(notes, str):
            errors.append((gid, "notes must be a string"))
        elif marker := SELF_CORRECTION.search(notes):
            errors.append((gid, f"unresolved self-correction in notes: {marker.group(0)}"))
        spans = gt.get("evidenceSpans") or []
        stats["spans"] += len(spans)
        if not spans:
            errors.append((gid, "empty evidenceSpans"))
            span_errors += 1
        for sp in spans:
            f = sp.get("file") or ""
            ln = sp.get("line")
            lc = line_count(f)
            if lc is None:
                errors.append((gid, f"file not found: {f}"))
                span_errors += 1
            elif not isinstance(ln, int) or ln < 1 or ln > lc:
                errors.append((gid, f"line out of bounds ({lc}): {f}#L{ln}"))
                span_errors += 1

    report = {
        "totalExpected": len(manifest["endpoints"]),
        "present": stats["present"],
        "missing": missing,
        "errorCount": len(errors),
        "errors": errors,
        "totals": dict(stats),
    }
    (GDIR / "gt-sanity-report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"GT Sanity Check: present={stats['present']}/{len(manifest['endpoints'])}, "
          f"missing={len(missing)}, span_errors={span_errors}, errors={len(errors)}")
    print("Totals:", dict(stats))
    for e in errors[:15]:
        print("  ERR:", e)
    return 1 if missing or errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
