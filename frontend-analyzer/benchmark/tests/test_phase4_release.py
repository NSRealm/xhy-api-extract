"""Phase 4 regression tests covering core shared components, Top-6 domain journeys,
joint Frontend+Backend RAG & strict impact evaluation, and fe-v1.0.0 freeze integrity
(including negative tamper/omission/snapshot/guard-inversion tests).
"""
import copy
import json
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import unittest

FRONTEND_ROOT = Path(__file__).resolve().parents[2]
OUT_DIR = FRONTEND_ROOT / "out"
SCRIPTS_DIR = FRONTEND_ROOT / "scripts"
BENCHMARK_DIR = FRONTEND_ROOT / "benchmark"
DOCS_DIR = FRONTEND_ROOT / "docs"

sys.path.insert(0, str(SCRIPTS_DIR))
sys.path.insert(0, str(BENCHMARK_DIR))
import evaluate_phase4_rag as rag_mod  # noqa: E402
import freeze_fe_v1 as freeze_mod  # noqa: E402
from verify_domain_journeys import CORE_JOURNEY_DOMAINS, verify_domain_journeys  # noqa: E402
from verify_shared_components import verify_all_shared_components  # noqa: E402


def read_json(p: Path):
    return json.loads(p.read_text(encoding="utf-8"))


