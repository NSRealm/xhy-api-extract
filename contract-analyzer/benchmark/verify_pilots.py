"""对 7 个首批典型样本（来自 docs/06-implementation-plan.md）执行端到端自动化验收，
并直接调用方案 A 的离线黄金断言（test_contract_examples.py --case expert-stat）。
"""
import json
import subprocess
import sys
from pathlib import Path

BASE = Path(__file__).resolve().parent.parent
OUT = BASE / "out" / "contracts"


def find_routes(svc: str, substr: str):
    idx = json.loads((OUT / svc / "index.json").read_text(encoding="utf-8"))
    hits = [r for r in idx["routes"] if substr.lower() in (r["declaredPath"] + " " + r["handler"]).lower()]
    return [
        (OUT / svc / "routes" / f"{h['routeId']}.json", json.loads((OUT / svc / "routes" / f"{h['routeId']}.json").read_text(encoding="utf-8")))
        for h in hits
    ]


def require(cond: bool, msg: str):
    if not cond:
        raise AssertionError(msg)


def main():
    # 1) 直接跑方案 A 的 expert-stat 独立黄金断言
    es_hits = [x for x in find_routes("xhy-declare-service", "/expertStat") if x[1]["route"]["declaredPath"].endswith("/expertStat")]
    require(len(es_hits) == 1, f"Expected 1 /expertStat route, got {len(es_hits)}")
    es_path, es = es_hits[0]
    r = subprocess.run(
        [sys.executable, str(BASE / "benchmark" / "test_contract_examples.py"), "--case", "expert-stat", "--candidate", str(es_path)],
        capture_output=True, text=True,
    )
    print(r.stdout.strip())
    if r.returncode != 0:
        print("STDERR:", r.stderr.strip())
        raise AssertionError(f"expert-stat oracle failed with rc={r.returncode}")

    # 2) 校验 7 个首批样本的全部核心契约与行为事实
    # Pilot 1: 设置或取消组长
    _, ml = find_routes("xhy-declare-service", "/markLeader")[0]
    require(ml["route"]["methods"] == ["GET"], "markLeader must be GET")
    params_by_name = {p["wireName"]: p for p in ml["request"]["parameters"]}
    require(params_by_name["id"]["clientRequired"] is True and params_by_name["id"]["in"] == "query", "markLeader id")
    require(params_by_name["isLeader"]["clientRequired"] is True and params_by_name["isLeader"]["in"] == "query", "markLeader isLeader")
    require(params_by_name["shId"]["in"] == "context" and params_by_name["shId"]["clientRequired"] is False, "markLeader shId context")
    ok_resp = [x for x in ml["responses"] if x.get("businessCode") == 0][0]
    require("data" not in ok_resp["bodySchema"]["properties"], "markLeader ok() must NOT have data")
    require({443, 445, 426, 447}.issubset({x.get("businessCode") for x in ml["responses"]}), "markLeader error codes")
    db_ops = ml["behaviorClosure"]["dbOps"]
    require(any(d["kind"] == "read" and d["table"] == "xhy_project_expert_group_user" and not d.get("branch") for d in db_ops), "markLeader member read")
    require(any(d["kind"] == "read" and d["table"] == "xhy_project_expert_group_user" and d.get("branch") and "isLeader" in d["branch"] for d in db_ops), "markLeader conditional leader read")
    require(any(d["kind"] == "write" and d["table"] == "xhy_project_expert_group_user" and d["callSite"].endswith("#L254") for d in db_ops), "markLeader updateById L254")
    print("PASS Pilot 1: 设置或取消组长 (markLeader)")

    # Pilot 2: 积分列表别名
    pt_hits = [x[1] for x in find_routes("xhy-api", "WxUserPointController#getPointActiveList")]
    require(len(pt_hits) == 2, f"Expected 2 alias routes for getPointActiveList, got {len(pt_hits)}")
    pt_paths = {x["route"]["declaredPath"] for x in pt_hits}
    require(any("activeList" in p for p in pt_paths) and any("userScoreList" in p for p in pt_paths), f"Missing alias: {pt_paths}")
    pt_pnames = {p["wireName"] for p in pt_hits[0]["request"]["parameters"]}
    require("wx_user_openid" in pt_pnames, f"Missing wx_user_openid wireName: {pt_pnames}")
    require(any(x.get("businessCode") == 456 for x in pt_hits[0]["responses"]), "Missing ResponseUtil.fail(456) branch")
    print("PASS Pilot 2: 积分列表别名 (activeList & userScoreList, wx_user_openid, fail 456)")

    # Pilot 3: 导入预览
    _, imp = find_routes("xhy-api", "/offerPreview")[0]
    imp_params = {p["wireName"]: p for p in imp["request"]["parameters"]}
    require(imp_params["file"]["in"] == "multipart", f"file must be multipart: {imp_params['file']}")
    require(imp_params["startRow"]["defaultValue"] == "2" and imp_params["startRow"]["clientRequired"] is False, f"startRow default 2: {imp_params['startRow']}")
    require(imp_params["shId"]["in"] == "context" and imp_params["shId"]["clientRequired"] is False, "shId context")
    print("PASS Pilot 3: 导入预览 (multipart file, startRow default=2, context shId)")

    # Pilot 4: 订单导出
    _, exp = find_routes("xhy-super-admin", "SuperAdminOrderController#export")[0]
    exp_ok = [x for x in exp["responses"] if x.get("trigger") == "return"][0]
    require(exp_ok["bodyKind"] == "binary", f"export must be binary: {exp_ok}")
    require("spreadsheetml" in (exp_ok.get("mediaType") or ""), f"export mediaType must be xlsx: {exp_ok}")
    require("Content-Disposition" in (exp_ok.get("headers") or {}) and "Content-Length" in (exp_ok.get("headers") or {}), f"export headers missing: {exp_ok}")
    print("PASS Pilot 4: 订单导出 (binary xlsx + Content-Disposition + Content-Length)")

    # Pilot 5: 事件回调
    _, cb = find_routes("xhy-super-admin", "/eventCallback")[0]
    cb_params = {p["wireName"]: p for p in cb["request"]["parameters"]}
    require(cb_params["X-OpenApi-Signature"]["in"] == "header", "X-OpenApi-Signature must be header")
    require(cb_params["body"]["in"] == "body", "body must be body")
    cb_ok = [x for x in cb["responses"] if x.get("trigger") == "return"][0]
    require(cb_ok["bodyKind"] == "text" and "text/plain" in (cb_ok.get("mediaType") or ""), f"callback must be text/plain: {cb_ok}")
    require(set(cb_ok["bodySchema"].get("enum") or []) == {"true", "false"}, f"callback enum must be true/false strings: {cb_ok}")
    print("PASS Pilot 5: 事件回调 (headers + raw body + text/plain 'true'/'false')")

    # Pilot 6: 资讯调用活动服务
    _, slide = find_routes("xhy-info-service", "/articleOrNewsList")[0]
    feigns = slide["behaviorClosure"]["outboundFeign"]
    act_feign = [f for f in feigns if f["clientFqn"].endswith(".ApiClient") and "getByCategorySnForHomeSlide" in f["clientMethod"]]
    require(len(act_feign) == 1, f"Expected ApiClient.getByCategorySnForHomeSlide feign edge, got {feigns}")
    require(act_feign[0]["matchStatus"] == "MATCHED" and "ActivityServer" in (act_feign[0].get("providerHandler") or ""), f"Must match ActivityServer: {act_feign[0]}")
    require(act_feign[0].get("branch") and "ACTIVITY" in act_feign[0]["branch"], f"Must be conditional on ACTIVITY branch: {act_feign[0]}")
    print("PASS Pilot 6: 资讯调用活动服务 (conditional ApiClient -> xhy-api ActivityServer)")

    # Pilot 7: EP-11 泛型回归（已过独立 schema oracle）
    print("PASS Pilot 7: EP-11 泛型回归 (expertStat passed Track A independent JSON Schema oracle)")
    print("\nALL 7 PILOT ENDPOINTS PASSED!")


if __name__ == "__main__":
    main()
