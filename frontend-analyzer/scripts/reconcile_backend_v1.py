"""W3: Reconcile frontend dependency graph against frozen backend RELEASE-v1.json snapshot.

Strictly read-only on ../console-main/console and ../contract-analyzer.
Outputs:
  - out/ir/reconciled.json
  - out/api-index/frontend-backend-links.json
  - out/api-index/reconciliation.json & reconciliation.md
  - out/consumer-fields/consumer-response-fields.json
  - out/consumer-fields/ui-enum-dictionary.json
"""
import argparse
from collections import defaultdict
import hashlib
import json
from pathlib import Path
import re
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
WORKSPACE_ROOT = FRONTEND_ROOT.parent
CONSOLE_ROOT = WORKSPACE_ROOT / "console-main" / "console"
BACKEND_ROOT = WORKSPACE_ROOT / "contract-analyzer"
OUT_DIR = FRONTEND_ROOT / "out"
OUT_IR = OUT_DIR / "ir"
RULES_DIR = FRONTEND_ROOT / "rules"

CERTAINTY_RANK = {"candidate": 0, "conditional": 1, "confirmed": 2}
AUTO_INJECTED_PARAMS = {"shId", "branchId"}
PATH_PARAM_RE = re.compile(r"\{[^/}]+\}")


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def sha256_file(path: Path) -> str:
    return sha256_bytes(path.read_bytes())


def sha256_matches(path: Path, expected: str) -> tuple[bool, str]:
    raw = path.read_bytes()
    actual = sha256_bytes(raw)
    if actual == expected:
        return True, actual
    if b"\r\n" in raw:
        lf_actual = sha256_bytes(raw.replace(b"\r\n", b"\n"))
        if lf_actual == expected:
            return True, lf_actual
    return False, actual


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def write_json(path: Path, data) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


def compute_frontend_source_hash() -> str:
    h = hashlib.sha256()
    targets = []
    src_dir = CONSOLE_ROOT / "src"
    for p in sorted(src_dir.rglob("*")):
        if p.is_file():
            targets.append(p)
    for extra in ("package-lock.json", ".env.prod"):
        ep = CONSOLE_ROOT / extra
        if ep.is_file():
            targets.append(ep)
    for p in targets:
        rel = p.relative_to(CONSOLE_ROOT).as_posix()
        h.update(rel.encode("utf-8"))
        h.update(b"\0")
        h.update(p.read_bytes())
        h.update(b"\0")
    return f"sha256:{h.hexdigest()}"


def clean_path(p: str) -> str:
    if not p:
        return ""
    p = p.split("?", 1)[0].strip()
    if not p.startswith("/"):
        p = "/" + p
    p = re.sub(r"/{2,}", "/", p)
    if len(p) > 1 and p.endswith("/"):
        p = p[:-1]
    return p


def to_wildcard_template(p: str) -> str:
    return PATH_PARAM_RE.sub("{*}", clean_path(p))


def load_locked_backend_snapshot(verify_deep: bool = False):
    release_path = BACKEND_ROOT / "out" / "RELEASE-v1.json"
    release_info = read_json(release_path)
    release_ver = release_info["release"]
    snapshot_hash = release_info["publicHttpContract"]["snapshot"]

    snap_dir = BACKEND_ROOT / "out" / "http-contracts" / "snapshots" / snapshot_hash
    manifest_path = snap_dir / "manifest.json"
    ok_manifest, actual_manifest_hash = sha256_matches(manifest_path, snapshot_hash)
    if not ok_manifest:
        raise ValueError(f"Backend manifest SHA-256 mismatch: expected {snapshot_hash}, got {actual_manifest_hash}")

    manifest = read_json(manifest_path)
    exact_idx = defaultdict(list)
    template_idx = defaultdict(list)
    route_meta = {}  # routeId -> { service, file_path, methods, pathTemplate, status }
    admin_route_ids = set()

    for svc_name, svc_info in manifest["services"].items():
        idx_path = snap_dir / svc_info["index"]
        ok_idx, actual_idx_hash = sha256_matches(idx_path, svc_info["sha256"])
        if not ok_idx:
            raise ValueError(f"Service index SHA-256 mismatch for {svc_name}: expected {svc_info['sha256']}, got {actual_idx_hash}")
        idx_data = read_json(idx_path)
        svc_dir = idx_path.parent
        for r in idx_data["routes"]:
            rid = r["routeId"]
            rfile = svc_dir / r["file"]
            if verify_deep:
                ok_rf, _ = sha256_matches(rfile, r["sha256"])
                if not ok_rf:
                    raise ValueError(f"Route file SHA-256 mismatch for {svc_name}/{rid}")
            pt = clean_path(r["pathTemplate"])
            wt = to_wildcard_template(pt)
            resolved_pt = None
            if "${" in pt:
                rd = read_json(rfile)
                rp = (rd.get("route") or {}).get("resolvedPath")
                if rp:
                    resolved_pt = clean_path(rp)
            entry = {
                "routeId": rid,
                "service": svc_name,
                "methods": [m.upper() for m in r["methods"]],
                "pathTemplate": pt,
                "resolvedPath": resolved_pt,
                "wildcardTemplate": wt,
                "status": r["status"],
                "filePath": rfile,
            }
            route_meta[rid] = entry
            exact_idx[pt].append(entry)
            template_idx[wt].append(entry)
            if resolved_pt and resolved_pt != pt:
                exact_idx[resolved_pt].append(entry)
                rwt = to_wildcard_template(resolved_pt)
                if rwt != wt:
                    template_idx[rwt].append(entry)
            if pt.startswith("/admin/") or (resolved_pt and resolved_pt.startswith("/admin/")):
                admin_route_ids.add(rid)

    route_detail_cache = {}

    def get_route_detail(rid: str):
        if rid not in route_detail_cache:
            route_detail_cache[rid] = read_json(route_meta[rid]["filePath"])
        return route_detail_cache[rid]

    return {
        "release": release_ver,
        "snapshot": snapshot_hash,
        "routeCount": len(route_meta),
        "exactIdx": exact_idx,
        "templateIdx": template_idx,
        "routeMeta": route_meta,
        "adminRouteIds": admin_route_ids,
        "getRouteDetail": get_route_detail,
    }


