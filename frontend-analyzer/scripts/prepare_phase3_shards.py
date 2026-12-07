"""Phase 3: Deterministically generate mutually exclusive F01~F10 shards & subshards with atomic directory swap.

Key guarantees:
  1. Frozen 284-page Phase 3 universe derived from out/ir/router.json minus Phase 2 scope and deterministic_auto
     routes (immune to how many Phase 3 shards have already been merged into out/pages/narratives/).
  2. Automatically derives 1-page 'mega' subshards from each bundle's actual sliceTruncated flag.
  3. Writes into a fresh staging directory, verifies exact uniqueness (every page appears once in parent shards
     and once in subshards; each parent == disjoint union of its subshards), then atomically replaces target dir.
"""
import argparse
import json
import os
from pathlib import Path
import shutil
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = FRONTEND_ROOT / "out"
ROUTER_IR_PATH = OUT_DIR / "ir" / "router.json"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"
NARRATIVES_DIR = OUT_DIR / "pages" / "narratives"
BUNDLES_PAGES_DIR = OUT_DIR / "llm-bundles" / "pages"
DEFAULT_OUT_DIR = OUT_DIR / "llm-bundles" / "shards" / "phase3"
GT_PATH = FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json"


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


def compute_frozen_phase3_pages(
    router_ir_path: Path = ROUTER_IR_PATH,
    contracts_dir: Path = CONTRACTS_DIR,
    narratives_dir: Path = NARRATIVES_DIR,
    gt_path: Path = GT_PATH,
) -> list[dict]:
    """Return frozen Phase 3 route records (independent of already-merged Phase 3 LLM narratives)."""
    router_ir = read_json(router_ir_path)
    gt = read_json(gt_path)
    canary_ids = {p["pageId"] for p in gt["pages"] if p["group"] == "canary-10"}

    # Identify deterministic_auto routes stably (redirect or shared Home.vue layout shell)
    auto_ids: set[str] = set()
    for r in router_ir["routes"]:
        pid = r["pageId"]
        if r.get("routeKind") == "redirect":
            auto_ids.add(pid)
            continue
        np = narratives_dir / f"{pid}.json"
        if np.is_file():
            try:
                if read_json(np).get("generationMode") == "deterministic_auto":
                    auto_ids.add(pid)
                    continue
            except Exception:
                pass
        cp = contracts_dir / f"{pid}.json"
        if cp.is_file():
            c = read_json(cp)
            if r.get("routeKind") == "layout":
                refs = c.get("componentClosure", {}).get("sharedComponentsReferenced") or []
                if any(ref.get("componentId") == "comp__views__Home" for ref in refs):
                    auto_ids.add(pid)

    phase3_routes = []
    for r in sorted(router_ir["routes"], key=lambda x: x["pageId"]):
        pid = r["pageId"]
        if pid in auto_ids:
            continue
        if r["menuDomain"] in ("activitySet", "user") or pid in canary_ids:
            continue
        phase3_routes.append(r)
    return phase3_routes


