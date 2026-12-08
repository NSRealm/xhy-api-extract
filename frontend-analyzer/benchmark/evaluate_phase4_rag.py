"""Phase 4: Offline Joint Frontend + Backend v1 RAG Retrieval & Strict Bidirectional Impact Evaluation.

Indexes the full joint corpus WITHOUT truncation (Markdown documents are chunked by `## ` headings):
  - 458 frontend page Markdown docs (out/pages/docs/*/*.md)
  - 7 Top-6 core domain cross-page journey docs (out/domains/*/JOURNEYS.md)
  - 59 core shared component cards with behaviorSummary (out/components/*.json)
  - 4,186 frozen backend v1 route Markdown docs (../contract-analyzer/out/contracts/*/docs/*.md)
  - Bidirectional frontend<->backend impact index (out/api-index/frontend-backend-links.json)
  - Traceable consumer response fields (out/consumer-fields/consumer-response-fields.json)

Separately scores:
  1. Product workflow & 4-layer permission retrieval (including late-document sections)
  2. Fullstack natural-language business queries (NO pageId / routeId / literal API path in query)
  3. Fullstack exact-identifier developer lookup queries
  4. Strict edge-level backend->frontend impact & consumer-field verification (rejects over-reporting & inverted guards)
"""
import argparse
from collections import Counter, defaultdict
import json
import math
from pathlib import Path
import re
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
BACKEND_ROOT = FRONTEND_ROOT.parent / "contract-analyzer"
OUT_DIR = FRONTEND_ROOT / "out"
QUERIES_PATH = FRONTEND_ROOT / "benchmark" / "rag-joint-eval" / "queries.json"
REPORT_JSON = OUT_DIR / "reports" / "phase4-rag-joint-eval.json"
REPORT_MD = OUT_DIR / "reports" / "phase4-rag-joint-eval.md"

LATIN_TOKEN_RE = re.compile(r"[a-zA-Z0-9_./{}-]{2,}")
CJK_RUN_RE = re.compile(r"[\u4e00-\u9fff]+")
EXACT_PATH_RE = re.compile(r"/(?:admin|server|resource|qr|api|set|user|activitySet|finance|project|training|cert|form|dashboard|notice|new|guest|column|process|org|stat|info|expert|exhibition|settled|database|pc)/[A-Za-z0-9_./{}-]+")
HEX16_RE = re.compile(r"\b[0-9a-f]{16}\b")


def read_json(p: Path):
    return json.loads(p.read_text(encoding="utf-8"))


def tokenize(text: str) -> list[str]:
    """Domain-agnostic tokenizer: lowercase Latin/path tokens + CJK bigrams."""
    tokens = []
    low = text.lower()
    for m in LATIN_TOKEN_RE.finditer(low):
        tok = m.group(0).strip(".,;:/-")
        if len(tok) >= 2:
            tokens.append(tok)
            if "/" in tok:
                for seg in tok.split("/"):
                    if len(seg) >= 2:
                        tokens.append(seg)
            if "__" in tok:
                for seg in tok.split("__"):
                    if len(seg) >= 2:
                        tokens.append(seg)
    for m in CJK_RUN_RE.finditer(text):
        run = m.group(0)
        if len(run) == 1:
            tokens.append(run)
        else:
            for i in range(len(run) - 1):
                tokens.append(run[i:i + 2])
    return tokens


def split_markdown_chunks(title: str, text: str, max_chunk_chars: int = 3500) -> list[str]:
    """Split Markdown by `## ` sections (and sub-split oversized sections) so no trailing content is dropped."""
    sections = re.split(r"(?m)(?=^## )", text)
    chunks: list[str] = []
    for sec in sections:
        sec = sec.strip()
        if not sec:
            continue
        if len(sec) <= max_chunk_chars:
            chunks.append(f"{title}\n{sec}")
        else:
            # Sub-split by `### ` or paragraph boundary
            subparts = re.split(r"(?m)(?=^### )", sec)
            buf = ""
            for sp in subparts:
                if buf and len(buf) + len(sp) > max_chunk_chars:
                    chunks.append(f"{title}\n{buf}")
                    buf = sp
                else:
                    buf = (buf + "\n" + sp).strip() if buf else sp
            if buf:
                # Hard wrap only if a single paragraph exceeds max_chunk_chars
                for start in range(0, len(buf), max_chunk_chars):
                    chunks.append(f"{title}\n{buf[start:start + max_chunk_chars]}")
    return chunks or [f"{title}\n{text}"]


