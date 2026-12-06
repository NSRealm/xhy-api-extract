#!/usr/bin/env python
"""把定向修复后的行为说明从 staging 合入 out/contracts，并输出受影响分片。"""
import json
import shutil
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]
DEFECTS = BASE / "out" / "pipeline" / "reports" / "soft-defects.json"
CONTRACTS = BASE / "out" / "contracts" / "xhy-api" / "narratives"


def main():
    defects = json.loads(DEFECTS.read_text(encoding="utf-8"))
    route_shard = {}
    for i in range(1, 11):
        key = f"S{i:02d}"
        for r in json.loads((BASE / f"out/llm-bundles/shards/{key}.json").read_text(encoding="utf-8")):
            route_shard[r["routeId"]] = key
    copied = 0
    shards = set()
    for d in defects:
        rid = d["routeId"]
        key = route_shard[rid]
        src = BASE / "out" / "staging" / key / "xhy-api" / "narratives" / f"{rid}.json"
        if not src.is_file():
            print(f"MISSING staging file: {rid}")
            continue
        shutil.copy2(src, CONTRACTS / f"{rid}.json")
        copied += 1
        shards.add(key)
    print(f"copied {copied} repaired narratives; affected shards: {sorted(shards)}")
    (BASE / "out" / "pipeline" / "reports" / "soft-repair-shards.json").write_text(
        json.dumps(sorted(shards)), encoding="utf-8")


if __name__ == "__main__":
    main()
