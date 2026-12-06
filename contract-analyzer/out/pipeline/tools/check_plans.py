#!/usr/bin/env python
"""校验 10 个分片的 batch plan 并集与分片清单完全一致。"""
import json
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]
total = 0
all_ok = True
for i in range(1, 11):
    key = f"S{i:02d}"
    idx = json.loads((BASE / "out/pipeline/batches" / key / "index.json").read_text(encoding="utf-8"))
    shard = json.loads((BASE / f"out/llm-bundles/shards/{key}.json").read_text(encoding="utf-8"))
    expected = {r["routeId"] for r in shard}
    got = set()
    for bp in sorted((BASE / "out/pipeline/batches" / key).glob("*.json")):
        if bp.name == "index.json" or bp.name.endswith(".manifest.json"):
            continue
        plan = json.loads(bp.read_text(encoding="utf-8"))
        for item in plan["items"]:
            got.add(item["routeId"])
            got.update(item.get("aliases") or [])
    ok = expected == got
    all_ok = all_ok and ok
    total += len(got)
    print(f"{key}: expected={len(expected)} planned={len(got)} match={ok} batches={idx['batchCount']}")
print("total planned routes:", total, "all_ok:", all_ok)
