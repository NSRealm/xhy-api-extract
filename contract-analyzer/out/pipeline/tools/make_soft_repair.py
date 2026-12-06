#!/usr/bin/env python
"""根据 soft-defects.json 构建定向修复批次（按分片），供修复 workflow 使用。"""
import json
import subprocess
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]
REPORT = BASE / "out" / "pipeline" / "reports" / "soft-defects.json"
REPAIR_REPORT = BASE / "out" / "pipeline" / "reports" / "soft-repair-report.json"
PACKS_FILE = BASE / "out" / "pipeline" / "reports" / "soft-repair-packs.json"


def main():
    defects = json.loads(REPORT.read_text(encoding="utf-8"))
    # routeId -> shard
    route_shard = {}
    for i in range(1, 11):
        key = f"S{i:02d}"
        for r in json.loads((BASE / f"out/llm-bundles/shards/{key}.json").read_text(encoding="utf-8")):
            route_shard[r["routeId"]] = key
    items = []
    for d in defects:
        errors = []
        for x in d["defects"]:
            errors.append(
                f"steps[{x['order']}].condition 被写成「{x['condition']}」，但其 evidence 覆盖了受分支控制的"
                f"{'写库/读库' if x['kind']=='db' else 'Feign'} 调用 {x['label']}（branch={x['branch']}）。"
                f"必须把该条件操作拆成独立步骤并原样写「仅在 {x['branch']} 成立时触发」。"
            )
        items.append({"service": "xhy-api", "routeId": d["routeId"], "path": d["path"],
                      "passed": False, "errors": errors, "warnings": []})
    REPAIR_REPORT.write_text(json.dumps({"checked": len(items), "passed": 0, "failed": len(items),
                                         "missing": 0, "extra": 0, "conditionConflicts": 0,
                                         "routesWithConditionConflicts": 0, "items": items},
                                        ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"repair report: {len(items)} routes -> {REPAIR_REPORT}")

    packs = []
    for i in range(1, 11):
        key = f"S{i:02d}"
        has = any(route_shard.get(d["routeId"]) == key for d in defects)
        if not has:
            continue
        pack_key = f"{key}-q1"
        cmd = [sys.executable, str(BASE / "out/pipeline/tools/build_packs.py"),
               "--pack-key", pack_key,
               "--source", str(BASE / f"out/llm-bundles/shards/{key}.json"),
               "--staging-root", f"out/staging/{key}",
               "--repair-report", str(REPAIR_REPORT),
               "--max-items-per-batch", "4",
               "--max-pack-chars", "130000"]
        proc = subprocess.run(cmd, cwd=str(BASE), capture_output=True, text=True, encoding="utf-8", errors="replace")
        if proc.returncode != 0:
            print(f"{pack_key}: BUILD FAILED\n{proc.stdout[-1000:]}\n{proc.stderr[-1000:]}")
            return 1
        index = json.loads((BASE / "out/pipeline/batches" / pack_key / "index.json").read_text(encoding="utf-8"))
        for b in index["batches"]:
            packs.append(b["plan"])
        print(f"{pack_key}: {index['batchCount']} batches, {index['routeCount']} routes")
    PACKS_FILE.write_text(json.dumps({"packs": packs}, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"total repair batches: {len(packs)} -> {PACKS_FILE}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
