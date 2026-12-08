"""Phase 4: Deterministic verifier for Top-6 core domain cross-page journey documents (out/domains/<domain>/JOURNEYS.md)."""
import argparse
import json
from pathlib import Path
import re
import sys

FRONTEND_ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = FRONTEND_ROOT / "out"
DOMAINS_DIR = OUT_DIR / "domains"
IR_DIR = OUT_DIR / "ir"
CONTRACTS_DIR = OUT_DIR / "pages" / "contracts"

CORE_JOURNEY_DOMAINS = ["activitySet", "user", "finance", "project", "training", "cert", "set"]

LINK_RE = re.compile(r"\[[^\]]+\]\(([^)]+)\)")
CODE_TOKEN_RE = re.compile(r"`([^`\n]+)`")


def read_json(p: Path):
    return json.loads(p.read_text(encoding="utf-8"))


def verify_domain_journeys(domains: list[str] | None = None) -> dict:
    target_domains = domains or CORE_JOURNEY_DOMAINS
    router = read_json(IR_DIR / "router.json")
    all_page_ids = {r["pageId"] for r in router["routes"]}
    all_full_paths = {r["fullPath"] for r in router["routes"]}

    # Also collect known unregistered/legacy navigation targets explicitly present in contracts
    known_legacy_targets = set()
    for cp in CONTRACTS_DIR.glob("*.json"):
        c = read_json(cp)
        for nav in c.get("outboundNavigations") or []:
            tr = (nav.get("targetRaw") or "").strip().lstrip("'\"`").split("?", 1)[0].strip().rstrip("'\"`+")
            if tr.startswith("/"):
                known_legacy_targets.add(tr)

    # Collect known backend API paths from contracts for sanity
    known_api_paths = set()
    for cp in CONTRACTS_DIR.glob("*.json"):
        c = read_json(cp)
        for a in c.get("apiCalls") or []:
            np = a.get("normalizedPath")
            if np:
                known_api_paths.add(np)
                known_api_paths.add(np.replace("{*}", ""))

    results = []
    total_errors = 0

    for dom in target_domains:
        jpath = DOMAINS_DIR / dom / "JOURNEYS.md"
        ng = read_json(DOMAINS_DIR / dom / "nav-graph.json")
        dom_page_ids = {n["pageId"] for n in ng.get("nodes") or []}
        errors = []
        warnings = []

        if not jpath.is_file():
            errors.append({"code": "MISSING_JOURNEYS_FILE", "detail": str(jpath)})
            results.append({"domain": dom, "passed": False, "errors": errors, "warnings": warnings})
            total_errors += len(errors)
            continue

        text = jpath.read_text(encoding="utf-8")
        if len(text.strip()) < 800:
            errors.append({"code": "TOO_SHORT", "detail": f"len={len(text.strip())}"})
        if "```mermaid" not in text:
            errors.append({"code": "MISSING_MERMAID_DIAGRAM", "detail": "Expected at least one mermaid flowchart"})

        # 1) Verify every relative markdown link exists on disk & collect linked domain pageIds
        link_count = 0
        cited_dom_pages = set()
        for m in LINK_RE.finditer(text):
            href = m.group(1).strip()
            if href.startswith(("http://", "https://", "#", "mailto:")):
                continue
            link_count += 1
            clean_href = href.split("#", 1)[0]
            target_p = (jpath.parent / clean_href).resolve()
            if not target_p.exists():
                errors.append({"code": "BROKEN_LINK", "detail": f"Link target not found: {href} -> {target_p}"})
            elif target_p.suffix == ".md" and target_p.stem in dom_page_ids:
                cited_dom_pages.add(target_p.stem)

        # 2) Verify backtick-cited pageIds (pattern: domain__xxx) and frontend routes
        for m in CODE_TOKEN_RE.finditer(text):
            tok = m.group(1).strip()
            if "__" in tok and not tok.startswith("comp__") and " " not in tok and "/" not in tok and "#" not in tok:
                # Looks like a pageId (excluding callIds like page__c001__fn)
                if "__c" in tok and re.search(r"__c\d{3}__", tok):
                    continue
                if tok not in all_page_ids:
                    errors.append({"code": "UNKNOWN_PAGE_ID", "detail": f"Cited pageId `{tok}` not in router.json"})
                elif tok in dom_page_ids:
                    cited_dom_pages.add(tok)
            elif tok.startswith("/") and " " not in tok and not tok.startswith(("/admin/", "/server/", "/resource/", "/qr/", "/api/")):
                base_route = tok.split("?", 1)[0].rstrip("/") or "/"
                if base_route.endswith("/*") or "{" in base_route or ":" in base_route:
                    continue
                if base_route not in all_full_paths and base_route not in known_legacy_targets:
                    errors.append({"code": "UNKNOWN_ROUTE_PATH", "detail": f"Cited route `{tok}` not in router.json or known outboundNavigations"})

        if len(cited_dom_pages) < min(4, len(dom_page_ids)):
            errors.append({"code": "LOW_DOMAIN_PAGE_COVERAGE", "detail": f"Only cited {len(cited_dom_pages)} domain pageIds"})

        passed = len(errors) == 0
        total_errors += len(errors)
        results.append({
            "domain": dom,
            "passed": passed,
            "chars": len(text),
            "linksVerified": link_count,
            "domainPageIdsCited": len(cited_dom_pages),
            "domainPageIdsTotal": len(dom_page_ids),
            "errors": errors,
            "warnings": warnings,
        })

    return {
        "passed": total_errors == 0 and all(r["passed"] for r in results),
        "domainsChecked": len(results),
        "domainsPassed": sum(1 for r in results if r["passed"]),
        "totalErrors": total_errors,
        "results": results,
    }


def main():
    ap = argparse.ArgumentParser(description="Verify Phase 4 Top-6 core domain JOURNEYS.md documents")
    ap.add_argument("--strict", action="store_true", help="Exit non-zero if any journey doc fails")
    ap.add_argument("--report", type=Path, help="Optional JSON report output path")
    args = ap.parse_args()

    res = verify_domain_journeys()
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(res, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(res, ensure_ascii=False, indent=2))
    if args.strict and not res["passed"]:
        sys.exit(1)


if __name__ == "__main__":
    main()
