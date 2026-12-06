"""Regression tests for hardened verify_narratives.py (JSON Schema, sideEffects coverage, global evidence, --shard)."""

import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

BASE = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(BASE / "scripts"))
from verify_narratives import verify_one


def make_valid_narrative(**overrides):
    base = {
        "summary": "测试接口行为说明。",
        "steps": [
            {
                "order": 1,
                "condition": "无条件（前置校验通过后执行）",
                "action": "调用 mapper.insert 更新表 xhy_member 并调用 ActivityClient.send",
                "targets": ["xhy_member", "ActivityClient#send"],
                "outcome": "返回 HTTP 200、业务码 0",
                "evidence": ["SampleService.java#L10-L20"],
            }
        ],
        "sideEffects": [
            {
                "kind": "db_write",
                "target": "xhy_member",
                "detail": "写入 xhy_member",
                "evidence": ["SampleService.java#L15"],
            },
            {
                "kind": "outbound_feign",
                "target": "ActivityClient.send (/server/activity/send)",
                "detail": "调用活动服务",
                "evidence": ["SampleService.java#L18"],
            },
        ],
        "edgeCasesAndErrors": [
            {
                "condition": "缺少必填参数",
                "result": "返回 HTTP 200、业务码 443",
                "evidence": [
                    "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76",
                    "xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85",
                ],
            }
        ],
        "uncertainties": [],
    }
    base.update(overrides)
    return base


def make_contract():
    return {
        "handler": {"file": "SampleService.java"},
        "behaviorClosure": {
            "closureFiles": ["SampleService.java"],
            "tablesWritten": ["xhy_member"],
            "outboundFeign": [
                {
                    "clientFqn": "com.shy.feign.ActivityClient",
                    "clientMethod": "send(java.lang.Long)",
                    "targetApp": "xhy-activity",
                    "path": "/server/activity/send",
                    "callSite": "SampleService.java#L18",
                }
            ],
            "dbOps": [],
        },
    }