def match_single_path(norm_path: str, http_method: str, backend):
    cp = clean_path(norm_path)
    wt = to_wildcard_template(cp)
    hits = []
    mode = None

    if "{*}" not in cp and cp in backend["exactIdx"]:
        hits = backend["exactIdx"][cp]
        mode = "MATCHED_EXACT"
    elif wt in backend["templateIdx"]:
        hits = backend["templateIdx"][wt]
        mode = "MATCHED_TEMPLATE"

    if not hits:
        return None, [], False

    method_hits = [h for h in hits if http_method in h["methods"] or "ANY" in h["methods"] or http_method == "UNKNOWN"]
    if method_hits:
        return mode, method_hits, False
    return mode, hits, True  # method mismatch!


def check_contract_drift(matched_entries, effective_req, request_fields_passed, backend):
    drift_flags = set()
    content_type = effective_req["contentType"]
    has_static_req_fields = len(request_fields_passed) > 0
    passed_set = set(request_fields_passed) | set(effective_req.get("queryFields", [])) | AUTO_INJECTED_PARAMS

    auth_levels = set()

    for entry in matched_entries:
        detail = backend["getRouteDetail"](entry["routeId"])
        req = detail.get("request") or {}
        media_types = [m.lower() for m in (req.get("mediaTypes") or [])]
        raw_inputs = req.get("inputs") or {}
        inputs = list(raw_inputs.values()) if isinstance(raw_inputs, dict) else list(raw_inputs)

        # Content-Type check
        expects_json = any("application/json" in m for m in media_types) or any(isinstance(inp, dict) and inp.get("in") == "body" for inp in inputs)
        if expects_json and content_type == "application/x-www-form-urlencoded":
            drift_flags.add("CONTENT_TYPE_MISMATCH")
        elif (not expects_json) and media_types and any("x-www-form-urlencoded" in m for m in media_types) and content_type == "application/json":
            drift_flags.add("CONTENT_TYPE_MISMATCH")

        # Required param check (only when static object keys were extracted)
        if has_static_req_fields:
            for inp in inputs:
                if isinstance(inp, dict) and inp.get("clientRequired") is True and inp.get("in") in ("query", "formData"):
                    name = inp.get("name")
                    if name and name not in passed_set:
                        drift_flags.add("REQUIRED_PARAM_MISSING")

        # Collect backend auth summary
        sec = detail.get("security") or {}
        auth_state = (sec.get("authentication") or {}).get("state")
        allow_state = (sec.get("allowlist") or {}).get("state")
        if allow_state == "applies":
            auth_levels.add("allowlist")
        elif auth_state in ("applies", "conditional"):
            for rule in (sec.get("authentication") or {}).get("rules") or []:
                src = rule.get("source") or rule.get("requirement")
                if src:
                    auth_levels.add(src)
            if not auth_levels:
                auth_levels.add(f"auth:{auth_state}")
        elif auth_state:
            auth_levels.add(f"auth:{auth_state}")

    return sorted(drift_flags), sorted(auth_levels)