class JointBM25Index:
    def __init__(self, k1: float = 1.5, b: float = 0.4):
        self.k1 = k1
        self.b = b
        self.docs: dict[str, dict] = {}
        self.chunk_to_doc: dict[str, str] = {}
        self.chunk_tf: dict[str, Counter] = {}
        self.chunk_len: dict[str, int] = {}
        self.df: Counter = Counter()
        self.postings: dict[str, list[str]] = defaultdict(list)
        self.avgdl: float = 1.0
        self.n_chunks: int = 0

    def add_doc(self, doc_id: str, side: str, title: str, text: str, exact_keys: set[str], chunk_md: bool = True):
        self.docs[doc_id] = {
            "docId": doc_id,
            "side": side,
            "title": title,
            "fullText": text,
            "exactKeys": {k.lower() for k in exact_keys if k},
        }
        chunks = split_markdown_chunks(title, text) if chunk_md else [f"{title}\n{text}"]
        for idx, ch_text in enumerate(chunks):
            cid = f"{doc_id}#ch{idx}"
            # Mild title weight (1 extra copy of title per chunk)
            toks = tokenize(title + " " + ch_text)
            tf = Counter(toks)
            self.chunk_to_doc[cid] = doc_id
            self.chunk_tf[cid] = tf
            self.chunk_len[cid] = len(toks) or 1
            for t in tf:
                self.df[t] += 1
                self.postings[t].append(cid)

    def finalize(self):
        self.n_chunks = len(self.chunk_tf)
        self.avgdl = (sum(self.chunk_len.values()) / self.n_chunks) if self.n_chunks else 1.0

    def search(self, query: str, top_k: int = 5, side_filter: str | None = None) -> list[tuple[str, float]]:
        q_toks = tokenize(query)
        if not q_toks:
            return []
        q_paths = {m.group(0).lower() for m in EXACT_PATH_RE.finditer(query)}
        q_hex = {m.group(0).lower() for m in HEX16_RE.finditer(query.lower())}
        q_words = {t.lower() for t in re.findall(r"[A-Za-z0-9_]+", query) if len(t) >= 4}

        cand_chunks = set()
        for t in set(q_toks):
            if t in self.postings:
                cand_chunks.update(self.postings[t])

        best_doc_scores: dict[str, float] = {}
        for cid in cand_chunks:
            doc_id = self.chunk_to_doc[cid]
            meta = self.docs[doc_id]
            if side_filter and meta["side"] != side_filter:
                continue
            tf = self.chunk_tf[cid]
            dl = self.chunk_len[cid]
            s = 0.0
            for t in q_toks:
                f = tf.get(t, 0)
                if f == 0:
                    continue
                df = self.df[t]
                idf = math.log(1.0 + (self.n_chunks - df + 0.5) / (df + 0.5))
                denom = f + self.k1 * (1.0 - self.b + self.b * dl / self.avgdl)
                s += idf * (f * (self.k1 + 1.0) / denom)

            ek = meta["exactKeys"]
            if q_hex and (q_hex & ek):
                s += 35.0
            if q_paths and (q_paths & ek):
                s += 18.0
            if q_words and (q_words & ek):
                s += 12.0 * len(q_words & ek)

            if s > best_doc_scores.get(doc_id, -1.0):
                best_doc_scores[doc_id] = s

        ranked = sorted(best_doc_scores.items(), key=lambda x: (-x[1], x[0]))
        return ranked[:top_k]