class VerifyNarrativesHardeningTest(unittest.TestCase):
    def test_valid_narrative_with_global_rule_evidence_passes_cleanly(self):
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, warns = verify_one(make_contract(), make_valid_narrative())
        self.assertEqual(errs, [])
        self.assertEqual(warns, [])

    def test_cleared_side_effects_and_stripped_step_fields_fail(self):
        n = make_valid_narrative(sideEffects=[])
        n["steps"][0].pop("order")
        n["steps"][0].pop("condition")
        n["steps"][0].pop("outcome")
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        joined = "\n".join(errs)
        self.assertIn("Schema 校验失败", joined)
        self.assertIn("sideEffects 遗漏静态已证实的写库表（须在 db_write 类条目中完整提及表名）: xhy_member", joined)
        self.assertIn("sideEffects 遗漏静态已证实的 Feign 跨服务调用（须在同条 outbound_feign 条目中写明客户端短名+方法名或完整路径）: ActivityClient.send", joined)

    def test_leaked_handler_key_rejected_by_additional_properties(self):
        n = make_valid_narrative(handlerKey="xhy-api::0203a046185fb67d")
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        self.assertTrue(any("Schema 校验失败" in e for e in errs), errs)

    def test_non_sequential_step_order_rejected(self):
        n = make_valid_narrative()
        n["steps"][0]["order"] = 2
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        self.assertTrue(any("steps.order 必须从 1 连续编号" in e for e in errs), errs)

    def test_written_table_mentioned_only_in_steps_still_fails_side_effects_check(self):
        n = make_valid_narrative(sideEffects=[
            {
                "kind": "outbound_feign",
                "target": "ActivityClient.send (/server/activity/send)",
                "detail": "调用活动服务",
                "evidence": ["SampleService.java#L18"],
            }
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        self.assertTrue(any("sideEffects 遗漏静态已证实的写库表" in e and "xhy_member" in e for e in errs), errs)

    def test_wrong_side_effect_kind_such_as_redis_fails_db_write_and_feign_checks(self):
        n = make_valid_narrative()
        for item in n["sideEffects"]:
            item["kind"] = "redis"
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        joined = "\n".join(errs)
        self.assertIn("sideEffects 遗漏静态已证实的写库表", joined)
        self.assertIn("xhy_member", joined)
        self.assertIn("sideEffects 遗漏静态已证实的 Feign 跨服务调用", joined)
        self.assertIn("ActivityClient.send", joined)

    def test_db_read_kind_cannot_satisfy_tables_written_check(self):
        n = make_valid_narrative()
        n["sideEffects"][0]["kind"] = "db_read"
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        self.assertTrue(any("sideEffects 遗漏静态已证实的写库表" in e and "xhy_member" in e for e in errs), errs)

    def test_prefix_table_name_cannot_mask_missing_exact_table(self):
        contract = make_contract()
        contract["behaviorClosure"]["tablesWritten"] = ["xhy_practitioner", "xhy_practitioner_apply"]
        contract["behaviorClosure"]["outboundFeign"] = []
        n = make_valid_narrative(sideEffects=[
            {
                "kind": "db_write",
                "target": "xhy_practitioner_apply",
                "detail": "写入 xhy_practitioner_apply",
                "evidence": ["SampleService.java#L15"],
            }
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(contract, n)
        self.assertTrue(any("xhy_practitioner" in e and "xhy_practitioner_apply" not in e for e in errs), errs)

    def test_same_feign_client_other_method_or_prefix_path_cannot_mask_missing_call(self):
        contract = make_contract()
        contract["behaviorClosure"]["tablesWritten"] = []
        contract["behaviorClosure"]["outboundFeign"] = [
            {
                "clientFqn": "com.shy.feign.UserClient",
                "clientMethod": "findById(java.lang.Long)",
                "targetApp": "xhy-api",
                "path": "/server/user/get",
                "callSite": "SampleService.java#L18",
            },
            {
                "clientFqn": "com.shy.feign.UserClient",
                "clientMethod": "findByMobiles(java.util.List)",
                "targetApp": "xhy-api",
                "path": "/server/user/getList",
                "callSite": "SampleService.java#L19",
            },
        ]
        # Only findByMobiles (/server/user/getList) is listed; findById (/server/user/get) is omitted
        n = make_valid_narrative(sideEffects=[
            {
                "kind": "outbound_feign",
                "target": "UserClient.findByMobiles (/server/user/getList)",
                "detail": "按手机号批量查询用户",
                "evidence": ["SampleService.java#L19"],
            }
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(contract, n)
        self.assertTrue(any("UserClient.findById" in e for e in errs), errs)

        # Cross-item splicing: item 1 has UserClient, item 2 has OtherClient.findById -> must STILL fail
        n_splice = make_valid_narrative(sideEffects=[
            {
                "kind": "outbound_feign",
                "target": "UserClient.findByMobiles (/server/user/getList)",
                "detail": "批量查用户",
                "evidence": ["SampleService.java#L19"],
            },
            {
                "kind": "outbound_feign",
                "target": "OtherClient.findById (/server/other/findById)",
                "detail": "查询其他服务",
                "evidence": ["SampleService.java#L18"],
            },
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs2, _ = verify_one(contract, n_splice)
        self.assertTrue(any("UserClient.findById" in e for e in errs2), errs2)

    def test_bind_exception_mapped_to_445_is_rejected(self):
        # 1) Pure BindException -> 445 rejected
        n = make_valid_narrative(edgeCasesAndErrors=[
            {
                "condition": "@Validated 表单绑定失败（BindException）",
                "result": "返回 HTTP 200、业务码 445",
                "evidence": [
                    "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97",
                ],
            }
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        self.assertTrue(any("异常业务码错误" in e and "445" in e for e in errs), errs)

        # 2) Combined 443 + 445 where BindException is still tied to 445 rejected
        n_mix = make_valid_narrative(edgeCasesAndErrors=[
            {
                "condition": "缺少必填参数（443）或参数类型转换失败（445）",
                "result": "返回 HTTP 200、业务码 443（MissingServletRequestParameterException）或 445（TypeMismatch/BindException）",
                "evidence": [
                    "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L73-L76",
                    "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97",
                ],
            }
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs_mix, _ = verify_one(make_contract(), n_mix)
        self.assertTrue(any("异常业务码错误" in e and "445" in e for e in errs_mix), errs_mix)

        # 3) Correctly tying BindException to 443 while 445 is TypeMismatch is ACCEPTED
        n_ok = make_valid_narrative(edgeCasesAndErrors=[
            {
                "condition": "缺少必填参数或参数类型转换失败",
                "result": "返回 HTTP 200、业务码 443「参数不对」（缺失/BindException）或 445「参数值不对」（类型不匹配）",
                "evidence": [
                    "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66",
                    "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97",
                ],
            }
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs_ok, _ = verify_one(make_contract(), n_ok)
        self.assertEqual(errs_ok, [])

        # 4) Chinese request-body/form/@Validated validation or binding failure mapped to 445 rejected
        for cond, res in (
            ("memberId 类型转换失败或请求体校验失败", "HTTP 200、业务码 445（MethodArgumentTypeMismatchException 统一映射）"),
            ("请求体 InvoiceSaveDto 未通过 @Validated(Valid.Create) 校验或参数类型不匹配", "返回 HTTP 200、业务码 445"),
            ("请求参数类型转换失败或 @Validated 绑定失败", "返回 HTTP 200、业务码 445（参数类型转换或校验失败）"),
        ):
            with self.subTest(cond=cond):
                n_zh = make_valid_narrative(edgeCasesAndErrors=[
                    {
                        "condition": cond,
                        "result": res,
                        "evidence": [
                            "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L95-L97",
                        ],
                    }
                ])
                with patch("verify_narratives.file_line_count", return_value=200):
                    errs_zh, _ = verify_one(make_contract(), n_zh)
                self.assertTrue(any("异常业务码错误" in e and "445" in e for e in errs_zh), errs_zh)

    def test_missing_param_citing_bind_exception_lines_62_66_is_rejected(self):
        n = make_valid_narrative(edgeCasesAndErrors=[
            {
                "condition": "缺少必填查询参数（MissingServletRequestParameterException）",
                "result": "返回 HTTP 200、业务码 443",
                "evidence": [
                    "xhy-common/src/main/java/com/shy/common/config/GlobeExceptionHandler.java#L62-L66",
                    "xhy-common/src/main/java/com/shy/common/util/ResponseUtil.java#L83-L85",
                ],
            }
        ])
        with patch("verify_narratives.file_line_count", return_value=200):
            errs, _ = verify_one(make_contract(), n)
        self.assertTrue(any("异常源码证据错位" in e and "#L73-L76" in e for e in errs), errs)

    def test_semantic_regression_guards_on_key_routes(self):
        cdir = BASE / "out" / "contracts" / "xhy-api"
        # 1) @Validated form route 8f1e2a84dc91284e -> 443 (not 445)
        n_form = json.loads((cdir / "narratives" / "8f1e2a84dc91284e.json").read_text(encoding="utf-8"))
        self.assertTrue(any("443" in e["result"] and "BindException" in (e["condition"] + e["result"]) for e in n_form["edgeCasesAndErrors"]))
        self.assertFalse(any("445" in e["result"] for e in n_form["edgeCasesAndErrors"]))

        # 2) Alipay callback 9078d4afe1c95ba6 -> catch(Exception) returns plain-text 'fail', no 447, and HTTP contract declares text/plain
        c_ali = json.loads((cdir / "routes" / "9078d4afe1c95ba6.json").read_text(encoding="utf-8"))
        n_ali = json.loads((cdir / "narratives" / "9078d4afe1c95ba6.json").read_text(encoding="utf-8"))
        self.assertFalse(any(r.get("trigger") == "exception" and r.get("businessCode") == 447 for r in c_ali["responses"]))
        self.assertEqual(c_ali["responses"][0]["mediaType"], "text/plain")
        self.assertEqual(c_ali["responses"][0]["bodyKind"], "text")
        self.assertEqual(c_ali["responses"][0]["bodySchema"], {"type": "string", "enum": ["success", "fail"]})
        self.assertFalse(any("447" in e["result"] for e in n_ali["edgeCasesAndErrors"]))
        self.assertTrue(all("fail" in e["result"] for e in n_ali["edgeCasesAndErrors"]))
        latest_http = json.loads((BASE / "out" / "http-contracts" / "latest.json").read_text(encoding="utf-8"))
        snap_dir = BASE / "out" / "http-contracts" / "snapshots" / latest_http["snapshot"] / "xhy-api"
        http_idx = json.loads((snap_dir / "index.json").read_text(encoding="utf-8"))
        ali_entry = next(r for r in http_idx["routes"] if r["pathTemplate"] == "/admin/pay/ali/pay-notify")
        ali_http = json.loads((snap_dir / ali_entry["file"]).read_text(encoding="utf-8"))
        ali_ret = next(r for r in ali_http["responses"] if r["trigger"] == "return")
        self.assertEqual(ali_ret["bodyKind"], "text")
        self.assertEqual(ali_ret["mediaType"], "text/plain")
        self.assertEqual(ali_ret["bodySchema"], {"type": "string", "enum": ["success", "fail"]})

        # 3) REQUIRES_NEW cursor allocator 68b3d60d891b3b8b -> propagation recorded & narrative notes non-rollback
        c_rn = json.loads((cdir / "routes" / "68b3d60d891b3b8b.json").read_text(encoding="utf-8"))
        n_rn = json.loads((cdir / "narratives" / "68b3d60d891b3b8b.json").read_text(encoding="utf-8"))
        self.assertTrue(any(t.get("propagation") == "REQUIRES_NEW" for t in c_rn["behaviorClosure"]["transactions"]))
        self.assertIn("REQUIRES_NEW", json.dumps(n_rn, ensure_ascii=False))

        # 4) Fixed null categorySn training routes -> unreachable InfoClient pruned from both closure and sideEffects
        for rid in ("67fd62475fb271b3", "24339e0f74293a56"):
            c_tr = json.loads((cdir / "routes" / f"{rid}.json").read_text(encoding="utf-8"))
            n_tr = json.loads((cdir / "narratives" / f"{rid}.json").read_text(encoding="utf-8"))
            self.assertEqual(c_tr["behaviorClosure"]["outboundFeign"], [])
            self.assertFalse(any(se["kind"] == "outbound_feign" for se in n_tr["sideEffects"]))

        # 5) ON DUPLICATE KEY UPDATE invoice retry routes -> fail_type absent from tablesWritten and sideEffects
        for rid in ("12ca2ecdabd0a032", "46c36d22cc6ea543", "4b6d3d342e52802e", "e79f201a1ed80242"):
            c_inv = json.loads((cdir / "routes" / f"{rid}.json").read_text(encoding="utf-8"))
            n_inv = json.loads((cdir / "narratives" / f"{rid}.json").read_text(encoding="utf-8"))
            self.assertNotIn("fail_type", c_inv["behaviorClosure"]["tablesWritten"])
            self.assertFalse(any(se["target"] == "fail_type" for se in n_inv["sideEffects"]))

    def test_canary_bundles_never_cite_other_service_registration_files(self):
        import prepare_llm_slices as bundler
        cdir = BASE / "out" / "llm-bundles" / "canary-l2-30"
        manifest = json.loads((cdir / "manifest.json").read_text(encoding="utf-8"))
        svcs = set(bundler.SERVICES)
        self.assertEqual(len(manifest), 30)
        for item in manifest:
            svc = item["service"]
            bundle = json.loads((BASE / item["bundlePath"]).read_text(encoding="utf-8"))
            for cc in bundle.get("keyCrosscutting") or []:
                for ev in cc.get("evidence") or []:
                    top = ev.split("/", 1)[0]
                    self.assertFalse(
                        top in svcs and top != svc,
                        f"{svc}/{item['routeId']} rule {cc['ruleId']} leaked other-service evidence: {ev}",
                    )
        # Spot-check xhy-declare-service 4a9f24b89e9c19ce cites its own WebMvcConfig.java#L36
        decl = json.loads((cdir / "xhy-declare-service" / "4a9f24b89e9c19ce.json").read_text(encoding="utf-8"))
        sig_rule = next(c for c in decl["keyCrosscutting"] if c["ruleId"] == "sign.request-signature")
        self.assertIn(
            "xhy-declare-service/src/main/java/com/declare/config/web/WebMvcConfig.java#L36",
            sig_rule["evidence"],
        )

    def test_cli_shard_missing_and_exact_extra_detection(self):
        # Use two real verified xhy-api narratives from out/contracts
        rid_ok = "0345ad1e7d285d10"
        rid_extra = "0203a046185fb67d"
        src_ok = BASE / "out" / "contracts" / "xhy-api" / "narratives" / f"{rid_ok}.json"
        src_extra = BASE / "out" / "contracts" / "xhy-api" / "narratives" / f"{rid_extra}.json"
        script = str(BASE / "scripts" / "verify_narratives.py")

        with tempfile.TemporaryDirectory(prefix="xhy-shard-test-") as td:
            tmp = Path(td)
            shard_file = tmp / "shard.json"
            shard_file.write_text(json.dumps([
                {"service": "xhy-api", "routeId": rid_ok},
                {"service": "xhy-api", "routeId": rid_extra},
            ]), encoding="utf-8")

            out_dir = tmp / "out"
            ndir = out_dir / "xhy-api" / "narratives"
            ndir.mkdir(parents=True)
            (ndir / f"{rid_ok}.json").write_text(src_ok.read_text(encoding="utf-8"), encoding="utf-8")

            # 1) Missing one route -> must FAIL under --strict
            res_missing = subprocess.run(
                [sys.executable, script, "--shard", str(shard_file), "--narratives-root", str(out_dir), "--strict", "--quiet"],
                capture_output=True, text=True,
            )
            self.assertNotEqual(res_missing.returncode, 0, res_missing.stdout + res_missing.stderr)
            self.assertIn("missing=1", res_missing.stdout)

            # 2) Add second route -> exact match PASSES
            (ndir / f"{rid_extra}.json").write_text(src_extra.read_text(encoding="utf-8"), encoding="utf-8")
            res_ok = subprocess.run(
                [sys.executable, script, "--shard", str(shard_file), "--exact-shard", "--narratives-root", str(out_dir), "--strict", "--quiet"],
                capture_output=True, text=True,
            )
            self.assertEqual(res_ok.returncode, 0, res_ok.stdout + res_ok.stderr)
            self.assertIn("passed=2 failed=0 missing=0 extra=0", res_ok.stdout)

            # 3) Add an unexpected extra valid route -> --exact-shard must FAIL
            extra_file = next(
                p for p in sorted((BASE / "out" / "contracts" / "xhy-api" / "narratives").glob("*.json"))
                if p.stem not in (rid_ok, rid_extra)
            )
            (ndir / extra_file.name).write_text(extra_file.read_text(encoding="utf-8"), encoding="utf-8")
            res_extra = subprocess.run(
                [sys.executable, script, "--shard", str(shard_file), "--exact-shard", "--narratives-root", str(out_dir), "--strict", "--quiet"],
                capture_output=True, text=True,
            )
            self.assertNotEqual(res_extra.returncode, 0, res_extra.stdout + res_extra.stderr)
            self.assertIn("extra=1", res_extra.stdout)

            # 4) Replace valid extra route with a non-contract bogus routeId JSON -> --exact-shard must STILL FAIL
            (ndir / extra_file.name).unlink()
            (ndir / "deadbeef99999999.json").write_text("{}", encoding="utf-8")
            res_bogus = subprocess.run(
                [sys.executable, script, "--shard", str(shard_file), "--exact-shard", "--narratives-root", str(out_dir), "--strict", "--quiet"],
                capture_output=True, text=True,
            )
            self.assertNotEqual(res_bogus.returncode, 0, res_bogus.stdout + res_bogus.stderr)
            self.assertIn("extra=1", res_bogus.stdout)


if __name__ == "__main__":
    unittest.main()
