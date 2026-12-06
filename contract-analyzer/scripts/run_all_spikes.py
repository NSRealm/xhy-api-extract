import subprocess
import sys
from pathlib import Path

BASE = Path(r"e:\CodeToSummary\contract-analyzer")
SRC_RAW = Path(r"e:\CodeToSummary\xhy-5.11\xhy")
SRC_DELOMBOK = BASE / ".delombok-mirror"
GT_FILE = BASE / "benchmark" / "ground-truth-15.json"
CP_FULL = BASE / "classpaths" / "all-thirdparty.classpath.txt"
OUT_DIR = BASE / "reports" / "spike-results"
OUT_DIR.mkdir(parents=True, exist_ok=True)

ENGINES = {
    "javaparser": BASE / "spike-engines" / "spike-javaparser" / "target" / "spike-javaparser-0.1.0.jar",
    "spoon": BASE / "spike-engines" / "spike-spoon" / "target" / "spike-spoon-0.1.0.jar",
    "jdt": BASE / "spike-engines" / "spike-jdt" / "target" / "spike-jdt-0.1.0.jar",
}

def run_one(engine_name, run_mode, cp_mode, lombok_mode, src_root, cp_file):
    jar = ENGINES[engine_name]
    out_file = OUT_DIR / f"{engine_name}-{cp_mode}-{lombok_mode}-{run_mode}.json"
    cmd = [
        "java", "-Xmx4g", "-Dfile.encoding=UTF-8",
        "-jar", str(jar),
        "--mode", run_mode,
        "--source-root", str(src_root),
        "--ground-truth", str(GT_FILE),
        "--classpath-mode", cp_mode,
        "--lombok-mode", lombok_mode,
        "--output", str(out_file),
    ]
    if cp_file is not None:
        cmd += ["--classpath-file", str(cp_file)]
    print(f"\n>>> Running {engine_name} | mode={run_mode} | cp={cp_mode} | lombok={lombok_mode}")
    r = subprocess.run(cmd, text=True)
    if r.returncode != 0:
        print(f"!!! FAILED: {engine_name} {run_mode} {cp_mode} {lombok_mode} (rc={r.returncode})")
    return r.returncode

def main():
    which = sys.argv[1] if len(sys.argv) > 1 else "degraded"
    engines = sys.argv[2].split(",") if len(sys.argv) > 2 else ["javaparser", "spoon", "jdt"]

    if which == "degraded":
        for e in engines:
            run_one(e, "benchmark", "degraded-no-deps", "raw", SRC_RAW, None)
    elif which == "full-raw":
        for e in engines:
            run_one(e, "benchmark", "full", "raw", SRC_RAW, CP_FULL)
    elif which == "full-delombok":
        for e in engines:
            run_one(e, "benchmark", "full", "delombok", SRC_DELOMBOK, CP_FULL)
    elif which == "stress":
        for e in engines:
            run_one(e, "stress", "full", "raw", SRC_RAW, CP_FULL)
    elif which == "stress-degraded":
        for e in engines:
            run_one(e, "stress", "degraded-no-deps", "raw", SRC_RAW, None)

if __name__ == "__main__":
    main()
