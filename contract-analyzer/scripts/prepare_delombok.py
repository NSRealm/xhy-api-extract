import os
import subprocess
import time
import zipfile
from pathlib import Path
from urllib.parse import quote

BASE = Path(__file__).resolve().parents[1]
SRC_ROOT = BASE.parent / "xhy-5.11" / "xhy"
OUT_ROOT = BASE / ".delombok-mirror"
M2_REPO = BASE / ".m2"
CP_FILE = BASE / "classpaths" / "all-thirdparty.classpath.txt"
PATHING_JAR = CP_FILE.with_name("pathing-cp.jar")

def build_pathing_jar(jars):
    # Create a manifest-only JAR listing all 460 external JARs via Class-Path (avoids Win32 32KB cmdline limit)
    uris = []
    for jar in jars:
        path = (CP_FILE.parent / jar).resolve()
        relative = Path(os.path.relpath(path, PATHING_JAR.parent)).as_posix()
        uris.append(quote(relative))
    cp_line = "Class-Path: " + " ".join(uris)
    # Wrap lines at 70 bytes per JAR manifest spec
    wrapped = []
    pos = 0
    while pos < len(cp_line):
        if pos == 0:
            wrapped.append(cp_line[:70])
            pos = 70
        else:
            wrapped.append(" " + cp_line[pos:pos+69])
            pos += 69
    manifest = "Manifest-Version: 1.0\r\n" + "\r\n".join(wrapped) + "\r\n\r\n"
    with zipfile.ZipFile(PATHING_JAR, "w") as zf:
        zf.writestr("META-INF/MANIFEST.MF", manifest.encode("utf-8"))
    return PATHING_JAR

def main():
    lombok_jars = sorted(M2_REPO.rglob("lombok-*.jar"))
    if not lombok_jars:
        raise RuntimeError(f"No lombok jar found under {M2_REPO}")
    lombok_jar = str(lombok_jars[-1])
    cp_jars = [l.strip() for l in CP_FILE.read_text(encoding="utf-8").splitlines() if l.strip()]
    pjar = build_pathing_jar(cp_jars)

    src_roots = sorted(
        p for p in SRC_ROOT.rglob("java")
        if p.is_dir() and p.parts[-3:] == ("src", "main", "java") and "xhy-gateway" not in str(p)
    )
    print(f"Using Lombok JAR: {lombok_jar} + pathing JAR ({len(cp_jars)} deps)")
    print(f"Delomboking {len(src_roots)} source roots into {OUT_ROOT} (read-only on xhy-5.11)...")

    t0 = time.time()
    ok = 0
    failed = []
    sourcepath = os.pathsep.join(str(r) for r in src_roots)
    for sr in src_roots:
        rel = sr.relative_to(SRC_ROOT)
        dst = OUT_ROOT / rel
        dst.mkdir(parents=True, exist_ok=True)
        cmd = [
            "java", "-Xmx2g", "-jar", lombok_jar, "delombok",
            "--encoding=UTF-8",
            "--classpath", str(pjar),
            "--sourcepath", sourcepath,
            "-f", "pretty",
            str(sr), "-d", str(dst)
        ]
        r = subprocess.run(cmd, capture_output=True, text=True)
        if r.returncode == 0:
            ok += 1
        else:
            failed.append((str(rel), r.stderr[-300:]))
            print(f"  WARN delombok failed on {rel}: {r.stderr[-200:]}")
    elapsed = time.time() - t0
    print(f"Delombok finished in {elapsed:.1f}s: {ok}/{len(src_roots)} modules succeeded, {len(failed)} failed.")

if __name__ == "__main__":
    main()
