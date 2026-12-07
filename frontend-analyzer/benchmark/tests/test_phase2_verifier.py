"""Phase 2 strict 6-gate verifier unit tests (incl. mandatory P1 zero-step adversarial negative test)."""
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest

FRONTEND_ROOT = Path(__file__).resolve().parents[2]
WORKSPACE_ROOT = FRONTEND_ROOT.parent
CONSOLE_ROOT = WORKSPACE_ROOT / "console-main" / "console"
DOCS_DIR = FRONTEND_ROOT / "docs"
OUT_DIR = FRONTEND_ROOT / "out"

sys.path.insert(0, str(FRONTEND_ROOT / "scripts"))
from schema_validator import offline_validator, read_json  # noqa: E402
from verify_frontend_narratives import LineCountCache, verify_single_narrative  # noqa: E402


def make_base_narrative(page_id: str, route_kind: str = "page", mode: str = "llm") -> dict:
    return {
        "narrativeVersion": "frontend-behavior-narrative/0.1",
        "pageId": page_id,
        "routeKind": route_kind,
        "generationMode": mode,
        "summary": "测试页面行为说明。",
        "entryAndVisibility": {
            "accessPath": "从菜单或列表进入",
            "queryAndParams": [],
            "menuVisibilityRules": ["由后端 res.path 控制菜单显隐"],
            "routeAccessRules": ["需已登录；不按 res.path 拦截 URL 直达"],
            "uiElementRules": [],
            "backendAuthSummary": "admin",
            "evidence": ["src/router/index.js#L1"],
        },
        "lifecycleInit": [],
        "userFlows": [],
        "sideEffects": [],
        "edgeCasesAndErrors": [],
        "uncertainties": [],
    }