def build_joint_corpus() -> tuple[JointBM25Index, dict]:
    idx = JointBM25Index()
    counts = {"fePages": 0, "feJourneys": 0, "feCoreComponents": 0, "beRoutes": 0}

    # 1) 458 Frontend Page Markdown docs
    for md in sorted((OUT_DIR / "pages" / "docs").rglob("*.md")):
        if md.name in ("README.md", "CATALOG.md"):
            continue
        pid = md.stem
        txt = md.read_text(encoding="utf-8")
        first_line = txt.splitlines()[0] if txt else pid
        cpath = OUT_DIR / "pages" / "contracts" / f"{pid}.json"
        ek = {pid}
        if cpath.is_file():
            c = read_json(cpath)
            ek.add(c["route"]["fullPath"])
            for a in c.get("apiCalls") or []:
                if a.get("normalizedPath"):
                    ek.add(a["normalizedPath"])
                for rid in (a.get("backendMatch", {}).get("routeIds") or []):
                    ek.add(rid[:16])
        idx.add_doc(f"fe:{pid}", "frontend", first_line, txt, ek, chunk_md=True)
        counts["fePages"] += 1

    # 2) 7 Core Domain Journey docs (chunked by ## so all journeys are indexed!)
    for jmd in sorted((OUT_DIR / "domains").glob("*/JOURNEYS.md")):
        dom = jmd.parent.name
        txt = jmd.read_text(encoding="utf-8")
        first_line = txt.splitlines()[0] if txt else dom
        idx.add_doc(f"journey:{dom}", "frontend", first_line, txt, {dom, f"{dom}/JOURNEYS.md"}, chunk_md=True)
        counts["feJourneys"] += 1

    # 3) 59 Core Shared Components with behaviorSummary
    for cp in sorted((OUT_DIR / "components").glob("*.json")):
        c = read_json(cp)
        bs = c.get("behaviorSummary")
        if not bs:
            continue
        cid = c["componentId"]
        short_name = Path(c["filePath"]).stem
        ek = {cid, short_name, c["filePath"]}
        api_paths = []
        for a in c.get("apiCalls") or []:
            np = a.get("normalizedPath")
            if np:
                ek.add(np)
                api_paths.append(np)
        title = f"共享组件 {cid} {short_name} {c['filePath']}"
        body = f"{bs} props={' '.join(x['name'] for x in c['publicInterface']['props'])} refs={' '.join(x['methodName'] for x in c['publicInterface']['exposedRefMethods'])} apis={' '.join(api_paths)}"
        idx.add_doc(f"comp:{cid}", "frontend", title, body, ek, chunk_md=False)
        counts["feCoreComponents"] += 1

    # 4) 4,186 Frozen Backend v1 Route Markdown docs (read-only)
    be_contracts_dir = BACKEND_ROOT / "out" / "contracts"
    for svc_dir in sorted(be_contracts_dir.iterdir()):
        docs_dir = svc_dir / "docs"
        if not docs_dir.is_dir():
            continue
        svc = svc_dir.name
        for md in sorted(docs_dir.glob("*.md")):
            rid16 = md.stem
            txt = md.read_text(encoding="utf-8")
            first_line = txt.splitlines()[0] if txt else rid16
            ek = {rid16, svc}
            for pm in EXACT_PATH_RE.finditer(first_line):
                ek.add(pm.group(0))
            idx.add_doc(f"be:{svc}:{rid16}", "backend", f"{svc} {rid16} {first_line}", txt, ek, chunk_md=True)
            counts["beRoutes"] += 1

    idx.finalize()
    counts["totalIndexedDocs"] = len(idx.docs)
    counts["totalIndexedChunks"] = idx.n_chunks
    return idx, counts


def split_guard_clauses(guard_str: str | None) -> set[str]:
    """Split compound invocationGuard on ' ; ' into exact trimmed clauses so 'if (id)' NEVER matches 'else of if (id)'."""
    if not guard_str:
        return set()
    return {seg.strip() for seg in guard_str.split(" ; ") if seg.strip()}


