#!/usr/bin/env python
"""分片验收/合并/汇总辅助：调用 verify_narratives.py，输出简短摘要。"""
import argparse
import json
import shutil
import subprocess
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]  # contract-analyzer
CONTRACTS = BASE / "out" / "contracts"
STAGING = BASE / "out" / "staging"
REPORTS = BASE / "out" / "pipeline" / "reports"
SHARDS = BASE / "out" / "llm-bundles" / "shards"
VERIFY = BASE / "scripts" / "verify_narratives.py"


def run_verify(shard: str, narratives_root: Path, exact: bool, report: Path, quiet=True) -> dict:
    cmd = [sys.executable, str(VERIFY), "--shard", str(SHARDS / f"{shard}.json"),
           "--strict", "--report-out", str(report)]
    if quiet:
        cmd.append("--quiet")
    if exact:
        cmd += ["--exact-shard", "--narratives-root", str(narratives_root)]
    proc = subprocess.run(cmd, cwd=str(BASE), capture_output=True, text=True, encoding="utf-8", errors="replace")
    out = (proc.stdout or "") + (proc.stderr or "")
    rep = json.loads(report.read_text(encoding="utf-8")) if report.is_file() else {}
    return {"exit": proc.returncode, "summary": out.strip().splitlines()[-1] if out.strip() else "",
            "report": rep, "tail": out.strip()[-2000:]}


def cmd_verify_staging(args):
    key = args.shard
    root = STAGING / key
    report = REPORTS / key / "shard.verify.json"
    report.parent.mkdir(parents=True, exist_ok=True)
    res = run_verify(key, root, exact=True, report=report)
    rep = res["report"]
    print(f"{key} staging verify: exit={res['exit']} {res['summary']}")
    return 0 if res["exit"] == 0 else 1


def cmd_merge(args):
    key = args.shard
    src = STAGING / key / "xhy-api" / "narratives"
    dst = CONTRACTS / "xhy-api" / "narratives"
    dst.mkdir(parents=True, exist_ok=True)
    files = sorted(src.glob("*.json"))
    for f in files:
        shutil.copy2(f, dst / f.name)
    print(f"{key} merged {len(files)} narratives -> {dst}")
    return 0


def cmd_verify_merged(args):
    key = args.shard
    report = REPORTS / key / "merged.verify.json"
    report.parent.mkdir(parents=True, exist_ok=True)
    res = run_verify(key, CONTRACTS, exact=False, report=report)
    print(f"{key} merged verify: exit={res['exit']} {res['summary']}")
    return 0 if res["exit"] == 0 else 1


def cmd_fails(args):
    report = Path(args.report).resolve()
    rep = json.loads(report.read_text(encoding="utf-8"))
    fails = [x for x in rep.get("items") or [] if not x.get("passed")]
    queue = {x["routeId"]: x.get("errors") or [] for x in fails}
    out = REPORTS / (report.stem + ".fails.json")
    out.write_text(json.dumps(queue, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"fails={len(queue)} wrote={out}")
    for rid, errs in list(queue.items())[:5]:
        print(f"  {rid}: {' || '.join(errs)[:300]}")
    return 0 if not queue else 1


def cmd_summary(args):
    index = json.loads((BASE / "out" / "pipeline" / "batches" / args.shard / "index.json").read_text(encoding="utf-8"))
    root = BASE.parent / index["stagingRoot"]
    svc = index["service"]
    expected = set()
    for bp in sorted((BASE / "out" / "pipeline" / "batches" / args.shard).glob("*.json")):
        if bp.name == "index.json" or bp.name.endswith(".manifest.json"):
            continue
        plan = json.loads(bp.read_text(encoding="utf-8"))
        for item in plan["items"]:
            expected.add(item["routeId"])
            expected.update(item.get("aliases") or [])
    present = sum(1 for rid in expected if (root / svc / "narratives" / f"{rid}.json").is_file())
    print(f"{args.shard}: expected={len(expected)} present={present} missing={len(expected) - present}")
    return 0


def main():
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest="cmd", required=True)
    p = sub.add_parser("verify-staging")
    p.add_argument("--shard", required=True)
    p.set_defaults(func=cmd_verify_staging)
    p = sub.add_parser("merge")
    p.add_argument("--shard", required=True)
    p.set_defaults(func=cmd_merge)
    p = sub.add_parser("verify-merged")
    p.add_argument("--shard", required=True)
    p.set_defaults(func=cmd_verify_merged)
    p = sub.add_parser("fails")
    p.add_argument("--report", required=True)
    p.set_defaults(func=cmd_fails)
    p = sub.add_parser("summary")
    p.add_argument("--shard", required=True)
    p.set_defaults(func=cmd_summary)
    args = ap.parse_args()
    raise SystemExit(args.func(args))


if __name__ == "__main__":
    main()