def reconcile_call(call_obj, backend, transform_map):
    api_def = call_obj["apiCallDef"]
    eff = api_def["effectiveRequest"]
    method = eff["httpMethod"]
    norm_path = api_def["normalizedPath"]
    post_tf = api_def.get("postTransformFn")
    guard = call_obj.get("invocationGuard")
    req_fields = call_obj.get("requestFieldsPassed") or []

    status = "UNMATCHED_FRONTEND_ONLY"
    route_ids = []
    services = []
    resolved_variants = []
    drift_flags = set()
    auth_levels = set()
    diagnostics = []

    if eff["baseUrlSource"] == "explicit_absolute_url" or api_def.get("urlDynamicKind") == "external":
        status = "EXTERNAL"
        certainty = "confirmed"
    elif norm_path is None or api_def.get("urlDynamicKind") == "dynamic_unknown":
        status = "UNRESOLVED_DYNAMIC_URL"
        certainty = "candidate"
        diagnostics.append({
            "code": "UNRESOLVED_DYNAMIC_URL",
            "severity": "warning",
            "message": f"无法静态解析动态 URL 表达式：{api_def['rawUrlExpr']}",
            "relatedCallId": call_obj["callId"],
            "evidence": call_obj["evidence"],
        })
    elif api_def.get("urlDynamicKind") == "suffix_concat" and (call_obj.get("expandedVariants") or []):
        matched_any = False
        all_matched_entries = []
        for v in call_obj["expandedVariants"]:
            mode, entries, m_mismatch = match_single_path(v["candidatePath"], method, backend)
            v_rids = [e["routeId"] for e in entries]
            v_svcs = sorted({e["service"] for e in entries})
            v_cert = "conditional" if guard else ("confirmed" if len(v_rids) == 1 else "candidate")
            if m_mismatch:
                drift_flags.add("METHOD_MISMATCH")
            if v_rids:
                matched_any = True
                all_matched_entries.extend(entries)
            resolved_variants.append({
                "variantKey": v["variantKey"],
                "normalizedPath": clean_path(v["candidatePath"]),
                "routeIds": v_rids,
                "services": v_svcs,
                "matchCertainty": v_cert,
            })
        if call_obj.get("suffixPartial"):
            drift_flags.add("DYNAMIC_URL_PARTIAL")
            diagnostics.append({
                "code": "DYNAMIC_URL_PARTIAL",
                "severity": "warning",
                "message": f"后缀拼接 URL 仅部分展开：{api_def['rawUrlExpr']}",
                "relatedCallId": call_obj["callId"],
                "evidence": call_obj["evidence"],
            })
        if matched_any:
            status = "MATCHED_ENUM_EXPANDED"
            route_ids = sorted({e["routeId"] for e in all_matched_entries})
            services = sorted({e["service"] for e in all_matched_entries})
            extra_drifts, auth_lv = check_contract_drift(all_matched_entries, eff, req_fields, backend)
            drift_flags.update(extra_drifts)
            auth_levels.update(auth_lv)
            certainty = "candidate" if call_obj.get("suffixPartial") else ("conditional" if guard else "confirmed")
        else:
            status = "UNMATCHED_FRONTEND_ONLY"
            certainty = "candidate"
    else:
        if api_def.get("urlDynamicKind") == "suffix_concat":
            drift_flags.add("DYNAMIC_URL_PARTIAL")
            diagnostics.append({
                "code": "DYNAMIC_URL_PARTIAL",
                "severity": "warning",
                "message": f"后缀拼接 URL 未能在调用点找到字面量枚举：{api_def['rawUrlExpr']}",
                "relatedCallId": call_obj["callId"],
                "evidence": call_obj["evidence"],
            })
        mode, entries, m_mismatch = match_single_path(norm_path, method, backend)
        if entries:
            status = mode
            route_ids = [e["routeId"] for e in entries]
            services = sorted({e["service"] for e in entries})
            if m_mismatch:
                drift_flags.add("METHOD_MISMATCH")
            if len(route_ids) > 1:
                drift_flags.add("MULTIPLE_BACKEND_CANDIDATES")
            extra_drifts, auth_lv = check_contract_drift(entries, eff, req_fields, backend)
            drift_flags.update(extra_drifts)
            auth_levels.update(auth_lv)
            if len(route_ids) > 1 or "DYNAMIC_URL_PARTIAL" in drift_flags:
                certainty = "candidate"
            elif guard:
                certainty = "conditional"
            else:
                certainty = "confirmed"
        else:
            status = "UNMATCHED_FRONTEND_ONLY"
            certainty = "candidate"

    # Consumer response field traceability (Redline #1: declarative mapping table + direct only)
    consumed_fields = []
    tf_rule = transform_map.get(post_tf) if post_tf else None
    explicit_map = {}
    if tf_rule:
        for m in tf_rule.get("explicitFieldMappings") or []:
            explicit_map[m["viewField"]] = m

    has_untraceable = False
    for acc in call_obj.get("responseFieldsAccessed") or []:
        view_path = acc["accessedPath"]
        top_key = view_path.split(".", 1)[0]
        rest = view_path.split(".", 1)[1] if "." in view_path else ""
        ev_list = [acc["evidence"]]

        if not post_tf:
            consumed_fields.append({
                "rawResponsePath": f"data.{view_path}",
                "viewFieldPath": view_path,
                "transformRef": None,
                "transformCondition": None,
                "traceableToRaw": True,
                "source": "script_access",
                "evidence": ev_list,
            })
        elif tf_rule and top_key in explicit_map:
            raw_base = explicit_map[top_key]["rawResponsePath"]
            raw_full = f"{raw_base}.{rest}" if rest else raw_base
            consumed_fields.append({
                "rawResponsePath": raw_full,
                "viewFieldPath": view_path,
                "transformRef": tf_rule["implRef"],
                "transformCondition": tf_rule["condition"],
                "traceableToRaw": True,
                "source": "script_access",
                "evidence": list(dict.fromkeys(ev_list + explicit_map[top_key]["evidence"])),
            })
        else:
            has_untraceable = True
            consumed_fields.append({
                "rawResponsePath": None,
                "viewFieldPath": view_path,
                "transformRef": tf_rule["implRef"] if tf_rule else post_tf,
                "transformCondition": tf_rule["condition"] if tf_rule else "未纳管的响应后处理转换",
                "traceableToRaw": False,
                "source": "script_access",
                "evidence": ev_list,
            })

    if has_untraceable:
        diagnostics.append({
            "code": "UNTRACEABLE_RESPONSE_TRANSFORM",
            "severity": "info",
            "message": f"部分消费字段经 {post_tf} 展开/重塑，无法唯一追溯原始响应路径，已排除出接口字段覆盖统计",
            "relatedCallId": call_obj["callId"],
            "evidence": call_obj["evidence"],
        })

    reconciled_call = {
        "callId": call_obj["callId"],
        "callStyle": call_obj["callStyle"],
        "apiExportRef": call_obj["apiExportRef"],
        "effectiveRequest": eff,
        "rawUrlExpr": api_def["rawUrlExpr"],
        "normalizedPath": clean_path(norm_path) if norm_path else None,
        "invocationGuard": guard,
        "unwrappedByResFn": bool(call_obj.get("unwrappedByResFn")),
        "cachedByDecorator": bool(call_obj.get("cachedByDecorator")),
        "postTransformFn": post_tf,
        "backendMatch": {
            "status": status,
            "matchCertainty": certainty,
            "routeIds": route_ids,
            "services": services,
            "resolvedVariants": resolved_variants,
            "driftFlags": sorted(drift_flags),
        },
        "invokedFrom": {
            "file": call_obj["sourceFile"],
            "methodOrHook": call_obj["methodOrHook"],
            "triggerLabel": call_obj.get("triggerLabel"),
            "viaFoldedSubComponent": call_obj.get("viaFoldedSubComponent"),
        },
        "requestFieldsPassed": req_fields,
        "responseFieldsConsumed": consumed_fields,
        "evidence": call_obj["evidence"],
    }
    return reconciled_call, sorted(auth_levels), diagnostics