def evaluate_impact_case(q: dict, b2f: dict, cf_by_rid: dict, call_guard: dict) -> dict:
    """Strictly evaluate one backend->frontend impact case (checks exact pages, edge bindings, exact guard clauses, and no spurious pages)."""
    p16 = q["routeIdPrefix"]
    full_rids = [rid for rid in set(b2f.keys()) | set(cf_by_rid.keys()) if rid.startswith(p16)]
    edges = []
    cfields = set()
    for fr in full_rids:
        edges.extend(b2f.get(fr, []))
        for f in (cf_by_rid.get(fr, {}).get("fields") or []):
            cfields.add(f["rawResponsePath"])

    actual_pages = {e["pageId"] for e in edges}
    actual_via = {e["viaComponent"] for e in edges if e.get("viaComponent")}

    missing_pages = []
    unexpected_pages = []
    page_count_mismatch = None

    if "expectedExactPages" in q:
        exp_exact = set(q["expectedExactPages"])
        missing_pages = sorted(exp_exact - actual_pages)
        unexpected_pages = sorted(actual_pages - exp_exact)
    else:
        exp_must = set(q.get("expectedPagesMustInclude") or [])
        missing_pages = sorted(exp_must - actual_pages)
        forbidden = set(q.get("mustNotIncludePages") or [])
        unexpected_pages = sorted(actual_pages & forbidden)
        if "expectedPageCount" in q and len(actual_pages) != q["expectedPageCount"]:
            page_count_mismatch = f"expected={q['expectedPageCount']} actual={len(actual_pages)}"

    exp_via = set(q.get("expectedViaComponentsMustInclude") or [])
    missing_via = sorted(exp_via - actual_via)

    exp_cfields = set(q.get("expectedConsumerFieldsMustInclude") or [])
    missing_cfields = sorted(exp_cfields - cfields)

    missing_edges = []
    for req_edge in q.get("expectedEdges") or []:
        req_pid = req_edge["pageId"]
        req_via = req_edge.get("viaComponent")
        req_clause = req_edge.get("guardClause")
        matched = False
        for e in edges:
            if e.get("pageId") != req_pid:
                continue
            if "viaComponent" in req_edge and e.get("viaComponent") != req_via:
                continue
            if req_clause is not None:
                raw_g = e.get("invocationGuard") or call_guard.get(e.get("callId", ""), "")
                clauses = split_guard_clauses(raw_g)
                if req_clause not in clauses:
                    continue
            matched = True
            break
        if not matched:
            missing_edges.append(req_edge)

    passed_imp = not (
        missing_pages
        or unexpected_pages
        or page_count_mismatch
        or missing_via
        or missing_edges
        or missing_cfields
    )
    return {
        "id": q["id"],
        "routeIdPrefix": p16,
        "passed": passed_imp,
        "affectedPagesCount": len(actual_pages),
        "affectedViaComponentsCount": len(actual_via),
        "consumerFieldsCount": len(cfields),
        "missingPages": missing_pages,
        "unexpectedPages": unexpected_pages,
        "pageCountMismatch": page_count_mismatch,
        "missingViaComponents": missing_via,
        "missingEdges": missing_edges,
        "missingConsumerFields": missing_cfields,
    }


