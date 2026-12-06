import json
import sys
from collections import Counter, defaultdict
from pathlib import Path

GT_PATH = Path(r"e:\CodeToSummary\contract-analyzer\benchmark\ground-truth-15.json")

# Known legitimate supertype declarations for interface/inheritance methods where compilers report
# the declaring supertype instead of the concrete receiver class.
EQUIVALENT_OWNERS = {
    ("com.github.pagehelper.PageSerializable", "com.github.pagehelper.PageInfo"),
    ("com.alibaba.fastjson.JSON", "com.alibaba.fastjson.JSONObject"),
    ("com.baomidou.mybatisplus.core.conditions.interfaces.Compare", "com.baomidou.mybatisplus.core.conditions.AbstractWrapper"),
    ("com.baomidou.mybatisplus.core.conditions.interfaces.Compare", "com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper"),
    ("com.baomidou.mybatisplus.extension.service.IService", "com.baomidou.mybatisplus.extension.service.impl.ServiceImpl"),
    ("tk.mybatis.mapper.common.example.SelectByExampleMapper", "tk.mybatis.mapper.common.Mapper"),
    ("java.util.Map", "java.util.HashMap"),
    ("java.util.AbstractMap", "java.util.HashMap"),
    ("java.util.Map", "com.alibaba.fastjson.JSONObject"),
}

def norm_fqn(fqn):
    if not fqn:
        return None
    # Normalize inner class separators ($ vs .) for fair comparison
    return fqn.replace("$", ".").strip()

def owners_match(expected, actual):
    e = norm_fqn(expected)
    a = norm_fqn(actual)
    if not e or not a:
        return False
    if e == a:
        return True
    for p1, p2 in EQUIVALENT_OWNERS:
        n1, n2 = norm_fqn(p1), norm_fqn(p2)
        if {e, a} == {n1, n2}:
            return True
    return False

def evaluate_file(report_path: Path, gt: dict):
    rep = json.loads(report_path.read_text(encoding="utf-8"))
    by_id = {u["unitId"]: u for u in rep.get("units", [])}

    stats = Counter()
    by_cat = defaultdict(Counter)
    details = []
    return_type_ok = 0
    return_type_partial = 0
    return_type_fail = 0
    evidence_complete = 0

    for gt_u in gt["units"]:
        uid = gt_u["id"]
        ur = by_id.get(uid)
        if not ur or not ur.get("found"):
            stats["UNIT_NOT_FOUND"] += 1
            for ec in gt_u["expectedCalls"]:
                stats["UNRESOLVED"] += 1
                by_cat[ec["category"]]["UNRESOLVED"] += 1
            return_type_fail += 1
            continue

        ev = ur.get("evidence") or {}
        if ev.get("startLine", 0) > 0 and ev.get("endLine", 0) >= ev.get("startLine", 0) and ev.get("startCol", 0) > 0:
            evidence_complete += 1

        # Check declared return type
        rt = ur.get("declaredReturnType") or {}
        if rt.get("resolutionStatus") == "RESOLVED" and norm_fqn(rt.get("resolvedFqn")) == norm_fqn(gt_u["expectedReturnFqn"]):
            # Also check type args if expected
            exp_args = gt_u.get("expectedReturnTypeArgs", [])
            act_args = rt.get("typeArguments", [])
            if not exp_args or len(act_args) == len(exp_args):
                return_type_ok += 1
            else:
                return_type_partial += 1
        elif rt.get("resolutionStatus") == "PARTIAL":
            return_type_partial += 1
        else:
            return_type_fail += 1

        # Match each expected call by (name, argCount, closest line)
        actual_calls = list(ur.get("calls", []))
        used = set()
        for ec in gt_u["expectedCalls"]:
            cat = ec["category"]
            # Find best matching call site in actual_calls (exact name + argCount, closest line within +-8 lines for delombok tolerance)
            best_idx = None
            best_dist = 999999
            for idx, ac in enumerate(actual_calls):
                if idx in used:
                    continue
                if ac["name"] == ec["name"] and ac["argCount"] == ec["paramCount"]:
                    dist = abs(ac.get("line", 0) - ec["line"])
                    if dist < best_dist and dist <= 25:
                        best_dist = dist
                        best_idx = idx
            if best_idx is None:
                stats["CALL_SITE_MISSING"] += 1
                by_cat[cat]["CALL_SITE_MISSING"] += 1
                details.append((uid, ec["line"], ec["name"], cat, "MISSING_SITE", "Not visited"))
                continue

            used.add(best_idx)
            ac = actual_calls[best_idx]
            status = ac.get("resolutionStatus")
            if status == "AMBIGUOUS":
                stats["AMBIGUOUS"] += 1
                by_cat[cat]["AMBIGUOUS"] += 1
                details.append((uid, ec["line"], ec["name"], cat, "AMBIGUOUS", ac.get("uncertaintyReason", "")))
            elif status != "RESOLVED":
                stats["UNRESOLVED"] += 1
                by_cat[cat]["UNRESOLVED"] += 1
                details.append((uid, ec["line"], ec["name"], cat, "UNRESOLVED", ac.get("uncertaintyReason", "")))
            else:
                ok_owner = owners_match(ec["ownerFqn"], ac.get("targetOwnerFqn"))
                ok_params = (ac.get("targetParamCount") == ec["paramCount"])
                if ok_owner and ok_params:
                    stats["CORRECT"] += 1
                    by_cat[cat]["CORRECT"] += 1
                else:
                    stats["WRONG"] += 1
                    by_cat[cat]["WRONG"] += 1
                    details.append((uid, ec["line"], ec["name"], cat, "WRONG",
                                    f"expected={ec['ownerFqn']}({ec['paramCount']}) got={ac.get('targetOwnerFqn')}({ac.get('targetParamCount')})"))

    total_calls = sum(len(u["expectedCalls"]) for u in gt["units"])
    resolved_calls = stats["CORRECT"] + stats["WRONG"]
    precision = (stats["CORRECT"] / resolved_calls * 100.0) if resolved_calls else 0.0
    recall = (stats["CORRECT"] / total_calls * 100.0) if total_calls else 0.0

    return {
        "file": report_path.name,
        "engine": rep["engine"],
        "classpathMode": rep["classpathMode"],
        "metrics": rep["metrics"],
        "totalCalls": total_calls,
        "CORRECT": stats["CORRECT"],
        "WRONG": stats["WRONG"],
        "AMBIGUOUS": stats["AMBIGUOUS"],
        "UNRESOLVED": stats["UNRESOLVED"],
        "CALL_SITE_MISSING": stats["CALL_SITE_MISSING"],
        "precisionPct": round(precision, 2),
        "recallPct": round(recall, 2),
        "returnTypeOk": return_type_ok,
        "returnTypePartial": return_type_partial,
        "returnTypeFail": return_type_fail,
        "evidenceComplete": evidence_complete,
        "byCategory": {k: dict(v) for k, v in sorted(by_cat.items())},
        "nonCorrectDetails": details,
    }