class Phase2VerifierTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.line_cache = LineCountCache(CONSOLE_ROOT)
        cls._ctx = offline_validator()
        compile_schema = cls._ctx.__enter__()
        cls.v_narr = staticmethod(compile_schema(read_json(DOCS_DIR / "03-frontend-behavior-narrative.schema.json")))

    @classmethod
    def tearDownClass(cls):
        cls._ctx.__exit__(None, None, None)

    def test_01_all_33_existing_auto_narratives_pass_strict_verifier(self):
        narrs = sorted((OUT_DIR / "pages" / "narratives").glob("*.json"))
        self.assertGreaterEqual(len(narrs), 33)
        for np in narrs:
            pid = np.stem
            contract = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
            narr = read_json(np)
            if narr["generationMode"] != "deterministic_auto":
                continue
            res = verify_single_narrative(pid, narr, contract, None, self.v_narr, self.line_cache)
            self.assertTrue(res["passed"], f"Auto narrative {pid} failed strict verifier: {res['errors']}")

    def test_02_p1_adversarial_zero_step_activity_sign_list_must_fail(self):
        """Mandatory P1 negative test: dumping both resolved activityDetail callIds into kind='other' uncertainties with 0 steps MUST FAIL."""
        pid = "activitySet__ActivitySignList"
        contract = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
        detail_calls = [c["callId"] for c in contract["apiCalls"] if c["apiExportRef"] == "src/api/activity.js#activityDetail"]
        self.assertEqual(len(detail_calls), 2)

        narr = make_base_narrative(pid)
        narr["uncertainties"] = [
            {"refId": detail_calls[0], "kind": "other", "detail": "略过初始化调用", "evidence": ["src/views/activity/activityList/sign/activitySignList.vue#L1235"]},
            {"refId": detail_calls[1], "kind": "other", "detail": "略过通行证调用", "evidence": ["src/views/activity/activityList/sign/activitySignList.vue#L2771"]},
        ]
        res = verify_single_narrative(pid, narr, contract, None, self.v_narr, self.line_cache)
        self.assertFalse(res["passed"])
        self.assertEqual(res["stepCoveredCount"], 0)
        self.assertEqual(res["exemptedCount"], 0)
        for cid in detail_calls:
            self.assertIn(cid, res["missingCallIds"])

    def test_03_valid_diagnostic_bound_exemption_is_allowed_and_counted_separately(self):
        pid = "activitySet__activityAudit"
        contract = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
        calls = contract["apiCalls"]
        self.assertGreaterEqual(len(calls), 2)

        # Inject an UNRESOLVED_DYNAMIC_URL diagnostic on calls[1] only
        contract_copy = json.loads(json.dumps(contract))
        contract_copy["diagnostics"].append({
            "diagnosticId": "diag_dyn_1",
            "code": "UNRESOLVED_DYNAMIC_URL",
            "severity": "warning",
            "message": "动态地址",
            "relatedCallId": calls[1]["callId"],
            "evidence": calls[1]["evidence"],
        })

        narr = make_base_narrative(pid)
        narr["lifecycleInit"] = [{
            "order": 1,
            "hook": "created",
            "condition": "无条件",
            "action": "加载审核列表",
            "targets": [calls[0]["normalizedPath"] or "api"],
            "coveredCallIds": [calls[0]["callId"]],
            "outcome": "渲染列表",
            "evidence": calls[0]["evidence"],
        }]
        # Mention any outbound navs/shared refs if present
        for nav in contract_copy["outboundNavigations"]:
            narr["sideEffects"].append({"kind": "route_navigation", "target": nav["targetPageId"] or nav["targetRaw"], "detail": "跳转", "evidence": nav["evidence"]})
        for ref in contract_copy["componentClosure"]["sharedComponentsReferenced"]:
            if ref["impactCertainty"] != "candidate":
                narr["sideEffects"].append({"kind": "shared_component_open", "target": ref["componentId"], "detail": "打开组件", "evidence": ref["evidence"]})
        narr["uncertainties"] = [{
            "refId": calls[1]["callId"],
            "kind": "unresolved_dynamic_url",
            "detail": "调用 URL 无法静态确定",
            "evidence": calls[1]["evidence"],
        }]

        res = verify_single_narrative(pid, narr, contract_copy, None, self.v_narr, self.line_cache)
        self.assertTrue(res["passed"], f"Expected valid diagnostic-bound exemption to pass, got: {res['errors']}")
        self.assertEqual(res["stepCoveredCount"], 1)
        self.assertEqual(res["exemptedCount"], 1)
        self.assertEqual(res["exemptedCallIds"], [calls[1]["callId"]])

    def test_04_out_of_range_evidence_fabricated_call_id_and_permission_conflicts_fail(self):
        pid = "set__fieldPool"
        contract = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
        narr = make_base_narrative(pid)
        narr["entryAndVisibility"]["routeAccessRules"] = ["所有管理员无限制可访问"]
        narr["entryAndVisibility"]["evidence"] = ["src/views/set/fieldPool.vue#L999999"]
        narr["lifecycleInit"] = [{
            "order": 2,  # non-sequential!
            "hook": "created",
            "condition": "无条件",
            "action": "加载字段池",
            "targets": ["api"],
            "coveredCallIds": ["nonexistent__call_id"],
            "outcome": "渲染",
            "evidence": ["src/views/set/fieldPool.vue#L1"],
        }]

        res = verify_single_narrative(pid, narr, contract, None, self.v_narr, self.line_cache)
        self.assertFalse(res["passed"])
        err_blob = " ".join(res["errors"])
        self.assertIn("EVIDENCE_LINE_OUT_OF_RANGE", err_blob)
        self.assertIn("FABRICATED_CALL_IDS", err_blob)
        self.assertIn("NON_SEQUENTIAL_LIFECYCLE_ORDER", err_blob)
        self.assertIn("CONFLICT_ADMIN_PERM_CLAIMED_UNRESTRICTED", err_blob)

    def test_05_missing_slice_truncated_uncertainty_fails(self):
        pid = "set__fieldPool"
        contract = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
        bundle = {
            "diagnostics": [{
                "diagnosticId": "set__fieldPool__d_slice_truncated",
                "code": "SLICE_TRUNCATED",
                "severity": "warning",
                "message": "切片截断",
                "relatedCallId": None,
                "evidence": ["src/views/set/fieldPool.vue#L1"],
            }]
        }
        narr = make_base_narrative(pid)
        narr["lifecycleInit"] = [{
            "order": 1,
            "hook": "created",
            "condition": "无条件",
            "action": "加载字段池",
            "targets": [c["normalizedPath"] or "api" for c in contract["apiCalls"]],
            "coveredCallIds": [c["callId"] for c in contract["apiCalls"]],
            "outcome": "渲染",
            "evidence": ["src/views/set/fieldPool.vue#L1"],
        }]
        res = verify_single_narrative(pid, narr, contract, bundle, self.v_narr, self.line_cache)
        self.assertFalse(res["passed"])
        self.assertTrue(any("MISSING_DIAGNOSTIC_UNCERTAINTY" in e for e in res["errors"]))

    def test_06_p1_page_level_slice_truncated_must_not_exempt_resolved_calls(self):
        """P1 regression: dumping all 45 resolved ActivitySignList calls into slice_truncated uncertainties with 0 steps MUST FAIL."""
        pid = "activitySet__ActivitySignList"
        contract = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
        bundle = read_json(OUT_DIR / "llm-bundles" / "pages" / f"{pid}.json")
        self.assertEqual(len(contract["apiCalls"]), 45)
        self.assertTrue(any(d["code"] == "SLICE_TRUNCATED" and d.get("relatedCallId") is None for d in bundle["diagnostics"]))

        narr = make_base_narrative(pid)
        narr["uncertainties"] = [
            {"refId": c["callId"], "kind": "slice_truncated", "detail": "因页级截断跳过", "evidence": c["evidence"]}
            for c in contract["apiCalls"]
        ]
        res = verify_single_narrative(pid, narr, contract, bundle, self.v_narr, self.line_cache)
        self.assertFalse(res["passed"])
        self.assertEqual(res["stepCoveredCount"], 0)
        self.assertEqual(res["exemptedCount"], 0)
        self.assertEqual(len(res["missingCallIds"]), 45)

    def test_07_p2_empty_staging_shard_must_not_borrow_live_llm_narratives(self):
        """P2 regression: --shard P2-golden30.json --staging <empty_dir> --exact-shard --strict MUST FAIL with missing=29."""
        with tempfile.TemporaryDirectory(prefix="fe-empty-stage-") as empty_stage:
            proc = subprocess.run(
                [
                    sys.executable,
                    str(FRONTEND_ROOT / "scripts" / "verify_frontend_narratives.py"),
                    "--shard",
                    str(OUT_DIR / "llm-bundles" / "shards" / "P2-golden30.json"),
                    "--staging",
                    empty_stage,
                    "--exact-shard",
                    "--strict",
                ],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertNotEqual(proc.returncode, 0, "Empty staging dir unexpectedly borrowed live LLM narratives!")
            summary = json.loads(proc.stdout)
            self.assertEqual(summary["checked"], 0)
            self.assertEqual(summary["missing"], 29)

    def test_08_p1_l2_eval_must_fail_when_golden30_pages_are_missing(self):
        """P1 regression: keeping only 16 of 30 Golden narratives MUST FAIL evaluate_phase2_l2.py --strict."""
        gt = read_json(FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json")
        with tempfile.TemporaryDirectory(prefix="fe-partial-l2-") as tmp:
            tmp_dir = Path(tmp)
            for entry in gt["pages"][:16]:
                pid = entry["pageId"]
                shutil.copy2(OUT_DIR / "pages" / "narratives" / f"{pid}.json", tmp_dir / f"{pid}.json")
            proc = subprocess.run(
                [
                    sys.executable,
                    str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"),
                    "--narratives-dir",
                    str(tmp_dir),
                    "--strict",
                    "--no-write-report",
                ],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertNotEqual(proc.returncode, 0)
            out_data = json.loads(proc.stdout)
            self.assertFalse(out_data["passed"])
            self.assertEqual(out_data["goldenPageCoverage"]["missingNarratives"], 14)

    def test_09_p2_l2_eval_must_fail_on_wrong_condition_operator_or_reversed_step_order(self):
        """P2 regression: mutating productLevel*1 >= 1 -> productLevel < 0 OR reversing step order MUST FAIL with contradiction."""
        with tempfile.TemporaryDirectory(prefix="fe-corrupt-l2-") as tmp:
            tmp_dir = Path(tmp)
            for p in (OUT_DIR / "pages" / "narratives").glob("*.json"):
                shutil.copy2(p, tmp_dir / p.name)

            # Corruption A: wrong comparison operator on ChamberActivity 会议排座
            ca_p = tmp_dir / "activitySet__ChamberActivity.json"
            ca_txt = ca_p.read_text(encoding="utf-8")
            ca_txt = ca_txt.replace("productLevel*1 >= 1", "productLevel < 0").replace("productLevel * 1 >= 1", "productLevel < 0").replace("productLevel >= 1", "productLevel < 0")
            ca_p.write_text(ca_txt, encoding="utf-8")

            proc_a = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--strict", "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc_a.returncode, 0, "Wrong operator productLevel < 0 unexpectedly passed L2 --strict!")
            out_a = json.loads(proc_a.stdout)
            self.assertFalse(out_a["passed"])
            self.assertGreaterEqual(out_a["combined30"]["contradictions"], 1)

            # Restore ChamberActivity, then Corruption B: reverse order in activityAudit inline audit flow (reload BEFORE submit!)
            shutil.copy2(OUT_DIR / "pages" / "narratives" / "activitySet__ChamberActivity.json", ca_p)
            aa_p = tmp_dir / "activitySet__activityAudit.json"
            aa_doc = read_json(aa_p)
            for flow in aa_doc["userFlows"]:
                if any("activitySet__activityAudit__c002__auditActivity" in s["coveredCallIds"] for s in flow["steps"]):
                    # Swap order of c002 and c001 steps
                    for s in flow["steps"]:
                        if "activitySet__activityAudit__c002__auditActivity" in s["coveredCallIds"]:
                            s["order"] = 99
                        elif "activitySet__activityAudit__c001__getAuditList" in s["coveredCallIds"]:
                            s["order"] = 1
            aa_p.write_text(json.dumps(aa_doc, ensure_ascii=False, indent=2), encoding="utf-8")

            proc_b = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--strict", "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc_b.returncode, 0, "Reversed step order unexpectedly passed L2 --strict!")
            out_b = json.loads(proc_b.stdout)
            self.assertFalse(out_b["passed"])
            self.assertGreaterEqual(out_b["combined30"]["contradictions"], 1)

    def test_10_p1_emptying_backend_auth_summary_must_fail_four_layer_gate(self):
        """P1 regression: clearing backendAuthSummary on all 27 backend-matched Golden pages MUST FAIL L2 --strict."""
        gt = read_json(FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json")
        with tempfile.TemporaryDirectory(prefix="fe-empty-beauth-") as tmp:
            tmp_dir = Path(tmp)
            cleared = 0
            for entry in gt["pages"]:
                pid = entry["pageId"]
                doc = read_json(OUT_DIR / "pages" / "narratives" / f"{pid}.json")
                if entry["expectedPermissions"]["backendAuthRef"]["expectMatchedRoutes"]:
                    doc["entryAndVisibility"]["backendAuthSummary"] = None
                    cleared += 1
                (tmp_dir / f"{pid}.json").write_text(json.dumps(doc, ensure_ascii=False, indent=2), encoding="utf-8")
            self.assertEqual(cleared, 27)
            proc = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--strict", "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc.returncode, 0, "Clearing backendAuthSummary unexpectedly passed L2 --strict!")
            out = json.loads(proc.stdout)
            self.assertFalse(out["passed"])
            self.assertLess(out["fourLayerPermissions"]["combined30"]["pageAccuracy"], 0.95)
            self.assertEqual(out["fourLayerPermissions"]["combined30"]["passedPages"], 3)

    def test_11_p1_missing_both_contract_and_narrative_must_not_shrink_phase2_scope(self):
        """P1 regression: deleting BOTH contract & narrative for user__contactsTag MUST FAIL --scope phase2 --strict."""
        with tempfile.TemporaryDirectory(prefix="fe-missing-pair-") as tmp:
            tmp_root = Path(tmp)
            tmp_c = tmp_root / "contracts"
            tmp_n = tmp_root / "narratives"
            shutil.copytree(OUT_DIR / "pages" / "contracts", tmp_c)
            shutil.copytree(OUT_DIR / "pages" / "narratives", tmp_n)
            (tmp_c / "user__contactsTag.json").unlink()
            (tmp_n / "user__contactsTag.json").unlink()
            proc = subprocess.run(
                [
                    sys.executable,
                    str(FRONTEND_ROOT / "scripts" / "verify_frontend_narratives.py"),
                    "--scope", "phase2",
                    "--contracts-dir", str(tmp_c),
                    "--staging", str(tmp_n),
                    "--strict",
                ],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc.returncode, 0, "Missing contract+narrative pair silently shrank phase2 scope!")
            summary = json.loads(proc.stdout)
            self.assertEqual(summary["expected"], 145)
            self.assertEqual(summary["checked"], 144)
            self.assertEqual(summary["missing"], 1)
            self.assertEqual(summary["missingContracts"], 1)
            self.assertIn("user__contactsTag", summary["missingPageIds"])
            self.assertIn("user__contactsTag", summary["missingContractPageIds"])

    def test_12_p2_or_to_and_mutation_and_subform_dual_route_boundary_must_fail_l2(self):
        """P2 regression: mutating needSign || needRegistration -> && OR omitting /form/subFormList login rule MUST FAIL L2 --strict."""
        with tempfile.TemporaryDirectory(prefix="fe-p2-l2-mut-") as tmp:
            tmp_dir = Path(tmp)
            for p in (OUT_DIR / "pages" / "narratives").glob("*.json"):
                shutil.copy2(p, tmp_dir / p.name)

            # Mutation A: replace || with && for 报名订单
            ca_p = tmp_dir / "activitySet__ChamberActivity.json"
            ca_txt = ca_p.read_text(encoding="utf-8").replace("row.needSign || row.needRegistration", "row.needSign && row.needRegistration")
            ca_p.write_text(ca_txt, encoding="utf-8")
            proc_a = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--strict", "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc_a.returncode, 0, "Mutating || to && on L2-005 unexpectedly passed!")
            out_a = json.loads(proc_a.stdout)
            self.assertGreaterEqual(out_a["combined30"]["contradictions"], 1)

            # Restore ChamberActivity, then Mutation B1: omit /form/subFormList contrast -> L2-045 MUST fail
            shutil.copy2(OUT_DIR / "pages" / "narratives" / "activitySet__ChamberActivity.json", ca_p)
            sf_p = tmp_dir / "constant__subFormList.json"
            sf_doc = read_json(sf_p)
            sf_doc["entryAndVisibility"]["routeAccessRules"] = ["命中 whiteList 白名单，免登录直接放行。"]
            sf_p.write_text(json.dumps(sf_doc, ensure_ascii=False, indent=2), encoding="utf-8")
            proc_b1 = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            out_b1 = json.loads(proc_b1.stdout)
            self.assertTrue(any(f["assertionId"] == "L2-045" for f in out_b1["combined30"]["failures"]), "Omitting /form/subFormList did not fail L2-045!")

            # Mutation B2: wrongly apply whitelist login-free claim to /form/subFormList -> contradiction MUST fail --strict
            sf_doc["entryAndVisibility"]["routeAccessRules"] = [
                "/subFormList 与 /form/subFormList 均命中 whiteList 白名单，免登录直接放行。"
            ]
            sf_p.write_text(json.dumps(sf_doc, ensure_ascii=False, indent=2), encoding="utf-8")
            proc_b2 = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--strict", "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc_b2.returncode, 0, "Falsely applying whitelist to /form/subFormList unexpectedly passed L2 --strict!")
            out_b2 = json.loads(proc_b2.stdout)
            self.assertGreaterEqual(out_b2["combined30"]["contradictions"], 1)
            self.assertTrue(any(f["assertionId"] == "L2-045" and f["contradiction"] for f in out_b2["combined30"]["failures"]))

    def test_13_p2_removing_go_minus_1_return_flow_must_fail_strict_verifier(self):
        """P2 regression: removing return_to_parent_page flow and -1 sideEffect from user__assessResult MUST FAIL."""
        pid = "user__assessResult"
        contract = read_json(OUT_DIR / "pages" / "contracts" / f"{pid}.json")
        narr = read_json(OUT_DIR / "pages" / "narratives" / f"{pid}.json")
        narr["userFlows"] = [f for f in narr["userFlows"] if f["flowId"] != "return_to_parent_page"]
        narr["sideEffects"] = [se for se in narr["sideEffects"] if se.get("target") != "-1"]
        res = verify_single_narrative(pid, narr, contract, None, self.v_narr, self.line_cache)
        self.assertFalse(res["passed"])
        self.assertTrue(any("MISSING_OUTBOUND_NAVIGATION: go(-1)" in e for e in res["errors"]), f"Unexpected errors: {res['errors']}")

    def test_14_p2_rendered_markdown_preserves_full_route_id_and_response_fields(self):
        """P2 regression: ActivitySignList Markdown MUST preserve full 64-char routeIds and render data.cancelUserCount."""
        contract = read_json(OUT_DIR / "pages" / "contracts" / "activitySet__ActivitySignList.json")
        md_text = (OUT_DIR / "pages" / "docs" / "activitySet" / "activitySet__ActivitySignList.md").read_text(encoding="utf-8")
        self.assertIn("data.cancelUserCount", md_text)
        self.assertIn("消费响应字段明细", md_text)
        sample_rids = [rid for c in contract["apiCalls"] for rid in c["backendMatch"]["routeIds"]][:5]
        self.assertGreaterEqual(len(sample_rids), 5)
        for rid in sample_rids:
            self.assertEqual(len(rid), 64)
            self.assertIn(f"`{rid}`", md_text)
            self.assertNotIn(f"`{rid[:10]}...`", md_text)

    def test_15_p1_member_field_only_contains_reachable_get_form_config(self):
        """P1 regression: user__MemberField contract & narrative only include actually invoked getFormConfigMixin."""
        contract = read_json(OUT_DIR / "pages" / "contracts" / "user__MemberField.json")
        narr = read_json(OUT_DIR / "pages" / "narratives" / "user__MemberField.json")
        self.assertEqual([c["callId"] for c in contract["apiCalls"]], ["user__MemberField__c001__getFormConfig"])
        self.assertEqual(len(narr["lifecycleInit"]), 1)
        self.assertEqual(narr["lifecycleInit"][0]["hook"], "created")
        self.assertEqual(narr["lifecycleInit"][0]["coveredCallIds"], ["user__MemberField__c001__getFormConfig"])

    def test_16_p1_inverted_permission_semantics_must_fail_four_layer_gate(self):
        """P1 regression: rewriting 24 Token-protected pages as '所有接口都允许匿名访问，无需 Token 鉴权' MUST FAIL L2 --strict."""
        gt = read_json(FRONTEND_ROOT / "benchmark" / "golden-30" / "deterministic-gt.json")
        with tempfile.TemporaryDirectory(prefix="fe-invert-perm-") as tmp:
            tmp_dir = Path(tmp)
            inverted_token = 0
            for entry in gt["pages"]:
                pid = entry["pageId"]
                doc = read_json(OUT_DIR / "pages" / "narratives" / f"{pid}.json")
                req_levels = entry["expectedPermissions"]["backendAuthRef"]["requiredAuthLevels"]
                has_token = any("TokenAuthenticationManager" in lv or "AuthenticationFilter" in lv for lv in req_levels)
                has_allow = any(lv == "allowlist" for lv in req_levels)
                if has_token and not has_allow:
                    doc["entryAndVisibility"]["backendAuthSummary"] = "所有接口都允许匿名访问，无需 Token 鉴权。"
                    inverted_token += 1
                (tmp_dir / f"{pid}.json").write_text(json.dumps(doc, ensure_ascii=False, indent=2), encoding="utf-8")
            self.assertEqual(inverted_token, 24)
            proc = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--strict", "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc.returncode, 0, "Inverted Token->anonymous backendAuthSummary unexpectedly passed L2 --strict!")
            out = json.loads(proc.stdout)
            self.assertFalse(out["passed"])
            self.assertEqual(out["fourLayerPermissions"]["combined30"]["passedPages"], 6)
            self.assertLess(out["fourLayerPermissions"]["combined30"]["layerAccuracy"], 0.95)

            # Also test inverting Layer 2 requiresLogin -> 免登录直接访问 on login-required routes
            inverted_login = 0
            for entry in gt["pages"]:
                pid = entry["pageId"]
                doc = read_json(OUT_DIR / "pages" / "narratives" / f"{pid}.json")
                rg = entry["expectedPermissions"]["routeAccessGuard"]
                if (not rg["isWhiteList"]) and rg["requiresLogin"]:
                    doc["entryAndVisibility"]["routeAccessRules"] = ["无需登录，允许未登录直接访问。"]
                    inverted_login += 1
                (tmp_dir / f"{pid}.json").write_text(json.dumps(doc, ensure_ascii=False, indent=2), encoding="utf-8")
            self.assertGreaterEqual(inverted_login, 20)
            proc_l2 = subprocess.run(
                [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py"), "--narratives-dir", str(tmp_dir), "--strict", "--no-write-report"],
                capture_output=True, text=True, check=False,
            )
            self.assertNotEqual(proc_l2.returncode, 0, "Inverted requiresLogin->免登录 unexpectedly passed L2 --strict!")
            out_l2 = json.loads(proc_l2.stdout)
            self.assertFalse(out_l2["passed"])
            self.assertLess(out_l2["fourLayerPermissions"]["combined30"]["pageAccuracy"], 0.5)


if __name__ == "__main__":
    unittest.main(verbosity=2)
