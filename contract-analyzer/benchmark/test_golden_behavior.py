"""Regression checks for the Golden-100 L2 behavior scorer."""

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
from evaluate_golden_behavior import behavior_report, evaluate_case, narrative_condition


class GoldenBehaviorTest(unittest.TestCase):
    def setUp(self):
        file = "GroupService.java"
        self.endpoint = {"goldenId": "G-001", "routeId": "example", "service": "xhy-declare-service",
                         "split": "main", "targetHint": {"declaredPath": "/groups/leader"}}
        self.guard = {"expression": "isLeader", "outcome": True, "evidence": f"{file}#L11",
                      "keyGuardToken": "isLeader"}
        self.effects = {
            "member": {"kind": "read", "target": "group_user", "call": "memberDao.getById",
                       "evidence": [f"{file}#L10"]},
            "leader": {"kind": "read", "target": "group_user", "call": "memberDao.getLeader",
                       "evidence": [f"{file}#L12"]},
            "save": {"kind": "write", "target": "group_user", "call": "memberDao.updateById",
                     "evidence": [f"{file}#L14"]},
        }
        self.case = {"effects": self.effects, "assertions": [
            {"type": "condition", "effect": "leader", "isConditional": True, "guard": self.guard},
            {"type": "order", "before": "member", "after": "save"},
            {"type": "order", "before": "leader", "after": "save", "when": self.guard},
        ]}
        branch = {"expression": "isLeader", "outcome": True, "evidence": [1]}
        self.contract = {
            "evidence": [{"file": file, "startLine": ln, "endLine": ln} for ln in (10, 11, 12, 14)],
            "behavior": [
                {"kind": "read", "target": "group_user", "operation": "memberDao.getById(id)",
                 "evidence": [0], "execution": "sync", "guards": [], "mustFollow": [], "conditionalFollow": []},
                {"kind": "read", "target": "group_user", "operation": "memberDao.getLeader(id)",
                 "evidence": [2], "execution": "sync", "guards": [dict(branch)],
                 "mustFollow": [0], "conditionalFollow": []},
                {"kind": "write", "target": "group_user", "operation": "memberDao.updateById(row)",
                 "evidence": [3], "execution": "sync", "guards": [], "mustFollow": [0],
                 "conditionalFollow": [{"effect": 1, "guards": [dict(branch)]}]},
            ],
            "diagnostics": [{"code": "EFFECT_FLOW_PARTIAL"}],
        }
        self.narrative = {"steps": [
            {"order": 1, "condition": "无条件", "action": "查询成员 memberDao.getById", "evidence": [f"{file}#L10"]},
            {"order": 2, "condition": "仅在 if (isLeader) 分支触发", "action": "查询组长 memberDao.getLeader",
             "evidence": [f"{file}#L11-L12"]},
            {"order": 3, "condition": "完成前置检查后", "action": "更新成员 memberDao.updateById",
             "evidence": [f"{file}#L14"]},
        ]}

    def evaluate(self, layer):
        rows = evaluate_case(self.endpoint, self.case, self.contract, self.narrative)
        return [row[layer]["status"] for row in rows]

    def test_supports_required_and_scoped_predecessors(self):
        self.assertEqual(self.evaluate("static"), ["correct"] * 3)
        self.assertEqual(self.evaluate("narrative"), ["correct"] * 3)

    def test_static_wrong_guard(self):
        self.contract["behavior"][1]["guards"][0]["outcome"] = False
        self.assertEqual(self.evaluate("static")[0], "incorrect")

    def test_static_reversed_order(self):
        member, leader, save = self.contract["behavior"]
        save["mustFollow"] = []
        leader["mustFollow"] = []
        member["mustFollow"] = [2]
        self.assertEqual(self.evaluate("static"), ["correct", "incorrect", "correct"])

    def test_static_scope_and_missing_proof(self):
        _, leader, save = self.contract["behavior"]
        leader["guards"][0]["appliesWhen"] = [{"expression": "isLeader", "outcome": True, "evidence": [1]}]
        save["mustFollow"].append(1)
        save["conditionalFollow"].clear()
        self.assertEqual(self.evaluate("static"), ["unproven", "correct", "incorrect"])

    def test_narrative_wrong_condition_and_order(self):
        steps = self.narrative["steps"]
        steps[1]["condition"] = "无条件执行"
        steps[2]["order"] = 1
        steps[0]["order"] = 3
        self.assertEqual(self.evaluate("narrative"), ["incorrect", "incorrect", "incorrect"])

    def test_inline_sequence_uses_the_stated_order(self):
        merged = {"order": 1, "condition": "进入服务方法", "evidence": ["GroupService.java#L10-L14"]}
        self.narrative["steps"] = [merged]
        merged["action"] = "先调用 memberDao.getById 查询成员再调用 memberDao.updateById 更新成员"
        self.assertEqual(self.evaluate("narrative")[1], "correct")
        merged["action"] = "调用 memberDao.updateById 更新成员，然后调用 memberDao.getById 查询成员"
        self.assertEqual(self.evaluate("narrative")[1], "incorrect")
        merged["action"] = "调用 memberDao.getById 查询成员，并调用 memberDao.updateById 更新成员"
        self.assertEqual(self.evaluate("narrative")[1], "unresolved")

    def test_joined_condition_is_scored_for_its_own_effect(self):
        step = {"condition": "isLeader 为 true 时触发 getById；isLeader 为 false 时触发 getLeader"}
        self.assertEqual(narrative_condition(step, self.guard, 0, self.effects["leader"])["status"], "incorrect")
        step["condition"] = "isLeader 为 false 时触发 getById；isLeader 为 true 时触发 getLeader"
        self.assertEqual(narrative_condition(step, self.guard, 0, self.effects["leader"])["status"], "correct")

    def test_comparison_complement_and_inline_guard(self):
        effect = self.effects["save"]
        guard = {"expression": "formField.getId() == null", "outcome": False}
        step = {"condition": "formField.getId() != null（修改字段分支）"}
        self.assertEqual(narrative_condition(step, guard, 0, effect)["status"], "correct")
        step = {"condition": "按分支执行", "action": "若 formField.getId() == null 则新建；若 formField.getId() != null 则调用 memberDao.updateById"}
        self.assertEqual(narrative_condition(step, guard, 0, effect)["status"], "correct")
        step["action"] = "若 formField.getId() != null 则新建；若 formField.getId() == null 则调用 memberDao.updateById"
        self.assertEqual(narrative_condition(step, guard, 0, effect)["status"], "incorrect")

    def test_missing_narrative_keeps_the_full_denominator(self):
        rows = evaluate_case(self.endpoint, self.case, self.contract, None)
        score = behavior_report(rows)["overall"]["narrative"]["overall"]
        self.assertEqual(score["assertions"], 3)
        self.assertEqual(score["missingNarrative"], 3)
        self.assertEqual(score["recall"], 0)
        self.assertIsNone(score["recallWithNarrative"])
        self.assertIsNone(score["precision"])

    def test_evidence_must_point_to_the_same_call(self):
        self.narrative["steps"][1]["evidence"] = ["OtherService.java#L11-L12"]
        self.contract["behavior"][1]["evidence"] = [0]
        self.assertEqual(self.evaluate("narrative")[0], "unresolved")
        self.assertEqual(self.evaluate("static")[0], "unproven")


if __name__ == "__main__":
    unittest.main()