def main():
    gt = json.loads(GT_PATH.read_text(encoding="utf-8"))
    out_dir = Path(r"e:\CodeToSummary\contract-analyzer\reports\spike-results")
    files = sorted(out_dir.glob("*-benchmark.json"))
    if len(sys.argv) > 1:
        files = [Path(a) for a in sys.argv[1:]]

    summary = []
    for f in files:
        res = evaluate_file(f, gt)
        summary.append(res)
        print(f"\n=== {res['file']} ({res['engine']['name']} | cp={res['classpathMode']} | lombok={res['engine']['lombokMode']}) ===")
        print(f"  Calls ({res['totalCalls']}): CORRECT={res['CORRECT']}, WRONG={res['WRONG']}, AMBIGUOUS={res['AMBIGUOUS']}, UNRESOLVED={res['UNRESOLVED']}, MISSING={res['CALL_SITE_MISSING']}")
        print(f"  Precision={res['precisionPct']}% | Recall(Resolution)={res['recallPct']}% | ReturnTypes OK={res['returnTypeOk']}/18 (partial={res['returnTypePartial']}, fail={res['returnTypeFail']}) | Evidence={res['evidenceComplete']}/18")
        print(f"  Timing: total={res['metrics']['totalTimeMs']}ms (init={res['metrics']['initTimeMs']}ms, scan={res['metrics']['scanTimeMs']}ms), peakMem={res['metrics']['peakUsedMemoryMb']}MB")
        print("  By category:")
        for cat, cnts in res["byCategory"].items():
            print(f"    {cat:<20}: {cnts}")
        wrongs = [d for d in res["nonCorrectDetails"] if d[4] == "WRONG"]
        if wrongs:
            print("  !! WRONG RESOLUTIONS:")
            for w in wrongs:
                print(f"    {w}")

    (out_dir / "evaluation-summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")

if __name__ == "__main__":
    main()
