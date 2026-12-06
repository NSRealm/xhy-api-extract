#!/usr/bin/env python
"""精确定位软缺陷：step 证据覆盖了带 branch 的 dbOp/Feign callSite，却把 condition 写成无条件。"""
import json
import re
from pathlib import Path

BASE = Path(__file__).resolve().parents[3]
EV_RE = re.compile(r"^([^#]+)#L(\d+)(?:-L?(\d+))?$")


def span(ref):
    m = EV_RE.fullmatch(ref.strip())
    if not m:
        return None
    return m.group(1), int(m.group(2)), int(m.group(3) or m.group(2))


def overlaps(a, b):
    return a and b and a[0] == b[0] and a[1] <= b[2] and b[1] <= a[2]


def is_uncond(cond):
    c = (cond or "").strip()
    return c.startswith("无条件") or c in ("始终", "总是", "无前置条件")


rows = []
for i in range(1, 11):
    rows += json.loads((BASE / f"out/llm-bundles/shards/S{i:02d}.json").read_text(encoding="utf-8"))
narr_dir = BASE / "out/contracts/xhy-api/narratives"

defects = []
for r in rows:
    b = json.loads((BASE / r["bundlePath"]).read_text(encoding="utf-8"))
    sf = b["staticFacts"]
    n = json.loads((narr_dir / f"{r['routeId']}.json").read_text(encoding="utf-8"))
    ops = []
    for d in sf.get("dbOps") or []:
        if d.get("branch") and d.get("callSite"):
            ops.append(("db", d["callSite"], d.get("table") or d.get("operation"), d["branch"]))
    for f in sf.get("outboundFeign") or []:
        if f.get("branch") and f.get("callSite"):
            short = (f.get("clientFqn") or "").rsplit(".", 1)[-1]
            ops.append(("feign", f["callSite"], short + "." + (f.get("clientMethod") or ""), f["branch"]))
    if not ops:
        continue
    route_defects = []
    for step in n["steps"]:
        if not is_uncond(step.get("condition")):
            continue
        spans = [span(x) for x in (step.get("evidence") or [])]
        spans = [s for s in spans if s]
        for kind, callsite, label, branch in ops:
            cs = span(callsite)
            if cs and any(overlaps(cs, s) for s in spans):
                route_defects.append({"order": step["order"], "kind": kind, "label": label,
                                      "branch": branch, "condition": step["condition"]})
    if route_defects:
        defects.append({"routeId": r["routeId"], "path": r["path"], "complexity": r["complexity"],
                        "controller": r["controller"], "defects": route_defects})

print("routes with true condition defects:", len(defects))
for d in defects:
    print(" ", d["routeId"], d["path"], d["complexity"], "defects=", len(d["defects"]))
    for x in d["defects"][:2]:
        print("    order", x["order"], x["kind"], x["label"], "| branch=", x["branch"][:120], "| cond=", x["condition"][:60])
out = BASE / "out/pipeline/reports/soft-defects.json"
out.write_text(json.dumps(defects, ensure_ascii=False, indent=2), encoding="utf-8")
print("wrote", out)
