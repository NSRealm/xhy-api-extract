"""Regression checks for explicit unconditional claims in behavior narratives."""

import sys
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from verify_narratives import condition_conflicts, verify_one


class NarrativeConditionsTest(unittest.TestCase):
    def setUp(self):
        self.write = {
            "kind": "write",
            "table": "article_page",
            "operation": "pageMapper.updateById(page)",
            "callSite": "PageService.java#L12",
            "xmlEvidence": "PageMapper.xml#L22-L25",
            "branch": "L11 if (enabled)",
        }
        self.feign = {
            "clientFqn": "client.ActivityClient",
            "clientMethod": "send(java.lang.Long)",
            "path": "/server/activity/send",
            "callSite": "PageService.java#L18",
            "branch": "L17 if (isActivity)",
        }
        self.step = {
            "order": 1,
            "evidence": ["PageService.java#L11-L13"],
            "condition": "无条件执行",
            "action": "更新记录",
            "targets": ["article_page"],
            "outcome": "更新 article_page",
        }

    def test_conditional_write_fails_verification(self):
        contract = {"behaviorClosure": {"dbOps": [self.write], "tablesWritten": ["article_page"]}}
        narrative = {
            "summary": "更新页面",
            "steps": [self.step],
            "sideEffects": [{
                "kind": "db_write",
                "target": "article_page",
                "detail": "更新 article_page 记录",
                "evidence": ["PageService.java#L12"],
            }],
            "edgeCasesAndErrors": [],
            "uncertainties": [],
        }
        with patch("verify_narratives.file_line_count", return_value=100):
            errors, warnings = verify_one(contract, narrative)
        self.assertEqual(warnings, [])
        self.assertEqual(len(errors), 1)
        self.assertIn("条件冲突: steps[0].condition", errors[0])
        self.assertIn("article_page 在 PageService.java#L12 受 L11 if (enabled)", errors[0])

    def test_feign_matches_client_method_or_path(self):
        for target in ("client.ActivityClient#send", "activityClient.send", "/server/activity/send"):
            with self.subTest(target=target):
                step = {"evidence": "PageService.java#L16-L19", "condition": "Always executed",
                        "action": "发起远程调用", "targets": [target]}
                errors = condition_conflicts({"outboundFeign": [self.feign]}, [step])
                self.assertEqual(len(errors), 1)
                self.assertIn("ActivityClient.send /server/activity/send", errors[0])

    def test_scoped_condition_is_accepted(self):
        for condition in ("enabled 为 true 时执行", "进入 enabled 分支后无条件执行"):
            with self.subTest(condition=condition):
                self.assertEqual(condition_conflicts({"dbOps": [self.write]},
                                                    [dict(self.step, condition=condition)]), [])

    def test_unrelated_evidence_target_or_read_is_accepted(self):
        for fields in ({"evidence": ["PageService.java#L13"]}, {"targets": ["article_page_backup"]},
                       {"action": "查询记录"}, {"evidence": ["PageService.java#L0-L12"]}):
            with self.subTest(fields=fields):
                self.assertEqual(condition_conflicts({"dbOps": [self.write]}, [dict(self.step, **fields)]), [])

    def test_broad_evidence_cannot_pick_between_writes_to_same_table(self):
        other_write = dict(self.write, callSite="PageService.java#L14", branch="L13 else !(enabled)")
        closure = {"dbOps": [self.write, other_write]}
        broad_step = dict(self.step, evidence=["PageService.java#L11-L14"])
        self.assertEqual(condition_conflicts(closure, [broad_step]), [])
        self.assertEqual(len(condition_conflicts(closure, [self.step])), 1)

    def test_mapper_evidence_fallback_prefers_java_call_site(self):
        xml_step = dict(self.step, evidence=["PageMapper.xml#L22-L25"])
        self.assertEqual(len(condition_conflicts({"dbOps": [self.write]}, [xml_step])), 1)
        other_write = dict(self.write, callSite="PageService.java#L20", branch=None)
        closure = {"dbOps": [self.write, other_write]}
        self.assertEqual(condition_conflicts(closure, [xml_step]), [])
        direct_step = dict(xml_step, evidence=[*xml_step["evidence"], "PageService.java#L12"])
        self.assertEqual(len(condition_conflicts(closure, [direct_step])), 1)

    def test_shared_feign_path_needs_a_specific_call(self):
        other_feign = dict(self.feign, clientFqn="client.OtherClient", callSite="PageService.java#L19", branch=None)
        closure = {"outboundFeign": [self.feign, other_feign]}
        step = dict(self.step, targets=[self.feign["path"]], evidence=["PageService.java#L18-L19"])
        self.assertEqual(condition_conflicts(closure, [step]), [])
        step["action"] = "调用 ActivityClient#send"
        self.assertEqual(len(condition_conflicts(closure, [step])), 1)


if __name__ == "__main__":
    unittest.main()
