"""编译并按服务运行 RouteFactExtractor 与 CallGraphExtractor。

输出：
  out/facts/<service>.json        （route-facts/0.2：路由、入参/出参 DTO、二进制父类、返回与抛异常）
  out/callgraph/<service>.json    （call-graph/0.1：跨方法调用闭包、实体表映射、事务/事件/分支）
"""
import argparse
import json
import subprocess
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
REPO = BASE.parent / "xhy-5.11" / "xhy"
DELOMBOK = BASE / ".delombok-mirror"
AUDIT = BASE / "reports" / "xhy-5.11-env-audit.json"
CP_DIR = BASE / "classpaths"
OUT_FACTS = BASE / "out" / "facts"
OUT_CG = BASE / "out" / "callgraph"
JDT_JAR = BASE / "spike-engines" / "spike-jdt" / "target" / "spike-jdt-0.1.0.jar"
SRC_DIR = BASE / "extractor" / "src"
CLASSES = BASE / "extractor" / "classes"

SERVICES = [
    "xhy-api", "xhy-super-admin", "xhy-declare-service", "xhy-info-service",
    "xhy-open-api", "xhy-resource-service", "xhy-es",
]


def compile_extractors():
    CLASSES.mkdir(parents=True, exist_ok=True)
    java_files = [str(p) for p in sorted(SRC_DIR.rglob("*.java"))]
    cmd = ["javac", "-encoding", "UTF-8", "-cp", str(JDT_JAR), "-d", str(CLASSES)] + java_files
    r = subprocess.run(cmd)
    if r.returncode != 0:
        raise RuntimeError(f"javac failed with rc={r.returncode}")
    print(f"Compiled {len(java_files)} extractor Java files -> {CLASSES}")


def module_graph():
    mods = json.loads(AUDIT.read_text(encoding="utf-8"))["poms"]["modules"]
    graph, paths = {}, {}
    for name, m in mods.items():
        deps = [d.split(":")[1] for d in m["internal_deps"]]
        pom = m["pom"].replace("\\", "/")
        if pom.startswith("xhy-biz/") and pom != "xhy-biz/pom.xml":
            deps = deps + ["xhy-common"]
        graph[name] = deps
        paths[name] = pom[: -len("pom.xml")].rstrip("/")
    return graph, paths


def closure(svc, graph):
    seen, stack = [], [svc]
    while stack:
        n = stack.pop()
        if n in seen:
            continue
        seen.append(n)
        stack.extend(graph.get(n, []))
    return seen


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("services", nargs="*", help="指定服务列表，空则全部 7 个")
    ap.add_argument("--mode", choices=["all", "facts", "callgraph"], default="all")
    ap.add_argument("--no-compile", action="store_true")
    ap.add_argument("--max-depth", type=int, default=5)
    args = ap.parse_args()

    if not args.no_compile:
        compile_extractors()

    graph, paths = module_graph()
    OUT_FACTS.mkdir(parents=True, exist_ok=True)
    OUT_CG.mkdir(parents=True, exist_ok=True)
    only = set(args.services) if args.services else None

    visibility = {}
    for svc in SERVICES:
        mods = closure(svc, graph)
        visibility[svc] = mods
        if only and svc not in only:
            continue
        roots = [f"{paths[m]}/src/main/java" for m in mods if (REPO / paths[m] / "src/main/java").is_dir()]
        cp = CP_DIR / f"{svc}.classpath.txt"
        common_args = [
            "--service", svc,
            "--repo-root", str(REPO),
            "--delombok-root", str(DELOMBOK),
            "--own-root", f"{paths[svc]}/src/main/java",
            "--source-roots", ";".join(roots),
            "--classpath-file", str(cp),
        ]

        if args.mode in ("all", "facts"):
            cmd = [
                "java", "-Xmx6g", "-Dfile.encoding=UTF-8",
                "-cp", f"{CLASSES};{JDT_JAR}",
                "com.codetosummary.extractor.RouteFactExtractor",
                *common_args,
                "--output", str(OUT_FACTS / f"{svc}.json"),
            ]
            r = subprocess.run(cmd)
            if r.returncode != 0:
                raise RuntimeError(f"RouteFactExtractor failed for {svc} rc={r.returncode}")

        if args.mode in ("all", "callgraph"):
            cmd = [
                "java", "-Xmx6g", "-Dfile.encoding=UTF-8",
                "-cp", f"{CLASSES};{JDT_JAR}",
                "com.codetosummary.extractor.CallGraphExtractor",
                *common_args,
                "--max-depth", str(args.max_depth),
                "--output", str(OUT_CG / f"{svc}.json"),
            ]
            r = subprocess.run(cmd)
            if r.returncode != 0:
                raise RuntimeError(f"CallGraphExtractor failed for {svc} rc={r.returncode}")

    (OUT_FACTS / "_visibility.json").write_text(json.dumps(visibility, ensure_ascii=False, indent=2), encoding="utf-8")


if __name__ == "__main__":
    main()
