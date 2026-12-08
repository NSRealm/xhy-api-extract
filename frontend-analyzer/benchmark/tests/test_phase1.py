"""Phase 1 full exit-gate unit tests (20 tests covering all P1/P2 fixes, negative tests, and single-process discover)."""
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest

FRONTEND_ROOT = Path(__file__).resolve().parents[2]
WORKSPACE_ROOT = FRONTEND_ROOT.parent
DOCS_DIR = FRONTEND_ROOT / "docs"
OUT_DIR = FRONTEND_ROOT / "out"
BACKEND_RELEASE = WORKSPACE_ROOT / "contract-analyzer" / "out" / "RELEASE-v1.json"

sys.path.insert(0, str(FRONTEND_ROOT / "scripts"))
from schema_validator import offline_validator, read_json  # noqa: E402
from build_page_contracts import atomic_swap_directories, copy_preserved_llm_narratives  # noqa: E402


def load_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


class Phase1ExitGateTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.backend_release = load_json(BACKEND_RELEASE)
        cls.links = load_json(OUT_DIR / "api-index" / "frontend-backend-links.json")
        cls.recon = load_json(OUT_DIR / "api-index" / "reconciliation.json")
        cls.consumer_fields = load_json(OUT_DIR / "consumer-fields" / "consumer-response-fields.json")
        cls.enums = load_json(OUT_DIR / "consumer-fields" / "ui-enum-dictionary.json")

    def test_01_all_contracts_components_and_auto_narratives_pass_jschon(self):
        page_files = sorted((OUT_DIR / "pages" / "contracts").glob("*.json"))
        comp_files = sorted((OUT_DIR / "components").glob("*.json"))
        narr_files = sorted((OUT_DIR / "pages" / "narratives").glob("*.json"))

        self.assertEqual(len(page_files), 458)
        self.assertGreaterEqual(len(comp_files), 250)
        self.assertGreaterEqual(len(narr_files), 33)

        with offline_validator() as compile_schema:
            v_page = compile_schema(read_json(DOCS_DIR / "01-frontend-page-contract.schema.json"))
            v_comp = compile_schema(read_json(DOCS_DIR / "02-frontend-shared-component-contract.schema.json"))
            v_narr = compile_schema(read_json(DOCS_DIR / "03-frontend-behavior-narrative.schema.json"))

            for p in page_files:
                res = v_page(load_json(p))
                self.assertTrue(res.valid, f"Invalid page contract {p.name}: {res.output('basic')}")
            for p in comp_files:
                res = v_comp(load_json(p))
                self.assertTrue(res.valid, f"Invalid component contract {p.name}: {res.output('basic')}")
            for p in narr_files:
                doc = load_json(p)
                res = v_narr(doc)
                self.assertTrue(res.valid, f"Invalid auto narrative {p.name}: {res.output('basic')}")
                if doc["generationMode"] == "deterministic_auto":
                    self.assertEqual(doc["userFlows"], [])

    def test_02_login_env_qr_url_reconciled_to_xhy_api(self):
        login = load_json(OUT_DIR / "pages" / "contracts" / "constant__login.json")
        ticket_calls = [c for c in login["apiCalls"] if c["apiExportRef"] == "src/api/login.js#getQrV2Ticket"]
        status_calls = [c for c in login["apiCalls"] if c["apiExportRef"] == "src/api/login.js#qrV2Status"]
        self.assertGreaterEqual(len(ticket_calls), 2)
        self.assertGreaterEqual(len(status_calls), 1)
        for c in ticket_calls:
            self.assertEqual(c["effectiveRequest"]["baseUrlSource"], "env_qr_url")
            self.assertEqual(c["backendMatch"]["status"], "MATCHED_EXACT")
            self.assertIn("f45992b924bc513c068ff7508cd7d952bba4b9bcb9d00813ae4c5fad522401a6", c["backendMatch"]["routeIds"])
        for c in status_calls:
            self.assertEqual(c["effectiveRequest"]["baseUrlSource"], "env_qr_url")
            self.assertEqual(c["backendMatch"]["status"], "MATCHED_TEMPLATE")
            self.assertIn("fc251572d0ac7e7fe73bc0ac1accf8d0ae4afc78cce7822634acfff2069774eb", c["backendMatch"]["routeIds"])

    def test_03_cert_auto_for_node_server_routes_reconciled(self):
        cert = load_json(OUT_DIR / "pages" / "contracts" / "constant__certAutoForNode.json")
        matched_paths = {c["normalizedPath"]: c["backendMatch"]["routeIds"] for c in cert["apiCalls"]}
        self.assertIn("c351ca705b4a7733386e4c97c3ec8c28f67f3b8a7d503709439380619c6e4230", matched_paths["/server/cert/certDetail"])
        self.assertIn("152e0fcebd83d374c7ec73cbb78592c5f2de838d087baf8e1301299cc4515cae", matched_paths["/server/cert/genCertQrCode"])
        self.assertIn("5c3319c361e814d481e8ca11195390d6f7e17ce9ad6e1800ff18ea65328845c9", matched_paths["/server/cert/getCertLevelPages"])

    def test_04_activity_sign_list_distinct_call_ids_for_same_api(self):
        sign = load_json(OUT_DIR / "pages" / "contracts" / "activitySet__ActivitySignList.json")
        detail_calls = [c for c in sign["apiCalls"] if c["apiExportRef"] == "src/api/activity.js#activityDetail"]
        self.assertEqual(len(detail_calls), 2)
        self.assertEqual(len({c["callId"] for c in detail_calls}), 2)
        self.assertEqual({c["invokedFrom"]["methodOrHook"] for c in detail_calls}, {"getActivityDetail", "openPassCardDialog"})

    def test_05_shared_component_activity_agenda_guard_variants_and_upward_impact(self):
        ag = load_json(OUT_DIR / "components" / "comp__components__activity__activityAgenda.json")
        move_calls = [c for c in ag["apiCalls"] if c["apiExportRef"] == "src/api/activity.js#agendaMove"]
        self.assertEqual(len(move_calls), 1)
        mc = move_calls[0]
        self.assertIn("aId", mc["invocationGuard"])
        self.assertEqual(mc["backendMatch"]["status"], "MATCHED_ENUM_EXPANDED")
        variants = {v["variantKey"]: v for v in mc["backendMatch"]["resolvedVariants"]}
        self.assertIn("Up", variants)
        self.assertIn("Down", variants)
        self.assertNotEqual(variants["Up"]["routeIds"][0], variants["Down"]["routeIds"][0])

        up_rid = variants["Up"]["routeIds"][0]
        ag_edges = [e for e in self.links["backendToFrontend"].get(up_rid, []) if e["viaComponent"] == "comp__components__activity__activityAgenda"]
        self.assertGreaterEqual(len(ag_edges), 1)
        for e in ag_edges:
            self.assertEqual(e["variantKey"], "Up")
            self.assertEqual(e["matchCertainty"], "conditional")
            self.assertIn("aId", e["invocationGuard"])

    def test_06_traceable_response_field_mapping_and_zero_bogus_data_data(self):
        found_mapped = False
        for p in sorted((OUT_DIR / "pages" / "contracts").glob("activitySet__*.json")):
            doc = load_json(p)
            for c in doc["apiCalls"]:
                if c["apiExportRef"] != "src/api/activity.js#activityDetail":
                    continue
                for cf in c["responseFieldsConsumed"]:
                    if cf["viewFieldPath"] == "suId" and cf["rawResponsePath"] == "data.signUpInfo.id" and cf["traceableToRaw"]:
                        found_mapped = True
                    if cf["viewFieldPath"] == "registrationBeginsTime":
                        self.assertEqual(cf["rawResponsePath"], "data.signUpInfo.startTime")
                        self.assertTrue(cf["traceableToRaw"])
                        found_mapped = True
        self.assertTrue(found_mapped)

        # P1 fix: ZERO routes with bogus data.data (including examResults.vue shadowed res!)
        data_data_routes = [
            rid for rid, v in self.consumer_fields["byBackendRouteId"].items()
            if any(f["rawResponsePath"] == "data.data" for f in v["fields"])
        ]
        self.assertEqual(len(data_data_routes), 0, f"Bogus data.data regression: {data_data_routes}")

    def test_07_field_pool_four_layer_permissions(self):
        fp = load_json(OUT_DIR / "pages" / "contracts" / "set__fieldPool.json")
        rg = fp["visibilityAndPermissions"]["routeAccessGuard"]
        self.assertEqual(rg["adminPermGuardLevel"], 3)
        self.assertFalse(rg["blocksDirectUrlByBackendMenu"])

    def test_08_reconciliation_locked_snapshot_and_four_dead_inner_url_exports(self):
        expected_snap = self.backend_release["publicHttpContract"]["snapshot"]
        self.assertEqual(self.recon["sourceSnapshot"]["backendSnapshot"], expected_snap)
        self.assertEqual(self.links["sourceSnapshot"]["backendSnapshot"], expected_snap)

        dead_refs = {d["apiExportRef"] for d in self.recon["deadApiExports"]}
        for ref in (
            "src/api/cert.js#genCertQrCodeByInnerUrl",
            "src/api/cert.js#certDetailByInnerUrl",
            "src/api/cert.js#getCertLevelPagesByInnerUrl",
            "src/api/user.js#getMemberCertMinaCodeByInnerUrl",
        ):
            self.assertIn(ref, dead_refs)

    def test_09_redirect_auto_narrative_and_domain_nav_graphs(self):
        dsf_narr = load_json(OUT_DIR / "pages" / "narratives" / "activitySet__defaultSignForm.json")
        self.assertEqual(dsf_narr["routeKind"], "redirect")
        self.assertEqual(dsf_narr["generationMode"], "deterministic_auto")
        self.assertEqual(dsf_narr["userFlows"], [])
        self.assertEqual(dsf_narr["lifecycleInit"][0]["targets"], ["/activitySet/activitySettingTemplateList"])
        self.assertEqual(len(list((OUT_DIR / "domains").glob("*/nav-graph.json"))), 22)

    def test_10_golden30_locked_gt_matches_all_registered_pages(self):
        gt = load_json(FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json")
        self.assertEqual(gt["counts"]["totalPages"], 30)
        self.assertEqual(gt["counts"]["pilot20"], 20)
        self.assertEqual(gt["counts"]["canary10"], 10)
        for p in gt["pages"]:
            self.assertTrue((OUT_DIR / "pages" / "contracts" / f"{p['pageId']}.json").is_file())
            self.assertIn("menuVisibility", p["expectedPermissions"])
            self.assertIn("uiElementGuards", p["expectedPermissions"])
            self.assertIn("backendAuthRef", p["expectedPermissions"])

    def test_11_p1_missing_contracts_dir_must_fail_golden_strict(self):
        with tempfile.TemporaryDirectory(prefix="fe-empty-contracts-") as empty_dir:
            proc = subprocess.run(
                [
                    sys.executable,
                    str(FRONTEND_ROOT / "benchmark" / "evaluate_phase1_golden.py"),
                    "--strict",
                    "--no-write-report",
                    "--contracts-dir",
                    empty_dir,
                    "--links-path",
                    str(Path(empty_dir) / "missing-links.json"),
                ],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertNotEqual(proc.returncode, 0)
            out_data = json.loads(proc.stdout)
            self.assertFalse(out_data["passed"])
            self.assertEqual(out_data["combined30"]["missingContracts"], 30)
            self.assertEqual(out_data["combined30"]["callSiteRecall"], 0.0)
            self.assertEqual(out_data["combined30"]["routeIdRecall"], 0.0)

    def test_12_p1_business_layouts_extracted_and_not_auto_shelled(self):
        md = load_json(OUT_DIR / "pages" / "contracts" / "constant__memberDashboard.json")
        md_refs = {c["apiExportRef"] for c in md["apiCalls"]}
        self.assertIn("src/api/dashboard.js#getDashboardConfig", md_refs)
        self.assertIn("src/api/dashboard.js#getMemberOverview", md_refs)
        self.assertNotEqual(md["complexity"], "TRIVIAL")
        md_np = OUT_DIR / "pages" / "narratives" / "constant__memberDashboard.json"
        if md_np.is_file():
            self.assertNotEqual(load_json(md_np)["generationMode"], "deterministic_auto")

        act = load_json(OUT_DIR / "pages" / "contracts" / "constant__activity.json")
        self.assertGreaterEqual(len(act["apiCalls"]), 3)
        self.assertNotEqual(act["complexity"], "TRIVIAL")
        act_np = OUT_DIR / "pages" / "narratives" / "constant__activity.json"
        if act_np.is_file():
            self.assertNotEqual(load_json(act_np)["generationMode"], "deterministic_auto")

    def test_13_p1_reused_route_component_activity_edit_live_impact(self):
        live = load_json(OUT_DIR / "pages" / "contracts" / "activitySet__activityEditLive.json")
        shared_ids = {s["componentId"] for s in live["componentClosure"]["sharedComponentsReferenced"]}
        self.assertIn("comp__views__activity__activityList__chamberActivityEdit", shared_ids)

        edges = self.links["pageToBackend"].get("activitySet__activityEditLive", [])
        by_ref = {}
        for e in edges:
            by_ref.setdefault(e["apiExportRef"], set()).add(e["backendRouteId"])
        for req_ref in (
            "src/api/activity.js#activityDetailV3",
            "src/api/activity.js#activityAdd",
            "src/api/activity.js#activityUpdate",
        ):
            self.assertIn(req_ref, by_ref)
            for rid in by_ref[req_ref]:
                rev_pages = {e["pageId"] for e in self.links["backendToFrontend"].get(rid, [])}
                self.assertIn("activitySet__activityEditLive", rev_pages)

    def test_14_p1_scoped_slots_triggers_and_meeting_seat_product_level_guard(self):
        ca = load_json(OUT_DIR / "pages" / "contracts" / "activitySet__ChamberActivity.json")
        trigs = ca["uiSemantics"]["triggers"]
        labels = {t["label"] for t in trigs}
        for lbl in ("编辑", "报名订单", "会议排座"):
            self.assertIn(lbl, labels)

        seat_trigs = [t for t in trigs if t["label"] == "会议排座"]
        self.assertTrue(any("productLevel" in (t["guardExpr"] or "") for t in seat_trigs))
        prod_gates = ca["visibilityAndPermissions"]["uiElementGuards"]["productLevelGates"]
        self.assertTrue(
            any("productLevel" in g["expression"] and any("#L334" in ev for ev in g["evidence"]) for g in prod_gates)
        )

    def test_15_p1_scoped_param_binding_and_p2_registered_only_candidate(self):
        contacts_drifts = [
            d for d in self.recon["driftRecords"]
            if "contactsList" in d["ownerId"] and "REQUIRED_PARAM_MISSING" in d["driftFlags"]
        ]
        self.assertEqual(contacts_drifts, [])
        req_missing_total = sum(1 for d in self.recon["driftRecords"] if "REQUIRED_PARAM_MISSING" in d["driftFlags"])
        self.assertLessEqual(req_missing_total, 5)

        edl = load_json(OUT_DIR / "pages" / "contracts" / "expert__expertDepartList.json")
        ms_refs = [s for s in edl["componentClosure"]["sharedComponentsReferenced"] if "moreSearch" in s["componentId"]]
        self.assertEqual(len(ms_refs), 1)
        self.assertEqual(ms_refs[0]["impactCertainty"], "candidate")

    def test_16_p1_shared_home_layouts_are_branched_and_explicitly_link_home_component(self):
        """P1 regression: 23 Home.vue layouts are NOT TRIVIAL and explicitly link comp__views__Home."""
        home_comp = load_json(OUT_DIR / "components" / "comp__views__Home.json")
        self.assertGreaterEqual(len(home_comp["apiCalls"]), 5)
        self.assertGreaterEqual(len(home_comp["uiSemantics"]["triggers"]), 20)

        home_layouts = 0
        for p in sorted((OUT_DIR / "pages" / "contracts").glob("*.json")):
            c = load_json(p)
            if c["route"]["routeKind"] == "layout" and c["route"]["componentFile"] == "src/views/Home.vue":
                home_layouts += 1
                self.assertEqual(c["complexity"], "BRANCHED", f"{c['pageId']} should not be TRIVIAL")
                narr = load_json(OUT_DIR / "pages" / "narratives" / f"{c['pageId']}.json")
                self.assertIn("comp__views__Home", narr["summary"])
                self.assertTrue(any("comp__views__Home" in s["targets"] for s in narr["lifecycleInit"]))
                self.assertTrue(any(se["kind"] == "shared_component_open" and se["target"] == "comp__views__Home" for se in narr["sideEffects"]))
        self.assertEqual(home_layouts, 23)

    def test_17_p1_corrupted_backend_auth_and_ui_guard_must_fail_golden_strict(self):
        """P1 regression: emptying backendAuthRef or corrupting 会议排座 guard/evidence MUST fail --strict."""
        with tempfile.TemporaryDirectory(prefix="fe-corrupt-gt-") as tmp:
            tmp_contracts = Path(tmp)
            for p in (OUT_DIR / "pages" / "contracts").glob("*.json"):
                shutil.copy2(p, tmp_contracts / p.name)

            # Corruption A: empty backendAuthRef.authLevelsObserved & evidence across all 30 contracts
            gt = load_json(FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json")
            for entry in gt["pages"]:
                cp = tmp_contracts / f"{entry['pageId']}.json"
                doc = load_json(cp)
                doc["visibilityAndPermissions"]["backendAuthRef"]["authLevelsObserved"] = []
                doc["visibilityAndPermissions"]["backendAuthRef"]["evidence"] = []
                cp.write_text(json.dumps(doc, ensure_ascii=False), encoding="utf-8")

            proc_a = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase1_golden.py"), "--strict", "--no-write-report", "--contracts-dir", str(tmp_contracts)],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc_a.returncode, 0, "Emptied backendAuthRef unexpectedly passed --strict!")
            self.assertLess(json.loads(proc_a.stdout)["combined30"]["fourLayerPermissionAccuracy"], 0.5)

            # Restore clean copies, then Corruption B: strip 会议排座 guard & corrupt #L334 evidence
            for p in (OUT_DIR / "pages" / "contracts").glob("*.json"):
                shutil.copy2(p, tmp_contracts / p.name)
            ca_p = tmp_contracts / "activitySet__ChamberActivity.json"
            ca_doc = load_json(ca_p)
            for g in ca_doc["visibilityAndPermissions"]["uiElementGuards"]["productLevelGates"]:
                g["evidence"] = ["src/views/activity/activityList/chamberActivity.vue#L999"]
            for t in ca_doc["uiSemantics"]["triggers"]:
                if t["label"] == "会议排座":
                    t["guardExpr"] = None
            ca_p.write_text(json.dumps(ca_doc, ensure_ascii=False), encoding="utf-8")

            proc_b = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase1_golden.py"), "--strict", "--no-write-report", "--contracts-dir", str(tmp_contracts)],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc_b.returncode, 0, "Corrupted 会议排座 guard/evidence unexpectedly passed --strict!")
            self.assertLess(json.loads(proc_b.stdout)["combined30"]["fourLayerPermissionAccuracy"], 1.0)

    def test_18_p2_atomic_publish_rollback_and_preserve_llm_narratives(self):
        """P2 regression: mid-publish failure rolls back completely (zero mixed batches) AND preserves LLM narratives."""
        with tempfile.TemporaryDirectory(prefix="fe-rollback-") as tmp:
            root = Path(tmp)
            # Case A: injected failure on 2nd directory swap -> 1st directory MUST roll back to v1!
            t1, t2 = root / "dir1", root / "dir2"
            s1, s2 = root / "stage1", root / "stage2"
            for d in (t1, t2, s1, s2):
                d.mkdir()
            (t1 / "a.json").write_text('{"batch": 1}', encoding="utf-8")
            (t2 / "b.json").write_text('{"batch": 1}', encoding="utf-8")
            (s1 / "a.json").write_text('{"batch": 2}', encoding="utf-8")
            (s2 / "b.json").write_text('{"batch": 2}', encoding="utf-8")

            def fail_second_dir(idx, _s, _t):
                if idx == 1:
                    raise OSError("Simulated mid-batch failure on dir 2")

            with self.assertRaises(OSError):
                atomic_swap_directories([(s1, t1), (s2, t2)], on_before_swap=fail_second_dir)
            self.assertEqual(load_json(t1 / "a.json")["batch"], 1)
            self.assertEqual(load_json(t2 / "b.json")["batch"], 1)

            # Case B: injected failure on 2nd file in transactional fallback -> 1st file MUST roll back to v1!
            (t1 / "f1.json").write_text('{"batch": 1}', encoding="utf-8")
            (t1 / "f2.json").write_text('{"batch": 1}', encoding="utf-8")
            (s1 / "f1.json").write_text('{"batch": 2}', encoding="utf-8")
            (s1 / "f2.json").write_text('{"batch": 2}', encoding="utf-8")

            def fail_second_file(fidx, _src, _dst):
                if fidx == 1:
                    raise OSError("Simulated mid-copy failure on file 2")

            with self.assertRaises(OSError):
                atomic_swap_directories([(s1, t1)], on_before_file=fail_second_file)
            self.assertEqual(load_json(t1 / "f1.json")["batch"], 1)
            self.assertEqual(load_json(t1 / "f2.json")["batch"], 1)

            # Case C: LLM narrative preservation during staging
            narr_live = root / "narr_live"
            narr_stage = root / "narr_stage"
            narr_live.mkdir()
            narr_stage.mkdir()
            (narr_live / "p_llm.json").write_text('{"generationMode": "llm", "summary": "keep"}', encoding="utf-8")
            (narr_live / "stale_auto.json").write_text('{"generationMode": "deterministic_auto"}', encoding="utf-8")
            (narr_stage / "new_auto.json").write_text('{"generationMode": "deterministic_auto"}', encoding="utf-8")
            preserved = copy_preserved_llm_narratives(narr_live, narr_stage)
            self.assertEqual(preserved, 1)
            atomic_swap_directories([(narr_stage, narr_live)])
            self.assertTrue((narr_live / "p_llm.json").is_file())
            self.assertFalse((narr_live / "stale_auto.json").is_file())
            self.assertTrue((narr_live / "new_auto.json").is_file())

    def test_19_p2_registered_only_candidate_propagates_to_descendants(self):
        """P2 regression: when PageA only registers CompB (registered_only) and CompB mounts CompC, CompC MUST be candidate."""
        with tempfile.TemporaryDirectory(prefix="fe-cand-prop-") as tmp:
            ir_dir = Path(tmp)
            (ir_dir / "router.json").write_text(json.dumps({
                "permissionFacts": {},
                "routes": [{
                    "pageId": "dom__pageA", "routeKind": "page", "routerMapKind": "asyncRouterMap",
                    "menuDomain": "dom", "rawPath": "pageA", "fullPath": "/dom/pageA", "routeName": "pageA",
                    "menuTrail": ["dom"], "componentFile": "src/views/pageA.vue", "redirectTarget": None,
                    "hiddenInMenu": False, "keepAlive": False, "isWhiteList": False, "isIframeEntry": False,
                    "adminPermLevel": None, "inheritedAdminPermLevel": None, "meta": {}, "evidence": ["src/router/index.js#L1"],
                }],
            }), encoding="utf-8")
            (ir_dir / "api-modules.json").write_text(json.dumps({
                "exports": [{
                    "apiExportRef": "src/api/fee.js#feeList", "file": "src/api/fee.js", "exportName": "feeList",
                    "httpCalls": [{
                        "effectiveRequest": {"httpMethod": "GET", "contentType": "query", "baseUrlSource": "default_root_url", "resolvedBasePrefix": "/admin", "requestConfigOverrides": []},
                        "rawUrlExpr": "'/fee/list'", "normalizedPath": "/admin/fee/list", "urlDynamicKind": "static", "dynamicParts": [], "postTransformFn": None, "evidence": "src/api/fee.js#L1",
                    }],
                }],
            }), encoding="utf-8")
            (ir_dir / "js-modules.json").write_text(json.dumps({"files": {}}), encoding="utf-8")
            empty_state = {"vuexReads": [], "vuexWrites": [], "storageReads": [], "storageWrites": [], "busEmits": [], "busListens": []}
            empty_ui = {"triggers": [], "formValidationRules": [], "inlineEnums": [], "externalCapabilities": [], "tableColumnProps": []}
            (ir_dir / "sfc-facts.json").write_text(json.dumps({
                "files": {
                    "src/views/pageA.vue": {
                        "file": "src/views/pageA.vue", "totalLines": 10,
                        "optionsMeta": {"name": "pageA", "mixins": [], "components": {"CompB": {"filePath": "src/components/compB.vue", "evidence": "src/views/pageA.vue#L5"}}, "props": [], "emits": [], "slots": []},
                        "imports": [], "routeInputs": {"query": [], "params": []}, "apiCallSites": [], "methodCallArgs": {},
                        "refMethodCalls": [], "globalDrawerCalls": [], "outboundNavigations": [], "stateAndStorage": empty_state,
                        "uiSemantics": empty_ui, "mountedComponents": [], "inlineTemplateGuards": [], "scriptFeatureFlags": [],
                    },
                    "src/components/compB.vue": {
                        "file": "src/components/compB.vue", "totalLines": 10,
                        "optionsMeta": {"name": "compB", "mixins": [], "components": {"CompC": {"filePath": "src/components/compC.vue", "evidence": "src/components/compB.vue#L5"}}, "props": [], "emits": [], "slots": []},
                        "imports": [], "routeInputs": {"query": [], "params": []}, "apiCallSites": [], "methodCallArgs": {},
                        "refMethodCalls": [], "globalDrawerCalls": [], "outboundNavigations": [], "stateAndStorage": empty_state,
                        "uiSemantics": empty_ui,
                        "mountedComponents": [{"tagName": "CompC", "refName": None, "propsPassed": [], "eventsBound": [], "guardExpr": None, "evidence": ["src/components/compB.vue#L2"]}],
                        "inlineTemplateGuards": [], "scriptFeatureFlags": [],
                    },
                    "src/components/compC.vue": {
                        "file": "src/components/compC.vue", "totalLines": 10,
                        "optionsMeta": {"name": "compC", "mixins": [], "components": {}, "props": [], "emits": [], "slots": []},
                        "imports": [], "routeInputs": {"query": [], "params": []},
                        "apiCallSites": [{"callStyle": "api_module", "apiExportRef": "src/api/fee.js#feeList", "directHttp": None, "methodOrHook": "mounted", "invocationGuard": None, "unwrappedByResFn": False, "cachedByDecorator": False, "literalArgs": [], "requestFieldsPassed": [], "responseFieldsAccessed": [], "evidence": ["src/components/compC.vue#L7"], "line": 7}],
                        "methodCallArgs": {}, "refMethodCalls": [], "globalDrawerCalls": [], "outboundNavigations": [], "stateAndStorage": empty_state,
                        "uiSemantics": empty_ui, "mountedComponents": [], "inlineTemplateGuards": [], "scriptFeatureFlags": [],
                    },
                },
            }), encoding="utf-8")

            node_code = (
                f"const {{ buildDependencyGraph }} = require({json.dumps(str(FRONTEND_ROOT / 'extractor' / 'src' / 'build_dependency_graph.js'))});"
                f"const res = buildDependencyGraph({json.dumps(str(ir_dir))});"
                "console.log(JSON.stringify(res.sharedComponents['comp__components__compC'].referencedByPages));"
            )
            proc = subprocess.run(["node", "-e", node_code], capture_output=True, text=True, check=True)
            refs = json.loads(proc.stdout)
            self.assertEqual(len(refs), 1)
            self.assertEqual(refs[0]["pageId"], "dom__pageA")
            self.assertEqual(refs[0]["impactCertainty"], "candidate", f"Descendant lost candidate certainty: {refs}")


    def test_20_proven_query_suffixes_reconcile_to_their_post_routes(self):
        cases = (
            (
                "comp__views__cert__components__certClassificationQueryDialog",
                "saveClassificationFields", "/admin/cert/classificationFields",
                ["shId", "classificationId"], "a5b40e5b0c45668a",
            ),
            (
                "comp__components__vis__searchRulePanel",
                "saveConditions", "/admin/fieldSearch/save",
                ["subjectId", "subjectType"], "0f9801633edb5d07",
            ),
        )
        for component, export, path, query_fields, route_id in cases:
            with self.subTest(export=export):
                contract = load_json(OUT_DIR / "components" / f"{component}.json")
                call = next(c for c in contract["apiCalls"] if c["apiExportRef"].endswith(f"#{export}"))
                self.assertEqual(call["effectiveRequest"]["httpMethod"], "POST")
                self.assertEqual(call["normalizedPath"], path)
                self.assertEqual(call["effectiveRequest"]["queryFields"], query_fields)
                self.assertEqual(call["backendMatch"]["status"], "MATCHED_EXACT")
                self.assertEqual(call["backendMatch"]["driftFlags"], [])
                self.assertEqual([rid[:16] for rid in call["backendMatch"]["routeIds"]], [route_id])
                self.assertNotIn(call["callId"], {c["callId"] for c in self.recon["unmatchedFrontendCalls"]})


if __name__ == "__main__":
    unittest.main(verbosity=2)
