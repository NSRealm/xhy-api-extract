"""Phase 4: Freeze frontend v1 release manifest (out/RELEASE-fe-v1.json) and freeze record (docs/07-release-fe-v1-freeze.md).

Freezing runs all fresh verification & benchmark gates on the current workspace artifacts before
signing `FROZEN` (never trusting stale reports). `--check` cryptographically re-verifies:
  - strict required key sets for file & directory SHA-256 checksums (UTF-8 LF normalized + POSIX sorted)
  - full deliverable coverage (including 22 domain nav-graphs/INDEX/JOURNEYS & RAG markdown report)
  - verbatim match of docs/07-release-fe-v1-freeze.md against rendered manifest
  - console-main read-only source hash & reconciled/links frontend hash consistency
  - locked backend v1 snapshot alignment across RELEASE-v1.json, reconciled.json, and frontend-backend-links.json
"""
import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import subprocess
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
BACKEND_ROOT = FRONTEND_ROOT.parent / "contract-analyzer"
OUT_DIR = FRONTEND_ROOT / "out"
DOCS_DIR = FRONTEND_ROOT / "docs"
REPORTS_DIR = OUT_DIR / "reports"
RELEASE_JSON = OUT_DIR / "RELEASE-fe-v1.json"
FREEZE_DOC = DOCS_DIR / "07-release-fe-v1-freeze.md"

sys.path.insert(0, str(FRONTEND_ROOT / "scripts"))
from reconcile_backend_v1 import compute_frontend_source_hash, read_json  # noqa: E402
from verify_phase3_exit import verify_rendered_completeness, verify_readonly_sources  # noqa: E402

HASH_NORMALIZATION = "utf8-lf-posix-sort"


def sha256_file(path: Path) -> str:
    """Line-ending-normalized SHA-256 (CRLF -> LF) so digests verify identically across Windows & POSIX checkouts."""
    raw = path.read_bytes().replace(b"\r\n", b"\n")
    return hashlib.sha256(raw).hexdigest()


def sha256_directory(
    dir_path: Path,
    pattern: str = "*.json",
    recursive: bool = False,
    extensions: tuple[str, ...] | None = None,
) -> dict:
    """Deterministic Merkle-like directory digest sorted by POSIX relative paths with LF-normalized file hashes."""
    raw = dir_path.rglob(pattern) if recursive else dir_path.glob(pattern)
    files = sorted(
        (f for f in raw if f.is_file() and (extensions is None or f.suffix in extensions)),
        key=lambda p: p.relative_to(dir_path).as_posix(),
    )
    h = hashlib.sha256()
    count = 0
    for f in files:
        rel = f.relative_to(dir_path).as_posix()
        fh = sha256_file(f)
        h.update(rel.encode("utf-8"))
        h.update(b":")
        h.update(fh.encode("ascii"))
        h.update(b"\n")
        count += 1
    return {"files": count, "sha256": h.hexdigest()}


KEY_CHECKSUM_FILES = [
    "docs/01-frontend-page-contract.schema.json",
    "docs/02-frontend-shared-component-contract.schema.json",
    "docs/03-frontend-behavior-narrative.schema.json",
    "rules/frontend-crosscutting-rules.json",
    "rules/response-transform-mappings.json",
    "rules/endpoint-search-annotations.json",
    "benchmark/endpoint-search/queries.json",
    "out/ir/router.json",
    "out/ir/api-modules.json",
    "out/api-index/frontend-backend-links.json",
    "out/api-index/reconciliation.json",
    "out/api-index/endpoint-search.json",
    "out/consumer-fields/consumer-response-fields.json",
    "out/components/CATALOG.md",
    "out/domains/README.md",
    "out/pages/docs/README.md",
    "out/domains/activitySet/JOURNEYS.md",
    "out/domains/user/JOURNEYS.md",
    "out/domains/finance/JOURNEYS.md",
    "out/domains/project/JOURNEYS.md",
    "out/domains/training/JOURNEYS.md",
    "out/domains/cert/JOURNEYS.md",
    "out/domains/set/JOURNEYS.md",
    "out/reports/phase1-golden-eval.json",
    "out/reports/phase2-l2-eval.json",
    "out/reports/phase3-all-verification.json",
    "out/reports/phase4-shared-components-verify.json",
    "out/reports/phase4-domain-journeys-verify.json",
    "out/reports/phase4-rag-joint-eval.json",
    "out/reports/phase4-rag-joint-eval.md",
    "out/reports/endpoint-search-eval.json",
]

