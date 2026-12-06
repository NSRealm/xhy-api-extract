"""Phase 0 exit-gate unit tests for console-main frontend-analyzer."""
import json
from pathlib import Path
import re
import sys
import unittest

FRONTEND_ROOT = Path(__file__).resolve().parents[2]
WORKSPACE_ROOT = FRONTEND_ROOT.parent
CONSOLE_ROOT = WORKSPACE_ROOT / "console-main" / "console"
OUT_IR = FRONTEND_ROOT / "out" / "ir"
DOCS_DIR = FRONTEND_ROOT / "docs"
RULES_DIR = FRONTEND_ROOT / "rules"

EVIDENCE_RE = re.compile(r"^([^#]+)#L(\d+)(?:-L?(\d+))?$")


def load_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def assert_evidence_valid(tc: unittest.TestCase, span: str) -> None:
    m = EVIDENCE_RE.match(span)
    tc.assertIsNotNone(m, f"Invalid evidence format: {span}")
    rel_file, start_s, end_s = m.group(1), m.group(2), m.group(3)
    target = CONSOLE_ROOT / rel_file
    tc.assertTrue(target.is_file(), f"Evidence file not found: {rel_file} (from {span})")
    total_lines = len(target.read_text(encoding="utf-8", errors="replace").splitlines())
    start = int(start_s)
    end = int(end_s) if end_s else start
    tc.assertGreaterEqual(start, 1, f"Start line < 1: {span}")
    tc.assertLessEqual(start, end, f"Start > end: {span}")
    tc.assertLessEqual(end, total_lines, f"End line {end} > {total_lines} in {rel_file}")


