#!/usr/bin/env python
"""对全部 3,345 条新生成行为说明做软质量离群分析（核验器之外的语义完整性抽查）。"""
import json
import statistics
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]
rows = []
for i in range(1, 11):
    rows += json.loads((BASE / f"out/llm-bundles/shards/S{i:02d}.json").read_text(encoding="utf-8"))
narr_dir = BASE / "out/contracts/xhy-api/narratives"

no_cond = []
empty_edges = []
steps_counts = []
for r in rows:
    b = json.loads((BASE / r["bundlePath"]).read_text(encoding="utf-8"))
    sf = b["staticFacts"]
    n = json.loads((narr_dir / f"{r['routeId']}.json").read_text(encoding="utf-8"))
    branches = [x for x in (sf.get("dbOps") or []) + (sf.get("outboundFeign") or []) if x.get("branch")]
    has_cond = any("仅在" in (s.get("condition") or "") for s in n["steps"])
    if branches and not has_cond:
        no_cond.append((r["routeId"], r["path"], r["complexity"], len(branches)))
    throws = [t for t in (sf.get("businessThrows") or []) if t.get("businessCode") is not None or t.get("branch")]
    if throws and not n["edgeCasesAndErrors"]:
        empty_edges.append((r["routeId"], r["path"], r["complexity"], len(throws)))
    steps_counts.append(len(n["steps"]))

print("routes with branch facts but no 仅在 condition:", len(no_cond))
for x in no_cond[:10]:
    print("  ", x)
print("routes with coded/branched throws but empty edgeCases:", len(empty_edges))
for x in empty_edges[:10]:
    print("  ", x)
print("steps: avg=%.1f p50=%d p90=%d max=%d" % (
    statistics.mean(steps_counts), sorted(steps_counts)[len(steps_counts) // 2],
    sorted(steps_counts)[int(len(steps_counts) * 0.9)], max(steps_counts)))
print("routes with 0 step? ", sum(1 for s in steps_counts if s < 1))