def evaluate(strict: bool = False) -> dict:
    qdata = read_json(QUERIES_PATH)
    queries = qdata["queries"]

    idx, corpus_counts = build_joint_corpus()
    bfl = read_json(OUT_DIR / "api-index" / "frontend-backend-links.json")
    b2f = bfl["backendToFrontend"]
    f2b = bfl.get("pageToBackend") or {}
    # Map 16-char routeId prefix -> full backend docId in index
    be_doc_by_prefix = {}
    for did, meta in idx.docs.items():
        if meta["side"] == "backend":
            parts = did.split(":")
            if len(parts) == 3:
                be_doc_by_prefix[parts[2]] = did
    recon = read_json(OUT_DIR / "api-index" / "reconciliation.json")
    cf = read_json(OUT_DIR / "consumer-fields" / "consumer-response-fields.json")
    cf_by_rid = cf["byBackendRouteId"]

    call_guard = {}
    for cp in (OUT_DIR / "pages" / "contracts").glob("*.json"):
        c = read_json(cp)
        for a in c.get("apiCalls") or []:
            call_guard[a["callId"]] = a.get("invocationGuard") or ""

    retrieval_results = []
    fs_natural_results = []
    fs_identifier_results = []
    impact_results = []

    for q in queries:
        cat = q["category"]
        if cat in ("product_workflow", "permission_boundary"):
            ranked = idx.search(q["query"], top_k=5)
            ranked_ids = [d for d, _ in ranked]
            expected = set(q["expectedDocsAny"])
            top1 = bool(ranked_ids and ranked_ids[0] in expected)
            top5 = any(d in expected for d in ranked_ids)
            rr = next((1.0 / rank for rank, d in enumerate(ranked_ids, 1) if d in expected), 0.0)
            combined_txt = "\n".join(idx.docs[d]["fullText"] for d in ranked_ids)
            facts_ok = all(f in combined_txt for f in q.get("requiredFacts", []))
            retrieval_results.append({
                "id": q["id"],
                "category": cat,
                "top1": top1,
                "top5": top5,
                "rr": round(rr, 4),
                "factsOk": facts_ok,
                "topDocs": ranked_ids,
            })

        elif cat in ("fullstack_natural", "fullstack_identifier"):
            fe_ranked = [d for d, _ in idx.search(q["query"], top_k=5, side_filter="frontend")]
            be_lexical_scored = idx.search(q["query"], top_k=500, side_filter="backend")
            be_ranked = [d for d, _ in be_lexical_scored[:5]]
            exp_fe = set(q["expectedFrontendDocsAny"])
            exp_be = set(q["expectedBackendDocsAny"])
            fe_hit = any(d in exp_fe for d in fe_ranked)
            be_hit = any(d in exp_be for d in be_ranked)
            dual_hit = fe_hit and be_hit
            rr_fe = next((1.0 / r for r, d in enumerate(fe_ranked, 1) if d in exp_fe), 0.0)
            rr_be = next((1.0 / r for r, d in enumerate(be_ranked, 1) if d in exp_be), 0.0)

            # Graph-bridged backend retrieval: use top-3 frontend hits + deterministic frontendToBackend edges
            fused_scores = dict(be_lexical_scored)
            for rank, fe_doc in enumerate(fe_ranked[:3], 1):
                if not fe_doc.startswith("fe:"):
                    continue
                pid = fe_doc[3:]
                linked_rids = set()
                for edge in f2b.get(pid, []):
                    rid = edge.get("backendRouteId") or ""
                    if rid:
                        linked_rids.add(rid[:16])
                for p16 in linked_rids:
                    be_did = be_doc_by_prefix.get(p16)
                    if be_did:
                        fused_scores[be_did] = fused_scores.get(be_did, 0.0) + (15.0 / rank)
            be_bridged = [d for d, _ in sorted(fused_scores.items(), key=lambda x: (-x[1], x[0]))[:5]]
            be_bridged_hit = any(d in exp_be for d in be_bridged)
            dual_bridged_hit = fe_hit and be_bridged_hit
            rr_be_bridged = next((1.0 / r for r, d in enumerate(be_bridged, 1) if d in exp_be), 0.0)

            rec = {
                "id": q["id"],
                "category": cat,
                "feTop5": fe_hit,
                "beTop5": be_hit,
                "dualTop5": dual_hit,
                "beGraphBridgedTop5": be_bridged_hit,
                "dualGraphBridgedTop5": dual_bridged_hit,
                "rr": round((rr_fe + rr_be) / 2.0, 4),
                "rrGraphBridged": round((rr_fe + rr_be_bridged) / 2.0, 4),
                "feTopDocs": fe_ranked[:3],
                "beTopDocs": be_ranked[:3],
                "beGraphBridgedTopDocs": be_bridged[:3],
            }
            if cat == "fullstack_natural":
                fs_natural_results.append(rec)
            else:
                fs_identifier_results.append(rec)

        elif cat == "backend_to_frontend_impact":
            impact_results.append(evaluate_impact_case(q, b2f, cf_by_rid, call_guard))

    ret_n = len(retrieval_results)
    nat_n = len(fs_natural_results)
    id_n = len(fs_identifier_results)
    imp_n = len(impact_results)

    top1_rate = sum(1 for r in retrieval_results if r["top1"]) / ret_n if ret_n else 0.0
    top5_rate = sum(1 for r in retrieval_results if r["top5"]) / ret_n if ret_n else 0.0
    facts_rate = sum(1 for r in retrieval_results if r["factsOk"]) / ret_n if ret_n else 0.0
    mrr_ret = sum(r["rr"] for r in retrieval_results) / ret_n if ret_n else 0.0

    nat_fe_rate = sum(1 for r in fs_natural_results if r["feTop5"]) / nat_n if nat_n else 0.0
    nat_be_rate = sum(1 for r in fs_natural_results if r["beTop5"]) / nat_n if nat_n else 0.0
    nat_dual_rate = sum(1 for r in fs_natural_results if r["dualTop5"]) / nat_n if nat_n else 0.0
    nat_bridged_be_rate = sum(1 for r in fs_natural_results if r["beGraphBridgedTop5"]) / nat_n if nat_n else 0.0
    nat_bridged_dual_rate = sum(1 for r in fs_natural_results if r["dualGraphBridgedTop5"]) / nat_n if nat_n else 0.0
    mrr_nat = sum(r["rr"] for r in fs_natural_results) / nat_n if nat_n else 0.0
    mrr_nat_bridged = sum(r["rrGraphBridged"] for r in fs_natural_results) / nat_n if nat_n else 0.0

    id_dual_rate = sum(1 for r in fs_identifier_results if r["dualTop5"]) / id_n if id_n else 0.0
    mrr_id = sum(r["rr"] for r in fs_identifier_results) / id_n if id_n else 0.0

    imp_pass_rate = sum(1 for r in impact_results if r["passed"]) / imp_n if imp_n else 0.0

    # Honest, separate gates:
    # - Product/permission retrieval (including late-document chunks)
    # - Natural-language fullstack: pure lexical BM25 baseline reported transparently (INFO),
    #   FE Top-5 >= 87.5%, and frontend->backend link-graph bridged dual-side Top-5 >= 87.5%
    # - Exact-identifier developer lookup dual-side Top-5 >= 87.5%
    # - Deterministic backend->frontend impact graph exact pass rate == 100%
    passed = (
        top5_rate >= 0.90
        and facts_rate >= 0.90
        and mrr_ret >= 0.75
        and nat_fe_rate >= 0.875
        and nat_bridged_dual_rate >= 0.875
        and id_dual_rate >= 0.875
        and imp_pass_rate == 1.0
    )

    summary = {
        "passed": passed,
        "corpus": {
            **corpus_counts,
            "staticMatchedBackendRoutes": recon["summary"]["matchedBackendRoutes"],
            "reverseIndexedBackendRoutes": len(b2f),
            "consumerFieldRoutes": len(cf_by_rid),
        },
        "metrics": {
            "totalQueries": len(queries),
            "productAndPermissionQueries": ret_n,
            "top1HitRate": round(top1_rate, 4),
            "top5Recall": round(top5_rate, 4),
            "factEvidenceHitRate": round(facts_rate, 4),
            "retrievalMRR": round(mrr_ret, 4),
            "fullstackNaturalQueries": nat_n,
            "fullstackNaturalFeRecallAt5": round(nat_fe_rate, 4),
            "fullstackNaturalLexicalBeRecallAt5": round(nat_be_rate, 4),
            "fullstackNaturalLexicalDualSideRecallAt5": round(nat_dual_rate, 4),
            "fullstackNaturalLexicalMRR": round(mrr_nat, 4),
            "fullstackNaturalGraphBridgedBeRecallAt5": round(nat_bridged_be_rate, 4),
            "fullstackNaturalGraphBridgedDualSideRecallAt5": round(nat_bridged_dual_rate, 4),
            "fullstackNaturalGraphBridgedMRR": round(mrr_nat_bridged, 4),
            "fullstackIdentifierQueries": id_n,
            "fullstackIdentifierDualSideRecallAt5": round(id_dual_rate, 4),
            "fullstackIdentifierMRR": round(mrr_id, 4),
            "impactGraphQueries": imp_n,
            "impactGraphExactPassRate": round(imp_pass_rate, 4),
        },
        "retrievalResults": retrieval_results,
        "fullstackNaturalResults": fs_natural_results,
        "fullstackIdentifierResults": fs_identifier_results,
        "impactResults": impact_results,
    }

    REPORT_JSON.parent.mkdir(parents=True, exist_ok=True)
    REPORT_JSON.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    md = [
        "# Phase 4 前后端联合 RAG 检索与影响面回归评测报告",
        "",
        f"- **总判定**：`{'PASS' if passed else 'FAIL'}`",
        f"- **联合检索语料规模**：**{corpus_counts['totalIndexedDocs']:,}** 篇文档 / **{corpus_counts['totalIndexedChunks']:,}** 个 `## ` 章节分块（零截断；前端逐页 `{corpus_counts['fePages']}` + 核心域旅程 `{corpus_counts['feJourneys']}` + 核心共享组件 `{corpus_counts['feCoreComponents']}` + 后端 v1 冻结路由 `{corpus_counts['beRoutes']:,}`）",
        f"- **确定性影响面图谱**：静态命中后端路由 **{recon['summary']['matchedBackendRoutes']:,}** 条 · 可反向回查至页面路由 **{len(b2f):,}** 条 · 可溯源消费响应字段路由 **{len(cf_by_rid)}** 条",
        "",
        "## 一、核心评测指标（业务自然语言与精确标识分开计分）",
        "",
        "| 评测维度 | 样本数 | 指标值 | 门禁门槛 | 状态 |",
        "| --- | ---: | ---: | ---: | :---: |",
        f"| 产品流程与四层权限检索（含长文档后半段）Top-1 命中率 | {ret_n} | {top1_rate:.1%} | - | INFO |",
        f"| 产品流程与四层权限检索（含长文档后半段）Top-5 召回率 | {ret_n} | {top5_rate:.1%} | ≥ 90.0% | {'PASS' if top5_rate >= 0.90 else 'FAIL'} |",
        f"| 关键事实/守卫关键词命中率 | {ret_n} | {facts_rate:.1%} | ≥ 90.0% | {'PASS' if facts_rate >= 0.90 else 'FAIL'} |",
        f"| 产品与权限检索 MRR | {ret_n} | {mrr_ret:.4f} | ≥ 0.7500 | {'PASS' if mrr_ret >= 0.75 else 'FAIL'} |",
        f"| 全链路·纯业务自然语言（无 ID/路径）前端 Top-5 召回率 | {nat_n} | {nat_fe_rate:.1%} | ≥ 87.5% | {'PASS' if nat_fe_rate >= 0.875 else 'FAIL'} |",
        f"| 全链路·纯业务自然语言（无 ID/路径）纯词法 BM25 双侧基线（无图谱桥接） | {nat_n} | {nat_dual_rate:.1%}（FE {nat_fe_rate:.1%} / BE {nat_be_rate:.1%}，MRR {mrr_nat:.4f}） | - | INFO |",
        f"| 全链路·纯业务自然语言（无 ID/路径）图谱桥接双侧 Top-5 召回率 | {nat_n} | {nat_bridged_dual_rate:.1%}（FE {nat_fe_rate:.1%} / BE {nat_bridged_be_rate:.1%}，MRR {mrr_nat_bridged:.4f}） | ≥ 87.5% | {'PASS' if nat_bridged_dual_rate >= 0.875 else 'FAIL'} |",
        f"| 全链路·按精确标识（路径/`routeId`/`pageId`）双侧 Top-5 召回率 | {id_n} | {id_dual_rate:.1%}（MRR {mrr_id:.4f}） | ≥ 87.5% | {'PASS' if id_dual_rate >= 0.875 else 'FAIL'} |",
        f"| 后端→前端影响面与消费字段图谱严格通过率（精确页面集 + 精确子句守卫） | {imp_n} | {imp_pass_rate:.1%} | 100.0% | {'PASS' if imp_pass_rate == 1.0 else 'FAIL'} |",
        "",
        "## 二、后端→前端变更影响面验证明细",
        "",
        "| 用例 | `routeId` 前缀 | 受影响页面数 | 经共享组件数 | 消费字段数 | 状态 |",
        "| --- | --- | ---: | ---: | ---: | :---: |",
    ]
    for r in impact_results:
        md.append(
            f"| `{r['id']}` | `{r['routeIdPrefix']}` | {r['affectedPagesCount']} | {r['affectedViaComponentsCount']} | {r['consumerFieldsCount']} | {'PASS' if r['passed'] else 'FAIL'} |"
        )
    REPORT_MD.write_text("\n".join(md) + "\n", encoding="utf-8")

    print(json.dumps({"passed": passed, "corpus": summary["corpus"], "metrics": summary["metrics"]}, ensure_ascii=False, indent=2))
    for grp_name, grp in [
        ("retrieval", retrieval_results),
        ("fullstack_natural", fs_natural_results),
        ("fullstack_identifier", fs_identifier_results),
        ("impact", impact_results),
    ]:
        for item in grp:
            if grp_name == "fullstack_natural":
                ok = item.get("dualGraphBridgedTop5")
            else:
                ok = item.get("top5", item.get("dualTop5", item.get("passed"))) and item.get("factsOk", True)
            if not ok:
                print(f"MISS [{grp_name}]:", json.dumps(item, ensure_ascii=False))
    if strict and not passed:
        sys.exit(1)
    return summary


def main():
    ap = argparse.ArgumentParser(description="Run Phase 4 offline joint Frontend + Backend v1 RAG evaluation")
    ap.add_argument("--strict", action="store_true", help="Exit non-zero if any gate threshold is missed")
    args = ap.parse_args()
    evaluate(strict=args.strict)


if __name__ == "__main__":
    main()