def build_phase3_shards(
    out_dir: Path = DEFAULT_OUT_DIR,
    router_ir_path: Path = ROUTER_IR_PATH,
    contracts_dir: Path = CONTRACTS_DIR,
    narratives_dir: Path = NARRATIVES_DIR,
    bundles_dir: Path = BUNDLES_PAGES_DIR,
    gt_path: Path = GT_PATH,
) -> dict:
    routes = compute_frozen_phase3_pages(router_ir_path, contracts_dir, narratives_dir, gt_path)
    if len(routes) != 284:
        raise ValueError(f"Expected 284 frozen Phase 3 routes, got {len(routes)}")

    records = []
    for r in routes:
        pid = r["pageId"]
        bp = bundles_dir / f"{pid}.json"
        if not bp.is_file():
            raise FileNotFoundError(f"Missing LLM bundle for Phase 3 page {pid}: {bp} (run prepare_llm_bundles.py --scope all first)")
        bundle = read_json(bp)
        records.append({
            "pageId": pid,
            "menuDomain": r["menuDomain"],
            "sliceTruncated": bool(bundle.get("sliceTruncated")),
        })

    new_pids = sorted(x["pageId"] for x in records if x["menuDomain"] == "new")
    new_f01, new_f02 = set(new_pids[:25]), set(new_pids[25:])

    shard_rules = [
        ("F01", lambda x: x["pageId"] in new_f01),
        ("F02", lambda x: x["pageId"] in new_f02),
        ("F03", lambda x: x["menuDomain"] in ("column", "info")),
        ("F04", lambda x: x["menuDomain"] in ("guest", "notice")),
        ("F05", lambda x: x["menuDomain"] in ("training", "cert")),
        ("F06", lambda x: x["menuDomain"] in ("org", "settled", "database")),
        ("F07", lambda x: x["menuDomain"] in ("project", "exhibition", "stat")),
        ("F08", lambda x: x["menuDomain"] in ("set", "pc")),
        ("F09", lambda x: x["menuDomain"] in ("expert", "process")),
        ("F10", lambda x: x["menuDomain"] in ("constant", "finance", "form")),
    ]

    mega_pages = {x["pageId"] for x in records if x["sliceTruncated"]}

    # Build everything in a fresh sibling temp directory before atomic swap
    out_dir.parent.mkdir(parents=True, exist_ok=True)
    tmp_dir = out_dir.parent / f".{out_dir.name}.tmp-{os.getpid()}"
    if tmp_dir.exists():
        shutil.rmtree(tmp_dir)
    sub_dir = tmp_dir / "subshards"
    sub_dir.mkdir(parents=True, exist_ok=True)

    try:
        parent_seen: set[str] = set()
        sub_seen: set[str] = set()
        summary_shards = {}
        all_p3: list[str] = []

        for sid, pred in shard_rules:
            items = sorted(x["pageId"] for x in records if pred(x))
            for pid in items:
                if pid in parent_seen:
                    raise ValueError(f"Duplicate pageId in parent shards: {pid}")
                parent_seen.add(pid)
            all_p3.extend(items)
            write_json(tmp_dir / f"{sid}.json", {"shardId": sid, "pageIds": items})

            megas = [p for p in items if p in mega_pages]
            normal = [p for p in items if p not in mega_pages]
            sub_union: list[str] = []
            sub_meta = []
            idx = 1

            for m in megas:
                sub_id = f"{sid}-mega-{idx}"
                write_json(sub_dir / f"{sub_id}.json", {"shardId": sub_id, "parentShard": sid, "pageIds": [m]})
                sub_union.append(m)
                sub_meta.append({"shardId": sub_id, "count": 1, "mega": True})
                idx += 1

            batch = 8 if sid in ("F07", "F08") else 10
            for i in range(0, len(normal), batch):
                chunk = normal[i : i + batch]
                sub_id = f"{sid}-{idx:02d}"
                write_json(sub_dir / f"{sub_id}.json", {"shardId": sub_id, "parentShard": sid, "pageIds": chunk})
                sub_union.extend(chunk)
                sub_meta.append({"shardId": sub_id, "count": len(chunk), "mega": False})
                idx += 1

            # Verify parent == exact disjoint union of its subshards
            if len(sub_union) != len(items) or set(sub_union) != set(items):
                raise ValueError(f"Subshard union mismatch for {sid}: parent={len(items)}, sub={len(sub_union)}")
            for pid in sub_union:
                if pid in sub_seen:
                    raise ValueError(f"Duplicate pageId in subshards: {pid}")
                sub_seen.add(pid)

            summary_shards[sid] = {"pages": len(items), "subshards": sub_meta}

        expected_set = {x["pageId"] for x in records}
        if parent_seen != expected_set or sub_seen != expected_set:
            raise ValueError(f"Universe mismatch: expected={len(expected_set)}, parent={len(parent_seen)}, sub={len(sub_seen)}")

        write_json(tmp_dir / "F-all.json", {"shardId": "F-all", "pageIds": sorted(all_p3)})

        # Atomic directory swap with rollback protection
        backup_dir = out_dir.parent / f".{out_dir.name}.bak-{os.getpid()}"
        if backup_dir.exists():
            shutil.rmtree(backup_dir)
        had_existing = out_dir.exists()
        try:
            if had_existing:
                out_dir.rename(backup_dir)
            tmp_dir.rename(out_dir)
        except Exception:
            if not out_dir.exists() and had_existing and backup_dir.exists():
                backup_dir.rename(out_dir)
            raise
        finally:
            if backup_dir.exists():
                shutil.rmtree(backup_dir, ignore_errors=True)
    finally:
        if tmp_dir.exists():
            shutil.rmtree(tmp_dir, ignore_errors=True)

    return {
        "totalPages": len(all_p3),
        "megaPages": sorted(mega_pages),
        "shardCount": len(summary_shards),
        "subshardCount": sum(len(v["subshards"]) for v in summary_shards.values()),
        "shards": summary_shards,
    }


def main():
    ap = argparse.ArgumentParser(description="Deterministically generate Phase 3 mutex shards (F01~F10) and subshards")
    ap.add_argument("--out-dir", type=Path, default=DEFAULT_OUT_DIR)
    args = ap.parse_args()
    res = build_phase3_shards(out_dir=args.out_dir)
    print(json.dumps(res, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
