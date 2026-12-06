#!/usr/bin/env python
"""最终闭环门禁：10 分片严格核验 + 全库严格核验 + 渲染 + 全套回归。"""
import json
import subprocess
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]  # contract-analyzer
LOGS = BASE / "out" / "pipeline" / "final-logs"
LOGS.mkdir(parents=True, exist_ok=True)
SHARDS = [BASE / "out" / "llm-bundles" / "shards" / f"S{i:02d}.json" for i in range(1, 11)]


def run(name: str, cmd: list, ok_codes=(0,)) -> bool:
    log = LOGS / f"{name}.log"
    proc = subprocess.run(cmd, cwd=str(BASE), capture_output=True, text=True, encoding="utf-8", errors="replace")
    text = (proc.stdout or "") + (proc.stderr or "")
    log.write_text(text, encoding="utf-8")
    tail = "\n".join(text.strip().splitlines()[-3:])
    print(f"== {name}: exit={proc.returncode}")
    print(tail)
    return proc.returncode in ok_codes


def main():
    results = {}

    # 1) 10 个分片严格核验（确保 3,345 条无一缺失）
    cmd = [sys.executable, "scripts/verify_narratives.py"]
    for shard in SHARDS:
        cmd += ["--shard", str(shard)]
    cmd += ["--strict", "--quiet"]
    ok = run("final-10-shards", cmd)
    results["verify_10_shards"] = ok
    rep = BASE / "out" / "pipeline" / "reports" / "final-10-shards.verify.json"
    # verify_narratives 默认报告写到 out/contracts/narrative-verification.json；复制一份便于归档
    default_rep = BASE / "out" / "contracts" / "narrative-verification.json"
    if default_rep.is_file():
        rep.write_text(default_rep.read_text(encoding="utf-8"), encoding="utf-8")

    # 2) 全库（4,186 条）严格核验
    ok = run("final-all-narratives", [sys.executable, "scripts/verify_narratives.py", "--strict", "--quiet"])
    results["verify_all"] = ok

    # 3) 重新渲染 Markdown / CATALOG / README
    results["render_docs"] = run("render-docs", [sys.executable, "scripts/render_docs.py"])

    # 4) 全套自动化回归门禁
    results["verify_pilots"] = run("verify-pilots", [sys.executable, "benchmark/verify_pilots.py"])
    results["test_narrative_conditions"] = run("test-narrative-conditions", [sys.executable, "benchmark/test_narrative_conditions.py"])
    results["test_verify_narratives"] = run("test-verify-narratives", [sys.executable, "benchmark/test_verify_narratives.py"])
    results["test_golden_behavior"] = run("test-golden-behavior", [sys.executable, "benchmark/test_golden_behavior.py"])
    results["evaluate_golden_100"] = run("evaluate-golden-100", [sys.executable, "scripts/evaluate_golden_100.py"])
    results["http_contracts_check"] = run("export-http-contracts-check", [sys.executable, "scripts/export_http_contracts.py", "--check"])

    summary = {"allPassed": all(results.values()), "results": results}
    (BASE / "out" / "pipeline" / "final-gates.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0 if summary["allPassed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