class Phase4ReleaseTests(unittest.TestCase):
    def test_01_shared_components_complete_and_empty_dir_fails(self):
        reconciled = read_json(OUT_DIR / "ir" / "reconciled.json")
        expected_count = len(reconciled.get("sharedComponents") or [])
        self.assertEqual(expected_count, 272)

        res = verify_all_shared_components(min_apis_for_summary=5, strict=True)
        self.assertTrue(res["passed"], f"Shared component verification failed: {res}")
        self.assertEqual(res["expectedComponents"], expected_count)
        self.assertEqual(res["totalComponents"], expected_count)
        self.assertEqual(res["missingComponentsCount"], 0)
        self.assertEqual(res["extraComponentsCount"], 0)
        self.assertEqual(res["coreComponentsTotal"], 59)
        self.assertEqual(res["coreComponentsSummarized"], 59)
        self.assertEqual(res["schemaErrorCount"], 0)
        self.assertEqual(res["summaryErrorCount"], 0)

        # Verify xhy-address and xhy-region accurately record getParams() & regionList Vuex write
        for cid in (
            "comp__components__xhyForm__editFormAnswer__fields__xhy__address",
            "comp__components__xhyForm__editFormAnswer__fields__xhy__region",
        ):
            comp = read_json(OUT_DIR / "components" / f"{cid}.json")
            bs = comp.get("behaviorSummary") or ""
            self.assertIn("getParams", bs, f"{cid} missing getParams() in behaviorSummary")
            self.assertIn("regionList", bs, f"{cid} missing regionList Vuex commit in behaviorSummary")

        # Negative test: empty directory must FAIL (never pass with 0/0)
        with tempfile.TemporaryDirectory() as tmp:
            empty_res = verify_all_shared_components(min_apis_for_summary=5, strict=True, comps_dir=Path(tmp))
            self.assertFalse(empty_res["passed"])
            self.assertEqual(empty_res["totalComponents"], 0)
            self.assertEqual(empty_res["missingComponentsCount"], expected_count)

        # CATALOG.md must reflect summarized count & column
        cat_md = (OUT_DIR / "components" / "CATALOG.md").read_text(encoding="utf-8")
        self.assertIn("行为摘要", cat_md)
        self.assertIn(f"**{res['coreComponentsSummarized']}**", cat_md)

    def test_02_top6_domain_journeys_strict_verified_and_training_save_branch(self):
        res = verify_domain_journeys()
        self.assertTrue(res["passed"], f"Domain journeys verification failed: {res}")
        self.assertEqual(res["domainsChecked"], len(CORE_JOURNEY_DOMAINS))
        self.assertEqual(res["domainsPassed"], len(CORE_JOURNEY_DOMAINS))
        self.assertEqual(res["totalErrors"], 0)

        readme = (OUT_DIR / "domains" / "README.md").read_text(encoding="utf-8")
        for dom in CORE_JOURNEY_DOMAINS:
            self.assertIn(f"{dom}/JOURNEYS.md", readme)

        # Training journey must distinguish normal returnBack() from isPackage -> training__classes
        t_md = (OUT_DIR / "domains" / "training" / "JOURNEYS.md").read_text(encoding="utf-8")
        self.assertIn("returnBack", t_md)
        self.assertIn("isPackage", t_md)
        self.assertIn("column__continueEducationTrainingEdit", t_md)

    def test_03_rag_joint_eval_natural_vs_id_chunking_and_strict_impact(self):
        rep = read_json(OUT_DIR / "reports" / "phase4-rag-joint-eval.json")
        self.assertTrue(rep["passed"], f"RAG joint eval did not pass: {rep['metrics']}")
        self.assertEqual(rep["corpus"]["fePages"], 458)
        self.assertEqual(rep["corpus"]["beRoutes"], 4186)
        self.assertEqual(rep["corpus"]["staticMatchedBackendRoutes"], 1735)
        self.assertEqual(rep["corpus"]["reverseIndexedBackendRoutes"], 1734)
        self.assertGreater(rep["corpus"]["totalIndexedChunks"], rep["corpus"]["totalIndexedDocs"])

        # Separated natural-language vs exact-identifier metrics
        m = rep["metrics"]
        self.assertGreaterEqual(m["top5Recall"], 0.90)
        self.assertGreaterEqual(m["fullstackNaturalFeRecallAt5"], 0.875)
        self.assertGreaterEqual(m["fullstackNaturalGraphBridgedDualSideRecallAt5"], 0.875)
        self.assertGreaterEqual(m["fullstackIdentifierDualSideRecallAt5"], 0.875)
        self.assertEqual(m["impactGraphExactPassRate"], 1.0)

        # Verify late-document chunk regressions (RAG-WF-09 & RAG-WF-10) passed
        ret_by_id = {r["id"]: r for r in rep["retrievalResults"]}
        for qid in ("RAG-WF-09", "RAG-WF-10"):
            self.assertTrue(ret_by_id[qid]["top5"], f"{qid} late-doc chunk retrieval failed")
            self.assertTrue(ret_by_id[qid]["factsOk"], f"{qid} late-doc fact check failed")

        # Verify fullstack_natural queries contain ZERO pageId, routeId, or literal API paths
        qdata = read_json(BENCHMARK_DIR / "rag-joint-eval" / "queries.json")
        nat_qs = [q for q in qdata["queries"] if q["category"] == "fullstack_natural"]
        self.assertEqual(len(nat_qs), 8)
        for q in nat_qs:
            text = q["query"]
            self.assertNotIn("__", text, f"{q['id']} leaked pageId identifier")
            self.assertIsNone(re.search(r"[0-9a-f]{16}", text.lower()), f"{q['id']} leaked routeId prefix")
            self.assertIsNone(re.search(r"/[a-zA-Z]+/", text), f"{q['id']} leaked literal API path")

        # Negative impact tests: over-reported page & inverted branch guard MUST FAIL
        bfl = read_json(OUT_DIR / "api-index" / "frontend-backend-links.json")
        b2f = bfl["backendToFrontend"]
        cf_by_rid = read_json(OUT_DIR / "consumer-fields" / "consumer-response-fields.json")["byBackendRouteId"]
        call_guard = {}
        for cp in (OUT_DIR / "pages" / "contracts").glob("*.json"):
            c = read_json(cp)
            for a in c.get("apiCalls") or []:
                call_guard[a["callId"]] = a.get("invocationGuard") or ""

        q_imp02 = next(q for q in qdata["queries"] if q["id"] == "RAG-IMP-02")
        rid_imp02 = next(rid for rid in b2f if rid.startswith(q_imp02["routeIdPrefix"]))

        # (a) Adding spurious constant__login must FAIL
        b2f_extra = copy.deepcopy(b2f)
        b2f_extra[rid_imp02].append({
            "pageId": "constant__login",
            "callId": "spurious__login__call",
            "viaComponent": None,
            "invocationGuard": "if (id)",
        })
        res_extra = rag_mod.evaluate_impact_case(q_imp02, b2f_extra, cf_by_rid, call_guard)
        self.assertFalse(res_extra["passed"])
        self.assertIn("constant__login", res_extra["unexpectedPages"])

        # (b) Inverting all guards to 'else of if (id)' must FAIL (never substring-match 'if (id)')
        b2f_inv = copy.deepcopy(b2f)
        for edge in b2f_inv[rid_imp02]:
            edge["invocationGuard"] = "else of if (id) ; if (flag)"
        call_guard_inv = {k: "else of if (id)" for k in call_guard}
        res_inv = rag_mod.evaluate_impact_case(q_imp02, b2f_inv, cf_by_rid, call_guard_inv)
        self.assertFalse(res_inv["passed"])
        self.assertTrue(len(res_inv["missingEdges"]) > 0)

        # Verify SearchPopup & messageCenter reverse-index to all 23 layout routes
        for p16 in ("2978d1a6e957f120", "37b2cdc7406d8ac5"):
            rid = next(k for k in b2f if k.startswith(p16))
            pages = {e["pageId"] for e in b2f[rid]}
            self.assertEqual(len(pages), 23, f"Layout shell route {p16} expected 23 pages, got {len(pages)}")

        # Confirm branchGuard-first fix on expert__expertNoRule
        ex = read_json(OUT_DIR / "pages" / "contracts" / "expert__expertNoRule.json")
        guards = {a["callId"]: a.get("invocationGuard", "") for a in ex["apiCalls"]}
        self.assertTrue(guards["expert__expertNoRule__c008__addMemberNoRule"].startswith("else of if (id)"))
        self.assertTrue(guards["expert__expertNoRule__c009__updateMemberNoRule"].startswith("if (id)"))

    def test_04_release_fe_v1_frozen_checksums_lf_normalization_and_doc(self):
        res = freeze_mod.check_frozen_release()
        self.assertTrue(res["passed"], f"freeze_fe_v1 --check failed: {res}")
        self.assertEqual(res["release"], "fe-v1.0.0")
        self.assertEqual(res["status"], "FROZEN")
        self.assertEqual(res["hashNormalization"], "utf8-lf-posix-sort")
        self.assertEqual(res["checkedFiles"], len(freeze_mod.KEY_CHECKSUM_FILES))
        self.assertEqual(res["checkedDirectories"], len(freeze_mod.DIR_DIGEST_SPECS))

        # Verify CLI --check exits 0
        proc = subprocess.run(
            [sys.executable, str(SCRIPTS_DIR / "freeze_fe_v1.py"), "--check"],
            capture_output=True,
            text=True,
            check=False,
        )
        self.assertEqual(proc.returncode, 0, f"CLI freeze --check failed: {proc.stdout}\n{proc.stderr}")

        # Verify LF vs CRLF produces identical sha256_file digest
        with tempfile.TemporaryDirectory() as tmp:
            p_lf = Path(tmp) / "a.json"
            p_crlf = Path(tmp) / "b.json"
            p_lf.write_bytes(b'{"a": 1}\n{"b": 2}\n')
            p_crlf.write_bytes(b'{"a": 1}\r\n{"b": 2}\r\n')
            self.assertEqual(freeze_mod.sha256_file(p_lf), freeze_mod.sha256_file(p_crlf))

        rel = read_json(OUT_DIR / "RELEASE-fe-v1.json")
        self.assertEqual(rel["totals"]["staticMatchedBackendRoutes"], 1735)
        self.assertEqual(rel["totals"]["reverseIndexedBackendRoutes"], 1734)
        self.assertIn("out/domains", rel["directoryDigestsSha256"])
        self.assertIn("out/reports/phase4-rag-joint-eval.md", rel["checksumsSha256"])

        freeze_md = (DOCS_DIR / "07-release-fe-v1-freeze.md").read_text(encoding="utf-8")
        self.assertIn("1,735", freeze_md)
        self.assertIn("1,734", freeze_md)

    def test_05_freeze_check_negative_missing_keys_tamper_empty_doc_and_snapshot(self):
        rel_orig = read_json(OUT_DIR / "RELEASE-fe-v1.json")
        with tempfile.TemporaryDirectory() as tmp:
            tmp_dir = Path(tmp)

            # (a) Removing checksumsSha256 and directoryDigestsSha256 MUST FAIL
            rel_no_sums = copy.deepcopy(rel_orig)
            rel_no_sums.pop("checksumsSha256", None)
            rel_no_sums.pop("directoryDigestsSha256", None)
            p_no_sums = tmp_dir / "rel-no-sums.json"
            p_no_sums.write_text(json.dumps(rel_no_sums, ensure_ascii=False), encoding="utf-8")
            res_no_sums = freeze_mod.check_frozen_release(release_path=p_no_sums)
            self.assertFalse(res_no_sums["passed"])
            self.assertIn("MISSING_CHECKSUMS_SHA256", res_no_sums["errors"])
            self.assertIn("MISSING_DIRECTORY_DIGESTS_SHA256", res_no_sums["errors"])

            # (b) Removing a single required checksum key MUST FAIL
            rel_missing_one = copy.deepcopy(rel_orig)
            rel_missing_one["checksumsSha256"].pop("out/reports/phase4-rag-joint-eval.md", None)
            p_m1 = tmp_dir / "rel-missing-one.json"
            p_m1.write_text(json.dumps(rel_missing_one, ensure_ascii=False), encoding="utf-8")
            res_m1 = freeze_mod.check_frozen_release(release_path=p_m1)
            self.assertFalse(res_m1["passed"])
            self.assertTrue(any("MISSING_REQUIRED_FILE_CHECKSUMS" in e for e in res_m1["errors"]))

            # (c) Tampering a checksum MUST FAIL
            rel_bad_sha = copy.deepcopy(rel_orig)
            first_key = next(iter(rel_bad_sha["checksumsSha256"]))
            rel_bad_sha["checksumsSha256"][first_key] = "0" * 64
            p_bad = tmp_dir / "rel-bad-sha.json"
            p_bad.write_text(json.dumps(rel_bad_sha, ensure_ascii=False), encoding="utf-8")
            res_bad = freeze_mod.check_frozen_release(release_path=p_bad)
            self.assertFalse(res_bad["passed"])
            self.assertTrue(any("FILE_SHA256_MISMATCH" in e for e in res_bad["errors"]))

            # (d) Emptying freeze markdown doc MUST FAIL
            p_empty_doc = tmp_dir / "empty-freeze.md"
            p_empty_doc.write_text("", encoding="utf-8")
            res_empty_doc = freeze_mod.check_frozen_release(freeze_doc_path=p_empty_doc)
            self.assertFalse(res_empty_doc["passed"])
            self.assertTrue(any("FREEZE_DOC_MISMATCH" in e for e in res_empty_doc["errors"]))

        # (e) Backend snapshot drift between RELEASE-v1.json and reconciled.json MUST FAIL
        fake_be_rel = {"publicHttpContract": {"snapshot": "deadbeef" * 8}}
        reconciled = read_json(OUT_DIR / "ir" / "reconciled.json")
        bfl = read_json(OUT_DIR / "api-index" / "frontend-backend-links.json")
        snap_errs = freeze_mod.verify_snapshot_alignment(
            freeze_mod.compute_frontend_source_hash(), fake_be_rel, reconciled, bfl
        )
        self.assertTrue(any("RECONCILED_BACKEND_SNAPSHOT_MISMATCH" in e for e in snap_errs))
        self.assertTrue(any("LINKS_BACKEND_SNAPSHOT_MISMATCH" in e for e in snap_errs))


if __name__ == "__main__":
    unittest.main(verbosity=2)
