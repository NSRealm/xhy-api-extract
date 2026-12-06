import os
import shutil
import subprocess
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
SRC_ROOT = BASE.parent / "xhy-5.11" / "xhy"
MIRROR = BASE / ".pom-mirror"
M2_REPO = BASE / ".m2"
MVN = BASE / ".tools/apache-maven-3.9.9/bin/mvn.cmd"
OUT_DIR = BASE / "classpaths"


def relative_paths(jars, directory):
    return [Path(os.path.relpath(jar, directory)).as_posix() for jar in jars]

MIRROR.mkdir(parents=True, exist_ok=True)
M2_REPO.mkdir(parents=True, exist_ok=True)
OUT_DIR.mkdir(parents=True, exist_ok=True)

# 1. Copy ONLY pom.xml files (strictly read-only on SRC_ROOT)
for pom in SRC_ROOT.rglob("pom.xml"):
    rel = pom.relative_to(SRC_ROOT)
    dst = MIRROR / rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(pom, dst)

# 2. Copy the 3 vendored HuaXiaBank jars to mirror so root pom initialize phase works without touching SRC_ROOT
vendor_path = "xhy-biz/xhy-biz-order/src/main/resources/huaXiaBank/lib"
hx_src = SRC_ROOT / vendor_path
hx_dst = MIRROR / vendor_path
hx_dst.mkdir(parents=True, exist_ok=True)
for j in hx_src.glob("*.jar"):
    shutil.copy2(j, hx_dst / j.name)

# 3. Install parent/aggregator POMs + 3 vendor jars into isolated .m2, and resolve third-party classpaths
# Using `mvn install -DskipTests -Dmaven.compiler.skip=true` on POM-only mirror installs empty jars for internal modules
# so `dependency:build-classpath` resolves every single third-party jar cleanly for all 7 microservices!
print("Step 1: Installing POM mirror + vendor jars into isolated .m2...")
cmd_install = [
    MVN, "-B", f"-Dmaven.repo.local={M2_REPO}",
    "-f", str(MIRROR / "pom.xml"),
    "install", "-DskipTests", "-Dmaven.compiler.skip=true", "-Dmaven.resources.skip=true",
    "-Dmaven.jar.skipIfEmpty=false", "-Dspring-boot.repackage.skip=true"
]
r = subprocess.run(cmd_install, capture_output=True, text=True)
if r.returncode != 0:
    print("Install output tail:\n", r.stdout[-2000:], "\nSTDERR:\n", r.stderr[-1000:])
    raise SystemExit(r.returncode)
print("Install succeeded!")

print("Step 2: Building per-service classpaths...")
cmd_cp = [
    MVN, "-B", f"-Dmaven.repo.local={M2_REPO}",
    "-f", str(MIRROR / "pom.xml"),
    "dependency:build-classpath",
    "-DincludeScope=compile",
    f"-Dmdep.outputFile=cp.txt"
]
r2 = subprocess.run(cmd_cp, capture_output=True, text=True)
if r2.returncode != 0:
    print("CP output tail:\n", r2.stdout[-2000:], "\nSTDERR:\n", r2.stderr[-1000:])
    raise SystemExit(r2.returncode)

# Collect all third-party jars (excluding internal com.zp:xhy-* empty jars, keeping com.zp.vendor)
all_jars = set()
services = ["xhy-api", "xhy-open-api", "xhy-super-admin", "xhy-declare-service", "xhy-info-service", "xhy-resource-service", "xhy-es", "xhy-common"]
for svc in services:
    cp_file = MIRROR / svc / "cp.txt"
    if cp_file.exists():
        raw = cp_file.read_text(encoding="utf-8", errors="ignore").strip()
        jars = [(cp_file.parent / p).resolve() for p in raw.split(os.pathsep) if p.endswith(".jar")]
        jars = [jar for jar in jars if "/com/zp/xhy" not in jar.as_posix()]
        classpath = relative_paths(sorted(set(jars)), OUT_DIR)
        (OUT_DIR / f"{svc}.classpath.txt").write_text("\n".join(classpath), encoding="utf-8")
        all_jars.update(jars)
        print(f"  {svc:<22}: {len(set(jars))} external JARs")

# Also add lombok jar explicitly if provided scope excluded it from compile
lombok_jars = list(M2_REPO.rglob("lombok-*.jar"))
if lombok_jars:
    all_jars.add(lombok_jars[0])
    print(f"  Found Lombok jar: {lombok_jars[0]}")

classpath = relative_paths(sorted(all_jars), OUT_DIR)
(OUT_DIR / "all-thirdparty.classpath.txt").write_text("\n".join(classpath), encoding="utf-8")
for cp_file in MIRROR.rglob("cp.txt"):
    jars = cp_file.read_text(encoding="utf-8").strip().split(os.pathsep)
    if jars != [""]:
        jars = [(cp_file.parent / jar).resolve() for jar in jars]
        cp_file.write_text(os.pathsep.join(relative_paths(jars, cp_file.parent)), encoding="utf-8")
print(f"Total unique external JARs across all services: {len(all_jars)}")
