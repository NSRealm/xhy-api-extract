"""Phase 3 operational scripts unit tests: redaction, idempotent sharding, semantic audit, resumable merge, exit checks."""
import json
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import unittest

FRONTEND_ROOT = Path(__file__).resolve().parents[2]
OUT_DIR = FRONTEND_ROOT / "out"
SCRIPTS_DIR = FRONTEND_ROOT / "scripts"

sys.path.insert(0, str(SCRIPTS_DIR))
from audit_phase3_shard import audit_directory, audit_single_narrative  # noqa: E402
from merge_phase3_shard import merge_shard  # noqa: E402
from prepare_llm_bundles import redact_source_line  # noqa: E402
from prepare_phase3_shards import build_phase3_shards  # noqa: E402
from verify_phase3_exit import verify_readonly_sources, verify_rendered_completeness  # noqa: E402


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


class Phase3OpsTests(unittest.TestCase):
    def test_01_secret_redaction_preserves_line_numbers_and_zero_bundle_leaks(self):
        """P1 regression: column__pluginList client_secret MUST be redacted without shifting line numbers, and 0 leaks in all 425 bundles."""
        sample = '+ "?response_type=code&client_id=abc&scope=all&client_secret=FakeSecretValue123456"'
        redacted, count = redact_source_line(sample)
        self.assertEqual(count, 1)
        self.assertIn("client_secret=<REDACTED_SECRET>", redacted)
        self.assertNotIn("FakeSecretValue123456", redacted)

        b = read_json(OUT_DIR / "llm-bundles" / "pages" / "column__pluginList.json")
        sl = b["sourceSlices"][0]
        self.assertEqual(sl["totalLines"], 74)
        self.assertEqual(sl["redactedSecretsCount"], 1)
        self.assertIn("37:", sl["content"])
        self.assertIn("client_secret=<REDACTED_SECRET>", sl["content"])

        pats = [
            re.compile(r"(?:client_secret|app_?secret|secret_?key|access_?key_?secret|api_?secret)\s*=\s*(?!<REDACTED_SECRET>)[A-Za-z0-9_\-]{8,}", re.I),
            re.compile(r"(?:client_secret|app_?secret|secret_?key|secret_?id|private_?key|access_?key_?secret|api_?secret)\s*[:=]\s*['\"](?!<REDACTED_SECRET>)[^'\"\n]{8,}['\"]", re.I),
        ]
        for bp in sorted((OUT_DIR / "llm-bundles" / "pages").glob("*.json")):
            txt = bp.read_text(encoding="utf-8", errors="replace")
            for pat in pats:
                self.assertIsNone(pat.search(txt), f"Unredacted secret found in bundle {bp.name}")

    def test_02_prepare_phase3_shards_idempotent_cleans_stale_and_survives_partial_merge(self):
        """P1 regression: rerunning prepare_phase3_shards cleans stale F07 files, keeps 284 unique pages even after partial merge."""
        with tempfile.TemporaryDirectory(prefix="fe-p3-shards-") as tmp:
            tmp_root = Path(tmp)
            out_dir = tmp_root / "phase3"
            stale_sub = out_dir / "subshards"
            stale_sub.mkdir(parents=True, exist_ok=True)
            # Inject stale overlapping subshard files before running
            (stale_sub / "F07-01.json").write_text('{"shardId":"F07-01","pageIds":["project__declarationDetail"]}', encoding="utf-8")
            (stale_sub / "F99-stale.json").write_text('{"shardId":"F99-stale","pageIds":["new__NewsEvents"]}', encoding="utf-8")

            # Also simulate a narratives_dir where 10 Phase 3 LLM narratives were ALREADY merged!
            tmp_narr = tmp_root / "narratives"
            shutil.copytree(OUT_DIR / "pages" / "narratives", tmp_narr)
            for pid in ("new__NewsEvents", "pc__homeSet", "set__CocSet"):
                (tmp_narr / f"{pid}.json").write_text(json.dumps({"pageId": pid, "generationMode": "llm"}), encoding="utf-8")

            res = build_phase3_shards(out_dir=out_dir, narratives_dir=tmp_narr)
            self.assertEqual(res["totalPages"], 284)
            self.assertEqual(res["megaPages"], ["pc__homeSet", "project__declarationDetail", "project__expertReviewPage", "set__CocSet"])
            self.assertFalse((out_dir / "subshards" / "F07-01.json").exists(), "Stale F07-01.json was not cleaned!")
            self.assertFalse((out_dir / "subshards" / "F99-stale.json").exists(), "Stale F99-stale.json was not cleaned!")

            # Verify every parent shard F01..F10 == exact disjoint union of its subshards
            all_sub_ids = []
            for i in range(1, 11):
                sid = f"F{i:02d}"
                parent_ids = read_json(out_dir / f"{sid}.json")["pageIds"]
                sub_ids = []
                for sp in sorted((out_dir / "subshards").glob(f"{sid}-*.json")):
                    sub_ids.extend(read_json(sp)["pageIds"])
                self.assertEqual(len(sub_ids), len(parent_ids), f"Duplicate or missing subshard pages in {sid}")
                self.assertEqual(set(sub_ids), set(parent_ids))
                all_sub_ids.extend(sub_ids)
            self.assertEqual(len(all_sub_ids), 284)
            self.assertEqual(len(set(all_sub_ids)), 284)

    def test_03_audit_phase3_shard_dual_route_positive_negative_and_interactive_zero_api(self):
        """P1 regression: UTF-8 auditor allows valid /form/subFormList contrast, rejects real inversions & empty userFlows on interactive pages."""
        # 3a) Valid /form/subFormList contrasting /subFormList (both comma and "而" without comma) MUST PASS
        c_sf = read_json(OUT_DIR / "pages" / "contracts" / "form__subFormList.json")
        for valid_rule in (
            "本页 `/form/subFormList` 须登录，白名单 `/subFormList` 无需登录。",
            "`/form/subFormList` 必须登录而 `/subFormList` 无需登录。",
        ):
            valid_sf_narr = {
                "entryAndVisibility": {
                    "menuVisibilityRules": ["静态声明 meta.hidden = true，运行时由 permission.js 按后端 res.path 重算。"],
                    "routeAccessRules": [valid_rule],
                    "uiElementRules": [],
                    "backendAuthSummary": None,
                },
                "userFlows": [],
            }
            errs, _ = audit_single_narrative(c_sf, valid_sf_narr)
            self.assertEqual(errs, [], f"Valid dual-route contrast triggered false positive ({valid_rule}): {errs}")

        # 3b) Inverted /form/subFormList claiming itself login-free (including "可免登录") MUST FAIL
        for bad_rule in (
            "本页 `/form/subFormList` 无需登录。",
            "本页 `/form/subFormList` 可免登录。",
            "本页 /form/subFormList 与 /subFormList 均无需登录，免登录直接访问。",
        ):
            bad_sf_narr = {
                "entryAndVisibility": {
                    "menuVisibilityRules": ["静态声明 meta.hidden = true，运行时由 permission.js 按后端 res.path 重算。"],
                    "routeAccessRules": [bad_rule],
                    "uiElementRules": [],
                    "backendAuthSummary": None,
                },
                "userFlows": [],
            }
            errs_bad, _ = audit_single_narrative(c_sf, bad_sf_narr)
            self.assertTrue(any(e["code"] == "LOGIN_INVERTED" for e in errs_bad), f"Expected LOGIN_INVERTED for '{bad_rule}', got {errs_bad}")

        # 3c) column__pluginList and constant__memberDashboardNew with userFlows: [] MUST FAIL
        for pid in ("column__pluginList", "constant__memberDashboardNew"):
            c_p = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
            empty_flow_narr = {
                "entryAndVisibility": {
                    "menuVisibilityRules": ["由后端 res.path 控制菜单显隐。"],
                    "routeAccessRules": ["非白名单，需登录访问。"],
                    "uiElementRules": [],
                    "backendAuthSummary": None,
                },
                "userFlows": [],
            }
            errs_empty, _ = audit_single_narrative(c_p, empty_flow_narr)
            self.assertTrue(
                any(e["code"] == "MISSING_REQUIRED_USER_FLOW" for e in errs_empty),
                f"Expected MISSING_REQUIRED_USER_FLOW for {pid}, got {errs_empty}",
            )

        # 3d) CLI execution works cleanly in UTF-8 without PowerShell pipe encoding issues
        proc = subprocess.run(
            [
                sys.executable,
                str(SCRIPTS_DIR / "audit_phase3_shard.py"),
                "--staging", str(OUT_DIR / "pages" / "narratives"),
                "--shard", str(OUT_DIR / "llm-bundles" / "shards" / "P2-golden30.json"),
                "--strict",
            ],
            capture_output=True, text=True, check=False,
        )
        self.assertEqual(proc.returncode, 0, f"Phase 2 Golden-30 narratives failed semantic auditor: {proc.stdout}\n{proc.stderr}")

    def test_04_merge_phase3_shard_resumable_and_conflict_safe(self):
        """P2 regression: interrupted merge resumes cleanly (skips identical SHA-256), while conflicting live file aborts before copying."""
        shard_path = OUT_DIR / "llm-bundles" / "shards" / "P2-golden30.json"
        staging_src = OUT_DIR / "staging" / "golden30"
        pids = read_json(shard_path)["pageIds"]

        with tempfile.TemporaryDirectory(prefix="fe-merge-test-") as tmp:
            tmp_live = Path(tmp) / "live"
            tmp_live.mkdir()
            # Pre-populate first 5 identical files (simulating interrupted partial merge)
            for pid in pids[:5]:
                shutil.copy2(staging_src / f"{pid}.json", tmp_live / f"{pid}.json")

            res = merge_shard(
                shard_path=shard_path,
                staging_dir=staging_src,
                live_dir=tmp_live,
                skip_staging_verify=True,
                skip_post_verify=False,
            )
            self.assertEqual(res["skippedIdentical"], 5)
            self.assertEqual(res["copied"], len(pids) - 5)
            self.assertEqual(len(list(tmp_live.glob("*.json"))), len(pids))

            # Now test conflict abort: corrupt 1 file in a fresh live dir -> MUST abort BEFORE copying the remaining files
            tmp_conflict = Path(tmp) / "conflict_live"
            tmp_conflict.mkdir()
            (tmp_conflict / f"{pids[0]}.json").write_text('{"corrupted": true}', encoding="utf-8")
            with self.assertRaises(FileExistsError):
                merge_shard(
                    shard_path=shard_path,
                    staging_dir=staging_src,
                    live_dir=tmp_conflict,
                    skip_staging_verify=True,
                    skip_post_verify=True,
                )
            # Zero new files should have been copied on conflict!
            self.assertEqual(len(list(tmp_conflict.glob("*.json"))), 1)

    def test_05_verify_phase3_exit_readonly_hash_and_completeness_helper(self):
        """P2 regression: cryptographic console-main SHA-256 passes, and completeness helper passes on full 458 fixture & fails on missing 1 page."""
        ro = verify_readonly_sources()
        self.assertTrue(ro["passed"], f"Read-only source verification failed: {ro}")
        self.assertTrue(ro["frontendUnchanged"])
        self.assertTrue(ro["backendGitClean"])

        # Build an isolated 458-route / 22-domain fixture so test_05 stays green both BEFORE and AFTER Phase 3 completion!
        router_ir = read_json(OUT_DIR / "ir" / "router.json")
        routes = router_ir["routes"]
        with tempfile.TemporaryDirectory(prefix="fe-complete-458-") as tmp:
            tmp_root = Path(tmp)
            c_dir = tmp_root / "contracts"
            n_dir = tmp_root / "narratives"
            d_dir = tmp_root / "docs"
            c_dir.mkdir()
            n_dir.mkdir()
            d_dir.mkdir()
            domains = set()
            for r in routes:
                pid = r["pageId"]
                dom = r["menuDomain"]
                domains.add(dom)
                (c_dir / f"{pid}.json").write_text("{}", encoding="utf-8")
                (n_dir / f"{pid}.json").write_text("{}", encoding="utf-8")
                dom_dir = d_dir / dom
                dom_dir.mkdir(exist_ok=True)
                (dom_dir / f"{pid}.md").write_text("# ok\n", encoding="utf-8")
            for dom in domains:
                (d_dir / dom / "CATALOG.md").write_text("# cat\n", encoding="utf-8")
            (d_dir / "README.md").write_text("# readme\n", encoding="utf-8")

            # Complete 458-page + 22-domain fixture MUST pass
            comp_full = verify_rendered_completeness(
                contracts_dir=c_dir, narratives_dir=n_dir, docs_dir=d_dir,
            )
            self.assertTrue(comp_full["passed"], f"Full 458 fixture unexpectedly failed: {comp_full}")
            self.assertEqual(comp_full["expectedRoutes"], 458)
            self.assertEqual(comp_full["expectedDomains"], 22)

            # Removing 1 narrative, 1 doc, and 1 domain CATALOG MUST fail with exact missing items
            sample_r = routes[0]
            (n_dir / f"{sample_r['pageId']}.json").unlink()
            (d_dir / sample_r["menuDomain"] / f"{sample_r['pageId']}.md").unlink()
            (d_dir / sample_r["menuDomain"] / "CATALOG.md").unlink()
            comp_missing = verify_rendered_completeness(
                contracts_dir=c_dir, narratives_dir=n_dir, docs_dir=d_dir,
            )
            self.assertFalse(comp_missing["passed"])
            self.assertIn(sample_r["pageId"], comp_missing["missingNarratives"])
            self.assertIn(f"{sample_r['menuDomain']}/{sample_r['pageId']}.md", comp_missing["missingDocs"])
            self.assertIn(f"{sample_r['menuDomain']}/CATALOG.md", comp_missing["missingCatalogs"])


if __name__ == "__main__":
    unittest.main(verbosity=2)