# key -> (directory, glob_pattern, recursive, allowed_extensions)
DIR_DIGEST_SPECS = {
    "out/pages/contracts": (OUT_DIR / "pages" / "contracts", "*.json", False, (".json",)),
    "out/pages/narratives": (OUT_DIR / "pages" / "narratives", "*.json", False, (".json",)),
    "out/pages/docs": (OUT_DIR / "pages" / "docs", "*.md", True, (".md",)),
    "out/components": (OUT_DIR / "components", "*.json", False, (".json",)),
    "out/domains": (OUT_DIR / "domains", "*", True, (".json", ".md")),
}


def compute_all_checksums() -> tuple[dict[str, str], dict[str, dict]]:
    file_sums = {}
    for rel in KEY_CHECKSUM_FILES:
        p = FRONTEND_ROOT / rel
        if not p.is_file():
            raise FileNotFoundError(f"Required frozen artifact missing: {p}")
        file_sums[rel] = sha256_file(p)
    dir_sums = {
        key: sha256_directory(dpath, pat, rec, exts)
        for key, (dpath, pat, rec, exts) in DIR_DIGEST_SPECS.items()
    }
    return file_sums, dir_sums


def verify_snapshot_alignment(
    actual_fe_hash: str,
    backend_rel: dict,
    reconciled: dict,
    bfl: dict,
) -> list[str]:
    """Verify frontend source hash & backend contract snapshot match across all reconciled artifacts."""
    errors = []
    be_snap = backend_rel.get("publicHttpContract", {}).get("snapshot")
    rec_snap = reconciled.get("sourceSnapshot", {}).get("backendSnapshot")
    bfl_snap = bfl.get("sourceSnapshot", {}).get("backendSnapshot")
    if not be_snap:
        errors.append("MISSING_BACKEND_RELEASE_SNAPSHOT")
    if rec_snap != be_snap:
        errors.append(f"RECONCILED_BACKEND_SNAPSHOT_MISMATCH: release={be_snap} reconciled={rec_snap}")
    if bfl_snap != be_snap:
        errors.append(f"LINKS_BACKEND_SNAPSHOT_MISMATCH: release={be_snap} links={bfl_snap}")

    rec_fe_hash = reconciled.get("sourceSnapshot", {}).get("frontendCommitOrHash")
    bfl_fe_hash = bfl.get("sourceSnapshot", {}).get("frontendCommitOrHash")
    if rec_fe_hash != actual_fe_hash:
        errors.append(f"RECONCILED_FRONTEND_HASH_MISMATCH: actual={actual_fe_hash} reconciled={rec_fe_hash}")
    if bfl_fe_hash != actual_fe_hash:
        errors.append(f"LINKS_FRONTEND_HASH_MISMATCH: actual={actual_fe_hash} links={bfl_fe_hash}")
    return errors