class Phase0ExitGateTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.smoke = load_json(OUT_IR / "phase0-smoke.json")
        cls.router = load_json(OUT_IR / "router.json")
        cls.api = load_json(OUT_IR / "api-modules.json")

    def test_01_full_repo_vue27_zero_parse_errors(self):
        self.assertEqual(self.smoke["compilerSfcVersion"], "2.7.16")
        counts = self.smoke["counts"]
        self.assertEqual(counts["vueFiles"], 847)
        self.assertEqual(counts["jsFiles"], 184)
        self.assertEqual(counts["parseErrors"], 0, f"Unexpected parse errors: {self.smoke['errors'][:5]}")
        self.assertEqual(counts["scriptSetupBlocks"], 1)

    def test_02_router_extraction_and_redirects(self):
        counts = self.router["counts"]
        self.assertEqual(counts["unresolvedPageComponents"], 0)
        self.assertEqual(len(self.router["warnings"]), 0)
        self.assertGreaterEqual(counts["redirect"], 10)
        self.assertIn("/printf", self.router["permissionFacts"]["unregisteredWhiteList"])

        by_path = {}
        for r in self.router["routes"]:
            by_path.setdefault(r["fullPath"], []).append(r)

        # Pure redirect in activitySet pilot domain
        self.assertIn("/activitySet/defaultSignForm", by_path)
        dsf = by_path["/activitySet/defaultSignForm"][0]
        self.assertEqual(dsf["routeKind"], "redirect")
        self.assertIsNone(dsf["componentFile"])
        self.assertEqual(dsf["redirectTarget"], "/activitySet/activitySettingTemplateList")

        # legacyCommonPaths spread expansion
        for legacy in ("/commfunc/NewsEvents", "/commfunc/MemberList", "/commfunc/memberOfferList", "/commfunc/ChamberActivity"):
            self.assertIn(legacy, by_path)
            self.assertEqual(by_path[legacy][0]["routeKind"], "redirect")

        # Registered whiteList entries (/subFormList & /certAutoForNode)
        self.assertIn("/subFormList", by_path)
        self.assertTrue(by_path["/subFormList"][0]["isWhiteList"])
        self.assertIn("/form/subFormList", by_path)
        self.assertIn("/certAutoForNode", by_path)
        self.assertTrue(by_path["/certAutoForNode"][0]["isWhiteList"])
        self.assertEqual(by_path["/certAutoForNode"][0]["componentFile"], "src/views/cert/certAutoForNode.vue")

    def test_03_api_modules_resolution_and_managed_bases(self):
        counts = self.api["counts"]
        self.assertEqual(counts["apiFiles"], 86)
        self.assertEqual(counts["parseErrors"], 0)
        self.assertGreaterEqual(counts["httpCallResolutionRate"], 0.99)

        by_ref = {e["apiExportRef"]: e for e in self.api["exports"]}

        # 4 inner_root_url requestConfig.baseURL overrides
        inner_refs = [
            ("src/api/cert.js#genCertQrCodeByInnerUrl", "/admin/cert/genCertQrCode"),
            ("src/api/cert.js#certDetailByInnerUrl", "/admin/cert/certDetail"),
            ("src/api/cert.js#getCertLevelPagesByInnerUrl", "/admin/cert/getCertLevelPages"),
            ("src/api/user.js#getMemberCertMinaCodeByInnerUrl", "/admin/cert/genCertQrCode"),
        ]
        for ref, expected_path in inner_refs:
            self.assertIn(ref, by_ref)
            call = by_ref[ref]["httpCalls"][0]
            self.assertEqual(call["effectiveRequest"]["baseUrlSource"], "config_inner_root_url")
            self.assertEqual(call["effectiveRequest"]["resolvedBasePrefix"], "/admin")
            self.assertIn("baseURL", call["effectiveRequest"]["requestConfigOverrides"])
            self.assertEqual(call["normalizedPath"], expected_path)

        # VUE_APP_QR_URL managed base (Login.vue static & template paths)
        ticket = by_ref["src/api/login.js#getQrV2Ticket"]["httpCalls"][0]
        self.assertEqual(ticket["effectiveRequest"]["httpMethod"], "POST")
        self.assertEqual(ticket["effectiveRequest"]["baseUrlSource"], "env_qr_url")
        self.assertEqual(ticket["normalizedPath"], "/qr/v2/ticket")
        self.assertEqual(ticket["urlDynamicKind"], "static")

        status = by_ref["src/api/login.js#qrV2Status"]["httpCalls"][0]
        self.assertEqual(status["effectiveRequest"]["httpMethod"], "POST")
        self.assertEqual(status["effectiveRequest"]["baseUrlSource"], "env_qr_url")
        self.assertEqual(status["normalizedPath"], "/qr/v2/status/{*}")
        self.assertEqual(status["urlDynamicKind"], "path_template")

        # activityDetail VO postTransformFn & agendaMove suffix concat
        detail = by_ref["src/api/activity.js#activityDetail"]["httpCalls"][0]
        self.assertEqual(detail["normalizedPath"], "/admin/activity/{*}/detailV3")
        self.assertEqual(detail["postTransformFn"], "flattenActivityDetailVo")

        move = by_ref["src/api/activity.js#agendaMove"]["httpCalls"][0]
        self.assertEqual(move["urlDynamicKind"], "suffix_concat")
        self.assertEqual(move["normalizedPath"], "/admin/activity/agenda_move{*}")

    def test_04_rules_evidence_spans_exist(self):
        cc = load_json(RULES_DIR / "frontend-crosscutting-rules.json")
        self.assertGreaterEqual(len(cc["rules"]), 8)
        for rule in cc["rules"]:
            for span in rule["evidence"]:
                assert_evidence_valid(self, span)

        tf = load_json(RULES_DIR / "response-transform-mappings.json")
        self.assertGreaterEqual(len(tf["transforms"]), 1)
        for t in tf["transforms"]:
            for span in t["evidence"]:
                assert_evidence_valid(self, span)
            for m in t["explicitFieldMappings"]:
                for span in m["evidence"]:
                    assert_evidence_valid(self, span)

    def test_05_offline_jschon_schemas_compile(self):
        sys.path.insert(0, str(WORKSPACE_ROOT / "contract-analyzer" / "scripts"))
        from offline_schema import offline_validator, read_json

        with offline_validator() as compile_schema:
            for schema_path in sorted(DOCS_DIR.glob("*.schema.json")):
                v = compile_schema(read_json(schema_path))
                self.assertFalse(v({}).valid, f"{schema_path.name} unexpectedly accepted empty object")


if __name__ == "__main__":
    unittest.main(verbosity=2)