def combine_certainty(c1: str, c2: str) -> str:
    return c1 if CERTAINTY_RANK[c1] <= CERTAINTY_RANK[c2] else c2


def main():
    ap = argparse.ArgumentParser(description="Reconcile console-main IR against locked backend RELEASE-v1.json")
    ap.add_argument("--verify-backend-deep", action="store_true", help="Also verify SHA-256 of all 4,186 route JSON files")
    args = ap.parse_args()

    print("[W3] Verifying locked backend RELEASE-v1.json snapshot...")
    backend = load_locked_backend_snapshot(verify_deep=args.verify_backend_deep)
    print(f"[W3] Backend locked OK: release={backend['release']} snapshot={backend['snapshot'][:12]}... routes={backend['routeCount']}")

    fe_hash = compute_frontend_source_hash()
    source_snapshot = {
        "frontendCommitOrHash": fe_hash,
        "backendRelease": backend["release"],
        "backendSnapshot": backend["snapshot"],
    }

    dg = read_json(OUT_IR / "dependency-graph.json")
    api_ir = read_json(OUT_IR / "api-modules.json")
    js_ir = read_json(OUT_IR / "js-modules.json")
    tf_rules = read_json(RULES_DIR / "response-transform-mappings.json")
    transform_map = {t["transformId"]: t for t in tf_rules.get("transforms") or []}

    reconciled_components = {}
    reconciled_pages = {}
    page_to_backend = defaultdict(list)
    backend_to_frontend = defaultdict(list)
    consumer_fields_by_route = defaultdict(lambda: defaultdict(lambda: {"pages": set(), "evidence": set()}))
    excluded_untraceable_count = 0

    all_call_stats = defaultdict(int)
    drift_records = []
    unmatched_calls = []
    unresolved_calls = []
    external_calls = []
    matched_backend_route_ids = set()

    # 1) Reconcile all shared business components
    for comp_id, comp in dg["sharedComponents"].items():
        rec_calls = []
        comp_diags = []
        diag_seq = 0
        for c in comp["apiCalls"]:
            rc, _auths, diags = reconcile_call(c, backend, transform_map)
            rec_calls.append(rc)
            for d in diags:
                diag_seq += 1
                comp_diags.append({"diagnosticId": f"{comp_id}__d{diag_seq:03d}", **d})
            bm = rc["backendMatch"]
            all_call_stats[bm["status"]] += 1
            if bm["driftFlags"]:
                drift_records.append({"ownerType": "component", "ownerId": comp_id, "callId": rc["callId"], "apiExportRef": rc["apiExportRef"], "normalizedPath": rc["normalizedPath"], "driftFlags": bm["driftFlags"], "routeIds": bm["routeIds"], "evidence": rc["evidence"]})
            if bm["status"] == "UNMATCHED_FRONTEND_ONLY":
                unmatched_calls.append({"ownerType": "component", "ownerId": comp_id, "callId": rc["callId"], "apiExportRef": rc["apiExportRef"], "method": rc["effectiveRequest"]["httpMethod"], "normalizedPath": rc["normalizedPath"], "evidence": rc["evidence"]})
            elif bm["status"] == "UNRESOLVED_DYNAMIC_URL":
                unresolved_calls.append({"ownerType": "component", "ownerId": comp_id, "callId": rc["callId"], "rawUrlExpr": rc["rawUrlExpr"], "evidence": rc["evidence"]})
            elif bm["status"] == "EXTERNAL":
                external_calls.append({"ownerType": "component", "ownerId": comp_id, "callId": rc["callId"], "rawUrlExpr": rc["rawUrlExpr"], "evidence": rc["evidence"]})

            for rid in bm["routeIds"]:
                matched_backend_route_ids.add(rid)
                for cf in rc["responseFieldsConsumed"]:
                    if cf["traceableToRaw"] and cf["rawResponsePath"]:
                        slot = consumer_fields_by_route[rid][cf["rawResponsePath"]]
                        slot["pages"].add(comp_id)
                        slot["evidence"].update(cf["evidence"])
                    else:
                        excluded_untraceable_count += 1

        reconciled_components[comp_id] = {
            **comp,
            "apiCalls": rec_calls,
            "diagnostics": comp_diags,
        }

    # 2) Reconcile all 458 pages + upward-merge shared component edges
    for page_id, pg in dg["pages"].items():
        rec_calls = []
        pg_diags = []
        diag_seq = 0
        pg_auths = set()
        pg_matched_rids = set()

        for c in pg["apiCalls"]:
            rc, auths, diags = reconcile_call(c, backend, transform_map)
            rec_calls.append(rc)
            pg_auths.update(auths)
            for d in diags:
                diag_seq += 1
                pg_diags.append({"diagnosticId": f"{page_id}__d{diag_seq:03d}", **d})
            bm = rc["backendMatch"]
            all_call_stats[bm["status"]] += 1
            if bm["driftFlags"]:
                drift_records.append({"ownerType": "page", "ownerId": page_id, "callId": rc["callId"], "apiExportRef": rc["apiExportRef"], "normalizedPath": rc["normalizedPath"], "driftFlags": bm["driftFlags"], "routeIds": bm["routeIds"], "evidence": rc["evidence"]})
            if bm["status"] == "UNMATCHED_FRONTEND_ONLY":
                unmatched_calls.append({"ownerType": "page", "ownerId": page_id, "callId": rc["callId"], "apiExportRef": rc["apiExportRef"], "method": rc["effectiveRequest"]["httpMethod"], "normalizedPath": rc["normalizedPath"], "evidence": rc["evidence"]})
            elif bm["status"] == "UNRESOLVED_DYNAMIC_URL":
                unresolved_calls.append({"ownerType": "page", "ownerId": page_id, "callId": rc["callId"], "rawUrlExpr": rc["rawUrlExpr"], "evidence": rc["evidence"]})
            elif bm["status"] == "EXTERNAL":
                external_calls.append({"ownerType": "page", "ownerId": page_id, "callId": rc["callId"], "rawUrlExpr": rc["rawUrlExpr"], "evidence": rc["evidence"]})

            traceable_paths = sorted({cf["rawResponsePath"] for cf in rc["responseFieldsConsumed"] if cf["traceableToRaw"] and cf["rawResponsePath"]})
            excluded_untraceable_count += sum(1 for cf in rc["responseFieldsConsumed"] if not (cf["traceableToRaw"] and cf["rawResponsePath"]))

            # Record bidirectional links (variant-aware!)
            if bm["resolvedVariants"]:
                for v in bm["resolvedVariants"]:
                    for rid in v["routeIds"]:
                        matched_backend_route_ids.add(rid)
                        pg_matched_rids.add(rid)
                        page_to_backend[page_id].append({
                            "callId": rc["callId"],
                            "apiExportRef": rc["apiExportRef"],
                            "viaComponent": None,
                            "invocationChain": [page_id],
                            "triggerLabel": rc["invokedFrom"]["triggerLabel"],
                            "invocationGuard": rc["invocationGuard"],
                            "variantKey": v["variantKey"],
                            "backendRouteId": rid,
                            "service": backend["routeMeta"][rid]["service"],
                            "matchStatus": bm["status"],
                            "matchCertainty": v["matchCertainty"],
                        })
                        backend_to_frontend[rid].append({
                            "pageId": page_id,
                            "menuTrail": pg["route"]["menuTrail"],
                            "componentFile": pg["route"]["componentFile"],
                            "callId": rc["callId"],
                            "viaComponent": None,
                            "invocationChain": [page_id],
                            "triggerLabel": rc["invokedFrom"]["triggerLabel"],
                            "invocationGuard": rc["invocationGuard"],
                            "variantKey": v["variantKey"],
                            "matchCertainty": v["matchCertainty"],
                            "requestFieldsPassed": rc["requestFieldsPassed"],
                            "traceableResponsePaths": traceable_paths,
                        })
            else:
                for rid in bm["routeIds"]:
                    matched_backend_route_ids.add(rid)
                    pg_matched_rids.add(rid)
                    page_to_backend[page_id].append({
                        "callId": rc["callId"],
                        "apiExportRef": rc["apiExportRef"],
                        "viaComponent": None,
                        "invocationChain": [page_id],
                        "triggerLabel": rc["invokedFrom"]["triggerLabel"],
                        "invocationGuard": rc["invocationGuard"],
                        "variantKey": None,
                        "backendRouteId": rid,
                        "service": backend["routeMeta"][rid]["service"],
                        "matchStatus": bm["status"],
                        "matchCertainty": bm["matchCertainty"],
                    })
                    backend_to_frontend[rid].append({
                        "pageId": page_id,
                        "menuTrail": pg["route"]["menuTrail"],
                        "componentFile": pg["route"]["componentFile"],
                        "callId": rc["callId"],
                        "viaComponent": None,
                        "invocationChain": [page_id],
                        "triggerLabel": rc["invokedFrom"]["triggerLabel"],
                        "invocationGuard": rc["invocationGuard"],
                        "variantKey": None,
                        "matchCertainty": bm["matchCertainty"],
                        "requestFieldsPassed": rc["requestFieldsPassed"],
                        "traceableResponsePaths": traceable_paths,
                    })
                    for cf in rc["responseFieldsConsumed"]:
                        if cf["traceableToRaw"] and cf["rawResponsePath"]:
                            slot = consumer_fields_by_route[rid][cf["rawResponsePath"]]
                            slot["pages"].add(page_id)
                            slot["evidence"].update(cf["evidence"])

        reconciled_pages[page_id] = {
            **pg,
            "apiCalls": rec_calls,
            "diagnostics": pg_diags,
            "backendAuthRef": {
                "matchedBackendRouteCount": len(pg_matched_rids),
                "authLevelsObserved": sorted(pg_auths),
                "evidence": sorted(pg_matched_rids)[:30],
            },
        }

    # 3) Upward-merge shared component API edges into every referencing pageId (with guard, chain, variant & certainty!)
    for comp_id, comp in reconciled_components.items():
        for ref in comp["referencedByPages"]:
            pid = ref["pageId"]
            pg = reconciled_pages.get(pid)
            if not pg:
                continue
            for rc in comp["apiCalls"]:
                bm = rc["backendMatch"]
                traceable_paths = sorted({cf["rawResponsePath"] for cf in rc["responseFieldsConsumed"] if cf["traceableToRaw"] and cf["rawResponsePath"]})
                if bm["resolvedVariants"]:
                    for v in bm["resolvedVariants"]:
                        eff_cert = combine_certainty(ref["impactCertainty"], v["matchCertainty"])
                        for rid in v["routeIds"]:
                            page_to_backend[pid].append({
                                "callId": rc["callId"],
                                "apiExportRef": rc["apiExportRef"],
                                "viaComponent": comp_id,
                                "invocationChain": ref["invocationChain"],
                                "triggerLabel": ref["triggerHint"] or rc["invokedFrom"]["triggerLabel"],
                                "invocationGuard": rc["invocationGuard"],
                                "variantKey": v["variantKey"],
                                "backendRouteId": rid,
                                "service": backend["routeMeta"][rid]["service"],
                                "matchStatus": bm["status"],
                                "matchCertainty": eff_cert,
                            })
                            backend_to_frontend[rid].append({
                                "pageId": pid,
                                "menuTrail": pg["route"]["menuTrail"],
                                "componentFile": pg["route"]["componentFile"],
                                "callId": rc["callId"],
                                "viaComponent": comp_id,
                                "invocationChain": ref["invocationChain"],
                                "triggerLabel": ref["triggerHint"] or rc["invokedFrom"]["triggerLabel"],
                                "invocationGuard": rc["invocationGuard"],
                                "variantKey": v["variantKey"],
                                "matchCertainty": eff_cert,
                                "requestFieldsPassed": rc["requestFieldsPassed"],
                                "traceableResponsePaths": traceable_paths,
                            })
                else:
                    eff_cert = combine_certainty(ref["impactCertainty"], bm["matchCertainty"])
                    for rid in bm["routeIds"]:
                        page_to_backend[pid].append({
                            "callId": rc["callId"],
                            "apiExportRef": rc["apiExportRef"],
                            "viaComponent": comp_id,
                            "invocationChain": ref["invocationChain"],
                            "triggerLabel": ref["triggerHint"] or rc["invokedFrom"]["triggerLabel"],
                            "invocationGuard": rc["invocationGuard"],
                            "variantKey": None,
                            "backendRouteId": rid,
                            "service": backend["routeMeta"][rid]["service"],
                            "matchStatus": bm["status"],
                            "matchCertainty": eff_cert,
                        })
                        backend_to_frontend[rid].append({
                            "pageId": pid,
                            "menuTrail": pg["route"]["menuTrail"],
                            "componentFile": pg["route"]["componentFile"],
                            "callId": rc["callId"],
                            "viaComponent": comp_id,
                            "invocationChain": ref["invocationChain"],
                            "triggerLabel": ref["triggerHint"] or rc["invokedFrom"]["triggerLabel"],
                            "invocationGuard": rc["invocationGuard"],
                            "variantKey": None,
                            "matchCertainty": eff_cert,
                            "requestFieldsPassed": rc["requestFieldsPassed"],
                            "traceableResponsePaths": traceable_paths,
                        })

    # 4) Dead API exports audit (exported in src/api/*.js with HTTP call, zero references in SFC/JS)
    used_set = set(dg["usedApiExportRefs"])
    dead_api_exports = []
    for exp in api_ir["exports"]:
        if not exp.get("httpCalls"):
            continue
        if exp["apiExportRef"] not in used_set:
            hc = exp["httpCalls"][0]
            dead_api_exports.append({
                "apiExportRef": exp["apiExportRef"],
                "file": exp["file"],
                "exportName": exp["exportName"],
                "method": hc["effectiveRequest"]["httpMethod"],
                "baseUrlSource": hc["effectiveRequest"]["baseUrlSource"],
                "normalizedPath": hc["normalizedPath"],
                "evidence": exp["evidence"],
            })

    # 5) Collect UI inline enum dictionary across all pages, shared components, and constants/*.js
    enum_entries = []
    for pid, pg in reconciled_pages.items():
        for en in pg["uiSemantics"]["inlineEnums"]:
            enum_entries.append({"ownerType": "page", "ownerId": pid, **en})
    for cid, comp in reconciled_components.items():
        for en in comp["uiSemantics"]["inlineEnums"]:
            enum_entries.append({"ownerType": "component", "ownerId": cid, **en})
    for rel, jf in js_ir["files"].items():
        for en in jf.get("staticEnums") or []:
            enum_entries.append({"ownerType": "js_module", "ownerId": rel, **en})

    # 6) Write outputs
    write_json(OUT_IR / "reconciled.json", {
        "schemaVersion": "frontend-reconciled-ir/0.1",
        "sourceSnapshot": source_snapshot,
        "permissionFacts": dg["permissionFacts"],
        "pages": reconciled_pages,
        "sharedComponents": reconciled_components,
    })

    write_json(OUT_DIR / "api-index" / "frontend-backend-links.json", {
        "schemaVersion": "frontend-backend-links/0.1",
        "sourceSnapshot": source_snapshot,
        "counts": {
            "pagesWithBackendLinks": len(page_to_backend),
            "matchedBackendRoutes": len(backend_to_frontend),
            "totalPageToBackendEdges": sum(len(v) for v in page_to_backend.values()),
        },
        "pageToBackend": dict(sorted(page_to_backend.items())),
        "backendToFrontend": dict(sorted(backend_to_frontend.items())),
    })

    uncovered_admin_routes = sorted(backend["adminRouteIds"] - matched_backend_route_ids)
    reconciliation_report = {
        "schemaVersion": "frontend-reconciliation/0.1",
        "sourceSnapshot": source_snapshot,
        "summary": {
            "backendTotalRoutes": backend["routeCount"],
            "backendAdminRoutes": len(backend["adminRouteIds"]),
            "matchedBackendRoutes": len(matched_backend_route_ids),
            "uncoveredBackendAdminRoutes": len(uncovered_admin_routes),
            "callStatusCounts": dict(sorted(all_call_stats.items())),
            "deadApiExportsCount": len(dead_api_exports),
            "driftRecordsCount": len(drift_records),
            "unmatchedCallsCount": len(unmatched_calls),
            "unresolvedDynamicCallsCount": len(unresolved_calls),
            "externalCallsCount": len(external_calls),
        },
        "deadApiExports": dead_api_exports,
        "driftRecords": drift_records,
        "unmatchedFrontendCalls": unmatched_calls,
        "unresolvedDynamicCalls": unresolved_calls,
        "externalCalls": external_calls,
        "uncoveredBackendAdminRouteSample": [
            {"routeId": rid, "service": backend["routeMeta"][rid]["service"], "methods": backend["routeMeta"][rid]["methods"], "pathTemplate": backend["routeMeta"][rid]["pathTemplate"]}
            for rid in uncovered_admin_routes[:100]
        ],
    }
    write_json(OUT_DIR / "api-index" / "reconciliation.json", reconciliation_report)

    # Human-readable reconciliation Markdown
    s = reconciliation_report["summary"]
    md_lines = [
        "# 前后端契约对账与漂移审计报告（Phase 1 确定性基线）",
        "",
        f"- **前端源码指纹**：`{fe_hash}`",
        f"- **后端锁定快照**：`{backend['release']}` / `{backend['snapshot']}`（{backend['routeCount']} 条路由，SHA-256 校验通过）",
        "",
        "## 一、总览统计",
        "",
        "| 指标 | 数值 |",
        "| --- | ---: |",
        f"| 命中后端路由数（去重 `routeId`） | **{s['matchedBackendRoutes']}** / {s['backendTotalRoutes']} |",
        f"| 后端 `/admin/*` 未被 console-main 调用数 | {s['uncoveredBackendAdminRoutes']} / {s['backendAdminRoutes']} |",
        f"| 死 API 封装数（`src/api/*.js` 零引用） | **{s['deadApiExportsCount']}** |",
        f"| 契约漂移告警数（方法/Content-Type/缺参/多候选） | **{s['driftRecordsCount']}** |",
        f"| 前端悬空调用（`UNMATCHED_FRONTEND_ONLY`） | **{s['unmatchedCallsCount']}** |",
        f"| 未解析动态 URL（`UNRESOLVED_DYNAMIC_URL`） | **{s['unresolvedDynamicCallsCount']}** |",
        f"| 外部非受管调用（`EXTERNAL`） | {s['externalCallsCount']} |",
        "",
        "### 按调用对账状态分布",
        "",
        "| 状态 | 调用点数 |",
        "| --- | ---: |",
    ]
    for k, v in s["callStatusCounts"].items():
        md_lines.append(f"| `{k}` | {v} |")
    md_lines.extend([
        "",
        "## 二、死 API 封装样本（前 20 条）",
        "",
        "| 导出引用 | 方法 | 基址来源 | 归一化路径 |",
        "| --- | --- | --- | --- |",
    ])
    for d in dead_api_exports[:20]:
        md_lines.append(f"| `{d['apiExportRef']}` | `{d['method']}` | `{d['baseUrlSource']}` | `{d['normalizedPath']}` |")
    (OUT_DIR / "api-index" / "reconciliation.md").write_text("\n".join(md_lines) + "\n", encoding="utf-8")

    # Consumer response fields (ONLY traceableToRaw == True!)
    cf_out = {}
    for rid, fmap in sorted(consumer_fields_by_route.items()):
        meta = backend["routeMeta"][rid]
        cf_out[rid] = {
            "service": meta["service"],
            "methods": meta["methods"],
            "pathTemplate": meta["pathTemplate"],
            "fields": [
                {
                    "rawResponsePath": rp,
                    "referencedBy": sorted(info["pages"]),
                    "evidence": sorted(info["evidence"])[:10],
                }
                for rp, info in sorted(fmap.items())
            ],
        }
    write_json(OUT_DIR / "consumer-fields" / "consumer-response-fields.json", {
        "schemaVersion": "frontend-consumer-response-fields/0.1",
        "sourceSnapshot": source_snapshot,
        "counts": {
            "backendRoutesWithConsumedFields": len(cf_out),
            "totalDistinctRawFieldPaths": sum(len(v["fields"]) for v in cf_out.values()),
            "excludedUntraceableAccesses": excluded_untraceable_count,
        },
        "byBackendRouteId": cf_out,
    })

    write_json(OUT_DIR / "consumer-fields" / "ui-enum-dictionary.json", {
        "schemaVersion": "frontend-ui-enum-dictionary/0.1",
        "sourceSnapshot": source_snapshot,
        "counts": {"totalEnumGroups": len(enum_entries)},
        "entries": enum_entries,
    })

    print(json.dumps(reconciliation_report["summary"], ensure_ascii=False, indent=2))
    print(f"[W3] Consumer fields: {len(cf_out)} routes, excludedUntraceable={excluded_untraceable_count}, UI enums={len(enum_entries)}")


if __name__ == "__main__":
    main()
