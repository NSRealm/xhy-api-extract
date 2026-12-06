#!/usr/bin/env python
"""统计各工作包（分片）的落盘进度与最近一次核验结果，供编排 Agent 快速决策。"""
import argparse
import json
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]  # contract-analyzer


def load(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--pack-key", nargs="*", default=None)
    args = ap.parse_args()
    batch_root = BASE / "out" / "pipeline" / "batches"
    keys = args.pack_key or sorted(p.name for p in batch_root.iterdir() if p.is_dir())
    for key in keys:
        idx_path = batch_root / key / "index.json"
        if not idx_path.is_file():
            print(f"{key}: no index")
            continue
        idx = load(idx_path)
        staging = (BASE.parent / idx["stagingRoot"]).resolve()
        svc = idx["service"]
        expected = 0
        present = 0
        plan_dir = batch_root / key
        expected_ids = set()
        for bp in sorted(plan_dir.glob("*.json")):
            if bp.name in ("index.json",) or bp.name.endswith(".manifest.json"):
                continue
            try:
                plan = load(bp)
            except Exception:
                continue
            for item in plan.get("items") or []:
                for rid in [item["routeId"], *item.get("aliases", [])]:
                    expected_ids.add(rid)
        expected = len(expected_ids)
        for rid in expected_ids:
            if (staging / svc / "narratives" / f"{rid}.json").is_file():
                present += 1
        report_dir = BASE / "out" / "pipeline" / "reports" / key
        last = "n/a"
        if report_dir.is_dir():
            reps = sorted(report_dir.glob("*.verify.json"), key=lambda p: p.stat().st_mtime)
            if reps:
                try:
                    rep = load(reps[-1])
                    last = f"{reps[-1].name}: passed={rep.get('passed')}/{rep.get('checked')} failed={rep.get('failed')} missing={rep.get('missing')}"
                except Exception as exc:
                    last = f"report unreadable: {exc}"
        print(f"{key}: expected={expected} present={present} missing={expected - present} | last {last}")
        print(f"    staging={idx['stagingRoot']}  batches={idx['batchCount']}")


if __name__ == "__main__":
    main()