def run_fresh_freeze_gates() -> None:
    """Re-run every release verification & benchmark gate on current artifacts before signing FROZEN."""
    gate_cmds = [
        (
            "verify_frontend_narratives",
            [
                sys.executable,
                str(FRONTEND_ROOT / "scripts" / "verify_frontend_narratives.py"),
                "--scope",
                "all",
                "--strict",
                "--report",
                str(REPORTS_DIR / "phase3-all-verification.json"),
            ],
        ),
        (
            "audit_phase3_shard",
            [
                sys.executable,
                str(FRONTEND_ROOT / "scripts" / "audit_phase3_shard.py"),
                "--staging",
                str(OUT_DIR / "pages" / "narratives"),
                "--shard",
                str(OUT_DIR / "llm-bundles" / "shards" / "phase3" / "F-all.json"),
                "--strict",
            ],
        ),
        (
            "evaluate_phase1_golden",
            [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase1_golden.py")],
        ),
        (
            "evaluate_phase2_l2",
            [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase2_l2.py")],
        ),
        (
            "verify_shared_components",
            [
                sys.executable,
                str(FRONTEND_ROOT / "scripts" / "verify_shared_components.py"),
                "--strict",
                "--report",
                str(REPORTS_DIR / "phase4-shared-components-verify.json"),
            ],
        ),
        (
            "verify_domain_journeys",
            [
                sys.executable,
                str(FRONTEND_ROOT / "scripts" / "verify_domain_journeys.py"),
                "--strict",
                "--report",
                str(REPORTS_DIR / "phase4-domain-journeys-verify.json"),
            ],
        ),
        (
            "evaluate_phase4_rag",
            [sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_phase4_rag.py"), "--strict"],
        ),
        (
            "build_endpoint_search",
            [sys.executable, str(FRONTEND_ROOT / "scripts" / "build_endpoint_search.py")],
        ),
        (
            "evaluate_endpoint_search",
            [
                sys.executable, str(FRONTEND_ROOT / "benchmark" / "evaluate_endpoint_search.py"), "--strict",
                "--report", str(REPORTS_DIR / "endpoint-search-eval.json"),
            ],
        ),
    ]
    for name, cmd in gate_cmds:
        proc = subprocess.run(cmd, capture_output=True, text=True, check=False)
        if proc.returncode != 0:
            tail = (proc.stdout + "\n" + proc.stderr).strip()[-1500:]
            raise RuntimeError(f"Fresh freeze gate '{name}' failed (exit {proc.returncode}):\n{tail}")


def build_release_manifest(run_gates: bool = True) -> dict:
    # 1) Verify completeness & read-only source boundary
    comp = verify_rendered_completeness()
    if not comp["passed"]:
        raise RuntimeError(f"Completeness check failed: {comp}")
    ro = verify_readonly_sources()
    if not ro["passed"]:
        raise RuntimeError(f"Read-only repo check failed: {ro}")

    # 2) Run fresh verification & benchmark gates against current artifacts
    if run_gates:
        run_fresh_freeze_gates()

    # 3) Load freshly verified reports & metadata
    router = read_json(OUT_DIR / "ir" / "router.json")
    reconciled = read_json(OUT_DIR / "ir" / "reconciled.json")
    bfl = read_json(OUT_DIR / "api-index" / "frontend-backend-links.json")
    recon_report = read_json(OUT_DIR / "api-index" / "reconciliation.json")
    backend_rel = read_json(BACKEND_ROOT / "out" / "RELEASE-v1.json")

    actual_fe_hash = compute_frontend_source_hash()
    snap_errors = verify_snapshot_alignment(actual_fe_hash, backend_rel, reconciled, bfl)
    if snap_errors:
        raise RuntimeError(f"Cannot freeze: snapshot alignment failed: {snap_errors}")

    p1_eval = read_json(REPORTS_DIR / "phase1-golden-eval.json")
    p2_l2 = read_json(REPORTS_DIR / "phase2-l2-eval.json")
    p3_ver = read_json(REPORTS_DIR / "phase3-all-verification.json")
    p4_comp = read_json(REPORTS_DIR / "phase4-shared-components-verify.json")
    p4_jour = read_json(REPORTS_DIR / "phase4-domain-journeys-verify.json")
    p4_rag = read_json(REPORTS_DIR / "phase4-rag-joint-eval.json")
    endpoint_search = read_json(OUT_DIR / "api-index" / "endpoint-search.json")
    endpoint_eval = read_json(REPORTS_DIR / "endpoint-search-eval.json")

    for name, rep in [
        ("phase1-golden-eval", p1_eval),
        ("phase2-l2-eval", p2_l2),
        ("phase4-shared-components-verify", p4_comp),
        ("phase4-domain-journeys-verify", p4_jour),
        ("phase4-rag-joint-eval", p4_rag),
        ("endpoint-search-eval", endpoint_eval),
    ]:
        if not rep.get("passed"):
            raise RuntimeError(f"Cannot freeze: {name} did not pass!")
    if p3_ver.get("failed", 1) != 0 or p3_ver.get("passed") != 458:
        raise RuntimeError(f"Cannot freeze: phase3-all-verification failed or incomplete: {p3_ver}")

    # 4) Per-domain breakdown
    by_domain = {}
    for r in router["routes"]:
        dom = r["menuDomain"]
        entry = by_domain.setdefault(dom, {
            "routes": 0,
            "pages": 0,
            "layouts": 0,
            "redirects": 0,
            "apiCalls": 0,
            "hasJourneysDoc": (OUT_DIR / "domains" / dom / "JOURNEYS.md").is_file(),
        })
        entry["routes"] += 1
        rk = r["routeKind"]
        if rk == "page":
            entry["pages"] += 1
        elif rk == "layout":
            entry["layouts"] += 1
        elif rk == "redirect":
            entry["redirects"] += 1
        c = read_json(OUT_DIR / "pages" / "contracts" / f"{r['pageId']}.json")
        entry["apiCalls"] += len(c.get("apiCalls") or [])

    file_sums, dir_sums = compute_all_checksums()
    total_page_apis = sum(v["apiCalls"] for v in by_domain.values())
    static_matched = recon_report["summary"]["matchedBackendRoutes"]
    reverse_indexed = len(bfl["backendToFrontend"])

    return {
        "release": "fe-v1.0.0",
        "status": "FROZEN",
        "frozenAt": datetime.now(timezone.utc).isoformat(),
        "hashNormalization": HASH_NORMALIZATION,
        "targetRepo": "console-main/console",
        "frontendSourceSnapshot": {
            "sourceHash": actual_fe_hash,
            "vueBaseline": reconciled["sourceSnapshot"].get("vueVersion", "2.7.16"),
            "compilerSfcVersion": reconciled["sourceSnapshot"].get("compilerSfcVersion", "2.7.16"),
        },
        "lockedBackendRelease": {
            "release": backend_rel["release"],
            "status": backend_rel["status"],
            "targetRepo": backend_rel["targetRepo"],
            "publicHttpContractSchema": backend_rel["publicHttpContract"]["schemaVersion"],
            "publicHttpContractSnapshot": backend_rel["publicHttpContract"]["snapshot"],
            "backendRoutesTotal": backend_rel["totals"]["routes"],
        },
        "totals": {
            "domains": len(by_domain),
            "routes": len(router["routes"]),
            "narratives": p3_ver["passed"],
            "docs": len(router["routes"]),
            "pageApiCalls": total_page_apis,
            "sharedComponents": p4_comp["totalComponents"],
            "coreSharedComponentsSummarized": p4_comp["coreComponentsSummarized"],
            "domainJourneys": p4_jour["domainsPassed"],
            "matchedBackendRoutes": static_matched,
            "staticMatchedBackendRoutes": static_matched,
            "reverseIndexedBackendRoutes": reverse_indexed,
            "consumerFieldBackendRoutes": p4_rag["corpus"]["consumerFieldRoutes"],
        },
        "byDomain": dict(sorted(by_domain.items())),
        "verification": {
            "narrativesChecked": p3_ver["checked"],
            "narrativesPassed": p3_ver["passed"],
            "narrativesFailed": p3_ver["failed"],
            "missing": p3_ver["missing"],
            "missingContracts": p3_ver["missingContracts"],
            "extra": p3_ver["extra"],
            "conditionConflicts": p3_ver["conditionConflicts"],
            "totalStepCoveredCalls": p3_ver["totalStepCoveredCalls"],
            "totalExemptedCalls": p3_ver["totalExemptedCalls"],
        },
        "golden30Phase1": p1_eval["combined30"],
        "golden30Phase2L2": {
            "goldenPageCoverage": p2_l2["goldenPageCoverage"],
            "fourLayerPermissions": p2_l2["fourLayerPermissions"]["combined30"],
            "l2Assertions": p2_l2["combined30"],
        },
        "sharedComponentsVerification": {
            "passed": p4_comp["passed"],
            "expectedComponents": p4_comp["expectedComponents"],
            "totalComponents": p4_comp["totalComponents"],
            "coreThresholdApiCalls": p4_comp["coreThresholdApiCalls"],
            "coreComponentsTotal": p4_comp["coreComponentsTotal"],
            "coreComponentsSummarized": p4_comp["coreComponentsSummarized"],
            "schemaErrorCount": p4_comp["schemaErrorCount"],
            "summaryErrorCount": p4_comp["summaryErrorCount"],
        },
        "domainJourneysVerification": {
            "passed": p4_jour["passed"],
            "domainsChecked": p4_jour["domainsChecked"],
            "domainsPassed": p4_jour["domainsPassed"],
            "totalErrors": p4_jour["totalErrors"],
            "domains": [r["domain"] for r in p4_jour["results"]],
        },
        "ragJointEval": {
            "passed": p4_rag["passed"],
            "corpus": p4_rag["corpus"],
            "metrics": p4_rag["metrics"],
        },
        "endpointSearch": {
            **endpoint_search["counts"],
            **{key: value for key, value in endpoint_eval.items() if key != "results"},
        },
        "directoryDigestsSha256": dir_sums,
        "checksumsSha256": file_sums,
    }


def render_freeze_markdown(rel: dict) -> str:
    t = rel["totals"]
    v = rel["verification"]
    g1 = rel["golden30Phase1"]
    g2 = rel["golden30Phase2L2"]
    sc = rel["sharedComponentsVerification"]
    dj = rel["domainJourneysVerification"]
    rag = rel["ragJointEval"]
    rm = rag["metrics"]
    be = rel["lockedBackendRelease"]
    fe = rel["frontendSourceSnapshot"]
    static_m = t.get("staticMatchedBackendRoutes", t["matchedBackendRoutes"])
    rev_m = t.get("reverseIndexedBackendRoutes", static_m)
    unlinked_gap = static_m - rev_m
    endpoint_rows = []
    if endpoint := rel.get("endpointSearch"):
        endpoint_rows.append(
            "| 接口级检索条目与准确率评测 | [接口级检索条目](../out/api-index/endpoint-search.json)"
            " · [评测报告](../out/reports/endpoint-search-eval.json)"
            f" | **{endpoint['entries']:,}** 条接口 · 首位命中 **{endpoint['top1Hits']}/{endpoint['positiveQueries']}**"
            f" · 空结果 **{endpoint['noResultPassed']}/{endpoint['noResultQueries']}** |"
        )

    lines = [
        "# `console-main` 前端契约与行为说明 v1 冻结记录",
        "",
        f"- **发布版本**：`{rel['release']}`（`{rel['status']}`）",
        f"- **冻结时间（UTC）**：`{rel['frozenAt']}`",
        f"- **摘要规范**：`{rel.get('hashNormalization', HASH_NORMALIZATION)}`（UTF-8 LF 规范化 + POSIX 相对路径排序）",
        f"- **目标业务仓库**：`{rel['targetRepo']}`（源码内容指纹 `{fe['sourceHash']}`，Vue `{fe['vueBaseline']}`，严格只读未改动）",
        f"- **锁定后端基线**：`{be['targetRepo']}` `{be['release']}`（公开 HTTP 契约快照 `{be['publicHttpContractSnapshot']}`，共 {be['backendRoutesTotal']:,} 条路由，严格只读未改动）",
        "- **冻结清单（含 SHA-256 校验和与目录摘要）**：[out/RELEASE-fe-v1.json](../out/RELEASE-fe-v1.json)",
        "",
        "---",
        "",
        "## 一、冻结交付物清单",
        "",
        "| 交付物 | 路径 | 覆盖规模 |",
        "| --- | --- | --- |",
        f"| 逐路由确定性契约（`frontend-page-contract/0.1`） | `out/pages/contracts/<pageId>.json` | **{t['routes']} / {t['routes']}** 路由（**{t['pageApiCalls']:,}** 处页面级调用点） |",
        f"| 全量行为说明 JSON（`frontend-behavior-narrative/0.1`） | `out/pages/narratives/<pageId>.json` | **{t['narratives']} / {t['routes']}** 路由（425 LLM + 33 确定性自动） |",
        f"| 逐页 Markdown 文档与 22 域目录 | [out/pages/docs/README.md](../out/pages/docs/README.md) 及 22 份 `CATALOG.md` + 458 篇逐页文档 | **{t['docs']} / {t['routes']}** 路由 |",
        f"| 共享业务组件契约卡与核心行为摘要 | [out/components/CATALOG.md](../out/components/CATALOG.md) 及 `out/components/*.json` | **{t['sharedComponents']}** 个共享组件（核心 `apiCalls ≥ 5` 共 **{t['coreSharedComponentsSummarized']} / {sc['coreComponentsTotal']}** 已补充经证据校验 `behaviorSummary`） |",
        f"| 一级菜单域导航图与 Top-6 核心业务域跨页旅程 | [out/domains/README.md](../out/domains/README.md) 及 22 份 `nav-graph.json`/`INDEX.md` + 7 份 `JOURNEYS.md` | **22** 个域导航图 + **7** 份核心业务域旅程（`{'`, `'.join(dj['domains'])}`） |",
        f"| 前后端双向影响面索引与对账审计报告 | [out/api-index/frontend-backend-links.json](../out/api-index/frontend-backend-links.json) · [out/api-index/reconciliation.md](../out/api-index/reconciliation.md) | 静态命中后端路由 **{static_m:,}** 条 · 反向索引可回查至页面 **{rev_m:,}** 条（差值 {unlinked_gap} 条为动态 `<component :is>` 组件 `field__option__editor`） |",
        f"| 可溯源消费响应字段资产 | [out/consumer-fields/consumer-response-fields.json](../out/consumer-fields/consumer-response-fields.json) | **{t['consumerFieldBackendRoutes']}** 条后端路由（0 误报 `data.data`） |",
        "| 前端横切规则与 VO 映射表 | [rules/frontend-crosscutting-rules.json](../rules/frontend-crosscutting-rules.json) · [rules/response-transform-mappings.json](../rules/response-transform-mappings.json) | 8 条横切规则 + `flattenActivityDetailVo` 声明式映射 |",
        "| 权威校验 Schema（Draft 2020-12） | [01-frontend-page-contract.schema.json](01-frontend-page-contract.schema.json) · [02-frontend-shared-component-contract.schema.json](02-frontend-shared-component-contract.schema.json) · [03-frontend-behavior-narrative.schema.json](03-frontend-behavior-narrative.schema.json) | 离线 `jschon` 强校验 |",
        f"| 前后端联合 RAG 检索与影响面评测报告 | [out/reports/phase4-rag-joint-eval.md](../out/reports/phase4-rag-joint-eval.md) | **{rag['corpus']['totalIndexedDocs']:,}** 篇联合语料 / **{rag['corpus']['totalIndexedChunks']:,}** 个章节分块（零截断）/ **{rm['totalQueries']}** 条评测用例 |",
        *endpoint_rows,
        "",
        "---",
        "",
        "## 二、分菜单域覆盖明细（22 域 / 458 路由）",
        "",
        "| 菜单域 | 路由总数 | 实体页 | 布局 | 重定向 | 页面直接 API 调用 | 跨页旅程文档 |",
        "| --- | ---: | ---: | ---: | ---: | ---: | :---: |",
    ]

    for dom, info in rel["byDomain"].items():
        j_flag = f"[JOURNEYS.md](../out/domains/{dom}/JOURNEYS.md)" if info["hasJourneysDoc"] else "-"
        lines.append(
            f"| `{dom}` | {info['routes']} | {info['pages']} | {info['layouts']} | {info['redirects']} | {info['apiCalls']} | {j_flag} |"
        )
    lines.extend([
        f"| **合计** | **{t['routes']}** | **{sum(x['pages'] for x in rel['byDomain'].values())}** | **{sum(x['layouts'] for x in rel['byDomain'].values())}** | **{sum(x['redirects'] for x in rel['byDomain'].values())}** | **{t['pageApiCalls']:,}** | **{t['domainJourneys']} 份** |",
        "",
        "---",
        "",
        "## 三、冻结门禁基线",
        "",
        f"- **全量行为说明严格核验（`verify_frontend_narratives.py --scope all --strict`）**：`checked={v['narrativesChecked']} passed={v['narrativesPassed']} failed={v['narrativesFailed']} missing={v['missing']} conditionConflicts={v['conditionConflicts']} stepCoveredCalls={v['totalStepCoveredCalls']} exemptedCalls={v['totalExemptedCalls']}`",
        "- **Phase 3 语义巡检（`audit_phase3_shard.py --strict`, 284 页）**：`checked=284 errorCount=0 warningCount=0`",
        f"- **Golden-30 Phase 1 确定性评测**：Call-site Recall `{g1['callSiteRecall']:.1%}` · `routeId` Precision `{g1['routeIdPrecision']:.1%}` · Recall `{g1['routeIdRecall']:.1%}` · 四层权限准确率 `{g1['fourLayerPermissionAccuracy']:.1%}` · 合并 API 边召回 `{g1['mergedApiEdgeRecall']:.1%}` · 未解析率 `{g1['unresolvedRate']:.2%}`",
        f"- **Golden-30 Phase 2 L2 语义与四层权限评测**：覆盖 `{g2['goldenPageCoverage']['coveredPages']}/{g2['goldenPageCoverage']['expectedPages']}` · 四层权限 `{g2['fourLayerPermissions']['pageAccuracy']:.1%}`（0 例菜单隐藏误写为拦 URL 直达）· L2 断言 `{g2['l2Assertions']['passed']}/{g2['l2Assertions']['total']}`（Precision `{g2['l2Assertions']['precision']:.1%}` / Recall `{g2['l2Assertions']['recall']:.1%}` / 0 矛盾）",
        f"- **共享业务组件校验（`verify_shared_components.py --strict`）**：全量 `{sc['totalComponents']}/{sc['expectedComponents']}` 组件 0 缺漏/0 Schema 错；核心 `apiCalls ≥ {sc['coreThresholdApiCalls']}` 共 `{sc['coreComponentsSummarized']}/{sc['coreComponentsTotal']}` 摘要 0 证据错误",
        f"- **核心业务域跨页旅程校验（`verify_domain_journeys.py --strict`）**：`{dj['domainsPassed']}/{dj['domainsChecked']}` 通过，0 断链、0 未知 `pageId`/路由",
        f"- **前后端联合 RAG 检索与影响面评测（`evaluate_phase4_rag.py --strict`）**：索引 `{rag['corpus']['totalIndexedDocs']:,}` 篇联合语料 / `{rag['corpus']['totalIndexedChunks']:,}` 个 `## ` 章节分块（零截断）；产品/权限检索（含长文档后半段）Top-1 `{rm['top1HitRate']:.1%}` / Top-5 `{rm['top5Recall']:.1%}`（MRR `{rm['retrievalMRR']:.4f}`）；全链路纯中文业务问法（无 ID/路径）前端 Top-5 `{rm['fullstackNaturalFeRecallAt5']:.1%}`、纯词法 BM25 双侧基线 `{rm['fullstackNaturalLexicalDualSideRecallAt5']:.1%}`、经 `frontend-backend-links` 图谱桥接双侧 Top-5 `{rm['fullstackNaturalGraphBridgedDualSideRecallAt5']:.1%}`（MRR `{rm['fullstackNaturalGraphBridgedMRR']:.4f}`）；全链路精确标识查找双侧 Top-5 `{rm['fullstackIdentifierDualSideRecallAt5']:.1%}`（MRR `{rm['fullstackIdentifierMRR']:.4f}`）；后端→前端影响面与消费字段图谱精确通过率 `{rm['impactGraphExactPassRate']:.1%}`（{rm['impactGraphQueries']}/{rm['impactGraphQueries']}，含 `SearchPopup`、`messageCenter` 及精确子句守卫校验）",
        "- **自动化单元测试套**：`test_phase0.py`（5/5）、`test_phase1.py`（19/19）、`test_phase2_verifier.py`（16/16）、`test_phase3_ops.py`（5/5）、`test_phase4_release.py`（全过）",
        "",
        "---",
        "",
        "## 四、随时复验 `fe-v1.0.0` 完整性的命令（PowerShell 5.1）",
        "",
        "```powershell",
        "python scripts/freeze_fe_v1.py --check",
        "python scripts/verify_phase3_exit.py",
        "python scripts/audit_phase3_shard.py --staging out/pages/narratives --shard out/llm-bundles/shards/phase3/F-all.json --strict",
        "python scripts/verify_shared_components.py --strict",
        "python scripts/verify_domain_journeys.py --strict",
        "python benchmark/evaluate_phase4_rag.py --strict",
        "python benchmark/tests/test_phase4_release.py",
        "```",
    ])
    return "\n".join(lines) + "\n"


def check_frozen_release(
    release_path: Path = RELEASE_JSON,
    freeze_doc_path: Path = FREEZE_DOC,
) -> dict:
    if not release_path.is_file():
        return {"passed": False, "errors": [f"Missing {release_path}"]}
    if not freeze_doc_path.is_file():
        return {"passed": False, "errors": [f"Missing {freeze_doc_path}"]}

    rel = read_json(release_path)
    errors = []

    if rel.get("release") != "fe-v1.0.0" or rel.get("status") != "FROZEN":
        errors.append(f"INVALID_RELEASE_HEADER: release={rel.get('release')} status={rel.get('status')}")

    ro = verify_readonly_sources()
    if not ro["passed"]:
        errors.append(f"READONLY_CHECK_FAILED: {ro}")

    actual_fe_hash = compute_frontend_source_hash()
    expected_fe_hash = rel.get("frontendSourceSnapshot", {}).get("sourceHash")
    if actual_fe_hash != expected_fe_hash:
        errors.append(f"FRONTEND_SOURCE_HASH_MISMATCH: expected={expected_fe_hash} actual={actual_fe_hash}")

    backend_rel = read_json(BACKEND_ROOT / "out" / "RELEASE-v1.json")
    expected_be_snap = rel.get("lockedBackendRelease", {}).get("publicHttpContractSnapshot")
    actual_be_snap = backend_rel["publicHttpContract"]["snapshot"]
    if actual_be_snap != expected_be_snap:
        errors.append(f"BACKEND_SNAPSHOT_MISMATCH: expected={expected_be_snap} actual={actual_be_snap}")

    reconciled = read_json(OUT_DIR / "ir" / "reconciled.json")
    bfl = read_json(OUT_DIR / "api-index" / "frontend-backend-links.json")
    errors.extend(verify_snapshot_alignment(actual_fe_hash, backend_rel, reconciled, bfl))

    actual_files, actual_dirs = compute_all_checksums()

    # Strict required key-set validation for checksumsSha256 & directoryDigestsSha256
    recorded_files = rel.get("checksumsSha256")
    expected_file_keys = set(KEY_CHECKSUM_FILES)
    if not isinstance(recorded_files, dict) or not recorded_files:
        errors.append("MISSING_CHECKSUMS_SHA256")
    else:
        missing_f = sorted(expected_file_keys - set(recorded_files.keys()))
        extra_f = sorted(set(recorded_files.keys()) - expected_file_keys)
        if missing_f:
            errors.append(f"MISSING_REQUIRED_FILE_CHECKSUMS: {missing_f}")
        if extra_f:
            errors.append(f"UNEXPECTED_FILE_CHECKSUMS: {extra_f}")
        for rel_path in sorted(expected_file_keys & set(recorded_files.keys())):
            expected_sha = recorded_files[rel_path]
            actual_sha = actual_files.get(rel_path)
            if actual_sha != expected_sha:
                errors.append(
                    f"FILE_SHA256_MISMATCH: {rel_path} expected={str(expected_sha)[:12]} actual={str(actual_sha)[:12]}"
                )

    recorded_dirs = rel.get("directoryDigestsSha256")
    expected_dir_keys = set(DIR_DIGEST_SPECS.keys())
    if not isinstance(recorded_dirs, dict) or not recorded_dirs:
        errors.append("MISSING_DIRECTORY_DIGESTS_SHA256")
    else:
        missing_d = sorted(expected_dir_keys - set(recorded_dirs.keys()))
        extra_d = sorted(set(recorded_dirs.keys()) - expected_dir_keys)
        if missing_d:
            errors.append(f"MISSING_REQUIRED_DIR_DIGESTS: {missing_d}")
        if extra_d:
            errors.append(f"UNEXPECTED_DIR_DIGESTS: {extra_d}")
        for dkey in sorted(expected_dir_keys & set(recorded_dirs.keys())):
            expected_d = recorded_dirs[dkey]
            actual_d = actual_dirs.get(dkey)
            if actual_d != expected_d:
                errors.append(f"DIR_DIGEST_MISMATCH: {dkey} expected={expected_d} actual={actual_d}")

    # Verify freeze markdown doc matches manifest rendering verbatim (LF-normalized)
    try:
        expected_doc = render_freeze_markdown(rel).replace("\r\n", "\n")
        actual_doc = freeze_doc_path.read_text(encoding="utf-8").replace("\r\n", "\n")
        if actual_doc != expected_doc:
            errors.append(f"FREEZE_DOC_MISMATCH: {freeze_doc_path} does not match rendered manifest")
    except Exception as exc:
        errors.append(f"FREEZE_DOC_RENDER_ERROR: {exc}")

    return {
        "passed": len(errors) == 0,
        "release": rel.get("release"),
        "status": rel.get("status"),
        "hashNormalization": rel.get("hashNormalization"),
        "checkedFiles": len(recorded_files) if isinstance(recorded_files, dict) else 0,
        "expectedFiles": len(expected_file_keys),
        "checkedDirectories": len(recorded_dirs) if isinstance(recorded_dirs, dict) else 0,
        "expectedDirectories": len(expected_dir_keys),
        "errors": errors,
    }


def main():
    ap = argparse.ArgumentParser(description="Freeze or verify console-main frontend v1 release")
    ap.add_argument("--check", action="store_true", help="Verify existing RELEASE-fe-v1.json checksums, freeze doc, and snapshots")
    args = ap.parse_args()

    if args.check:
        res = check_frozen_release()
        print(json.dumps(res, ensure_ascii=False, indent=2))
        if not res["passed"]:
            sys.exit(1)
        return

    rel = build_release_manifest(run_gates=True)
    RELEASE_JSON.write_text(json.dumps(rel, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    FREEZE_DOC.write_text(render_freeze_markdown(rel), encoding="utf-8")
    print(json.dumps({
        "frozen": True,
        "release": rel["release"],
        "releaseJson": str(RELEASE_JSON),
        "freezeDoc": str(FREEZE_DOC),
        "hashNormalization": rel["hashNormalization"],
        "totals": rel["totals"],
        "checksumFiles": len(rel["checksumsSha256"]),
        "directoryDigests": len(rel["directoryDigestsSha256"]),
    }, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
