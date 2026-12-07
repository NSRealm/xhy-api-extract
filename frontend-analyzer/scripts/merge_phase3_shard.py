"""Phase 3: Resumable, conflict-safe shard merger from out/staging/<shard> into out/pages/narratives/.

Key guarantees:
  1. Verifies the staging shard strictly (--exact-shard --strict) before merging (unless --skip-staging-verify).
  2. Pre-flights ALL shard targets before writing a single file:
     - If live file already exists with identical SHA-256 -> skip (idempotent resume after partial interruption).
     - If live file exists with DIFFERENT SHA-256 -> abort BEFORE modifying any file.
  3. Writes each remaining file via atomic temp-then-replace.
  4. Runs post-merge verification of the shard directly against live_dir.
"""
import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = FRONTEND_ROOT / "out"
LIVE_NARRATIVES_DIR = OUT_DIR / "pages" / "narratives"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
VERIFIER_SCRIPT = FRONTEND_ROOT / "scripts" / "verify_frontend_narratives.py"


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def sha256_file(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def atomic_copy(src: Path, dst: Path) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    tmp = dst.parent / f".{dst.name}.tmp-{os.getpid()}"
    try:
        tmp.write_bytes(src.read_bytes())
        os.replace(tmp, dst)
    finally:
        if tmp.exists():
            tmp.unlink(missing_ok=True)


def run_verifier(shard_path: Path, target_dir: Path, contracts_dir: Path, exact: bool) -> subprocess.CompletedProcess:
    cmd = [
        sys.executable,
        str(VERIFIER_SCRIPT),
        "--shard", str(shard_path),
        "--staging", str(target_dir),
        "--contracts-dir", str(contracts_dir),
        "--strict",
        "--quiet",
    ]
    if exact:
        cmd.append("--exact-shard")
    return subprocess.run(cmd, capture_output=True, text=True, check=False)


def merge_shard(
    shard_path: Path,
    staging_dir: Path,
    live_dir: Path = LIVE_NARRATIVES_DIR,
    contracts_dir: Path = CONTRACTS_DIR,
    skip_staging_verify: bool = False,
    skip_post_verify: bool = False,
) -> dict:
    shard = read_json(shard_path)
    pids = list(shard["pageIds"])

    # Step 1: Verify staging shard strictly before touching live_dir
    if not skip_staging_verify:
        proc = run_verifier(shard_path, staging_dir, contracts_dir, exact=True)
        if proc.returncode != 0:
            raise RuntimeError(f"Staging shard failed --exact-shard --strict:\n{proc.stdout}\n{proc.stderr}")

    # Step 2: Full pre-flight check across all target pageIds before writing anything
    missing_in_staging: list[str] = []
    conflicts: list[str] = []
    to_skip: list[str] = []
    to_copy: list[tuple[str, Path, Path]] = []

    for pid in pids:
        src = staging_dir / f"{pid}.json"
        dst = live_dir / f"{pid}.json"
        if not src.is_file():
            missing_in_staging.append(pid)
            continue
        if dst.is_file():
            if sha256_file(src) == sha256_file(dst):
                to_skip.append(pid)
            else:
                conflicts.append(pid)
        else:
            to_copy.append((pid, src, dst))

    if missing_in_staging:
        raise FileNotFoundError(f"Missing {len(missing_in_staging)} staged files: {missing_in_staging[:10]}")
    if conflicts:
        raise FileExistsError(
            f"Refusing to overwrite {len(conflicts)} conflicting live narrative(s) with different SHA-256: {conflicts[:10]}"
        )

    # Step 3: Atomic copy for all remaining files
    copied: list[str] = []
    for pid, src, dst in to_copy:
        atomic_copy(src, dst)
        copied.append(pid)

    # Step 4: Post-merge strict verification directly in live_dir
    if not skip_post_verify:
        proc_post = run_verifier(shard_path, live_dir, contracts_dir, exact=False)
        if proc_post.returncode != 0:
            raise RuntimeError(f"Post-merge live verification failed:\n{proc_post.stdout}\n{proc_post.stderr}")

    return {
        "shardId": shard.get("shardId", shard_path.stem),
        "totalInShard": len(pids),
        "copied": len(copied),
        "skippedIdentical": len(to_skip),
        "copiedPageIds": copied[:30],
        "skippedPageIds": to_skip[:30],
    }


def main():
    ap = argparse.ArgumentParser(description="Resumable conflict-safe merger for verified Phase 3 shards")
    ap.add_argument("--shard", type=Path, required=True, help="Path to shard JSON (e.g. out/llm-bundles/shards/phase3/F01.json)")
    ap.add_argument("--staging", type=Path, required=True, help="Path to staging dir (e.g. out/staging/F01)")
    ap.add_argument("--live-dir", type=Path, default=LIVE_NARRATIVES_DIR)
    ap.add_argument("--contracts-dir", type=Path, default=CONTRACTS_DIR)
    ap.add_argument("--skip-staging-verify", action="store_true")
    ap.add_argument("--skip-post-verify", action="store_true")
    args = ap.parse_args()

    try:
        res = merge_shard(
            shard_path=args.shard,
            staging_dir=args.staging,
            live_dir=args.live_dir,
            contracts_dir=args.contracts_dir,
            skip_staging_verify=args.skip_staging_verify,
            skip_post_verify=args.skip_post_verify,
        )
    except Exception as exc:
        print(json.dumps({"merged": False, "error": str(exc)}, ensure_ascii=False, indent=2), file=sys.stderr)
        sys.exit(1)

    print(json.dumps({"merged": True, **res}, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
