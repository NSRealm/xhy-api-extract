import os
import re
import json
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
ROOT = BASE.parent / "xhy-5.11" / "xhy"

def strip_ns(tag):
    return tag.split("}", 1)[-1] if "}" in tag else tag

def find_child(elem, name):
    for c in elem:
        if strip_ns(c.tag) == name:
            return c
    return None

def find_children(elem, name):
    return [c for c in elem if strip_ns(c.tag) == name]

def text_of(elem, name, default=""):
    c = find_child(elem, name)
    return c.text.strip() if c is not None and c.text else default

def audit_poms():
    modules = {}
    repos = []
    private_or_system_deps = []
    annotation_processors = []
    internal_artifacts = set()
    pom_files = sorted(ROOT.rglob("pom.xml"))

    parsed = []
    for p in pom_files:
        tree = ET.parse(p)
        root = tree.getroot()
        art = text_of(root, "artifactId")
        grp = text_of(root, "groupId")
        parent = find_child(root, "parent")
        if not grp and parent is not None:
            grp = text_of(parent, "groupId")
        internal_artifacts.add(art)
        parsed.append((p, root, grp, art))

    for p, root, grp, art in parsed:
        rel = str(p.relative_to(ROOT))
        deps = []
        internal_deps = []
        ext_deps = []
        deps_elem = find_child(root, "dependencies")
        if deps_elem is not None:
            for d in find_children(deps_elem, "dependency"):
                dg = text_of(d, "groupId")
                da = text_of(d, "artifactId")
                dv = text_of(d, "version")
                ds = text_of(d, "scope")
                sys_path = text_of(d, "systemPath")
                deps.append((dg, da, dv, ds))
                if da in internal_artifacts or dg == "com.zp":
                    internal_deps.append(f"{dg}:{da}")
                else:
                    ext_deps.append(f"{dg}:{da}:{dv}")
                if ds == "system" or sys_path or dg.startswith("com.zp") or "huifu" in dg.lower() or "dg" in da.lower() or "kayak" in da.lower():
                    private_or_system_deps.append({
                        "module": art, "groupId": dg, "artifactId": da,
                        "version": dv, "scope": ds, "systemPath": sys_path
                    })
                if any(k in da.lower() for k in ["lombok", "mapstruct", "querydsl", "processor", "apt"]):
                    annotation_processors.append({
                        "module": art, "source": "dependency", "groupId": dg, "artifactId": da, "version": dv
                    })

        # repositories
        for rblock_name in ["repositories", "pluginRepositories"]:
            rb = find_child(root, rblock_name)
            if rb is not None:
                for r in find_children(rb, "repository") + find_children(rb, "pluginRepository"):
                    repos.append({
                        "module": art, "type": rblock_name,
                        "id": text_of(r, "id"), "url": text_of(r, "url")
                    })

        # plugins & annotationProcessorPaths
        build = find_child(root, "build")
        if build is not None:
            plugins = find_child(build, "plugins")
            if plugins is not None:
                for pl in find_children(plugins, "plugin"):
                    pa = text_of(pl, "artifactId")
                    pg = text_of(pl, "groupId")
                    cfg = find_child(pl, "configuration")
                    if cfg is not None:
                        xml_str = ET.tostring(cfg, encoding="unicode")
                        if "annotationProcessor" in xml_str or "mapstruct" in xml_str.lower() or "lombok" in xml_str.lower():
                            annotation_processors.append({
                                "module": art, "source": f"plugin:{pg}:{pa}", "detail": xml_str[:300]
                            })

        # src java counts
        src_main = p.parent / "src" / "main" / "java"
        src_test = p.parent / "src" / "test" / "java"
        res_main = p.parent / "src" / "main" / "resources"
        java_main_cnt = sum(1 for _ in src_main.rglob("*.java")) if src_main.exists() else 0
        java_test_cnt = sum(1 for _ in src_test.rglob("*.java")) if src_test.exists() else 0
        xml_mapper_cnt = sum(1 for _ in res_main.rglob("*.xml")) if res_main.exists() else 0

        modules[art] = {
            "pom": rel,
            "groupId": grp,
            "java_main": java_main_cnt,
            "java_test": java_test_cnt,
            "resources_xml": xml_mapper_cnt,
            "internal_deps": sorted(set(internal_deps)),
            "ext_dep_count": len(ext_deps),
        }

    return {
        "module_count": len(modules),
        "modules": modules,
        "repositories": repos,
        "private_or_special_deps": private_or_system_deps,
        "annotation_processors": annotation_processors,
    }

def audit_java_features():
    lombok_annotations = Counter()
    lombok_files = 0
    total_java = 0
    controllers_by_mod = Counter()
    mappings_by_mod = Counter()
    feigns = []
    mapstruct_files = 0
    generic_bases = Counter()
    jdk_features = Counter()

    lombok_ann_re = re.compile(r"@(Data|Getter|Setter|Builder|SuperBuilder|Slf4j|Log4j2|AllArgsConstructor|NoArgsConstructor|RequiredArgsConstructor|Accessors|EqualsAndHashCode|ToString|Value|With|SneakyThrows|Cleanup|Synchronized|Delegate|FieldNameConstants)\b")
    ctrl_re = re.compile(r"@(Rest)?Controller\b")
    map_re = re.compile(r"@(Request|Get|Post|Put|Delete|Patch)Mapping\b")
    feign_re = re.compile(r"@FeignClient\b")

    for jf in ROOT.rglob("*.java"):
        rel = jf.relative_to(ROOT)
        if "src\\test\\" in str(rel) or "/src/test/" in str(rel):
            continue
        total_java += 1
        top_mod = rel.parts[0]
        try:
            text = jf.read_text(encoding="utf-8", errors="ignore")
        except Exception:
            continue

        if "import lombok." in text:
            lombok_files += 1
            for m in lombok_ann_re.finditer(text):
                lombok_annotations[m.group(1)] += 1

        if "org.mapstruct" in text:
            mapstruct_files += 1

        if ctrl_re.search(text):
            controllers_by_mod[top_mod] += 1
            mappings_by_mod[top_mod] += len(map_re.findall(text))

        if feign_re.search(text):
            feigns.append(str(rel))

        # Check JDK 8 vs 11+ syntax (var, record, switch expr)
        if re.search(r"\bpublic\s+record\s+\w+", text):
            jdk_features["record"] += 1

    return {
        "total_main_java": total_java,
        "lombok_files": lombok_files,
        "lombok_annotations": dict(lombok_annotations.most_common()),
        "mapstruct_files": mapstruct_files,
        "controllers_by_module": dict(controllers_by_mod),
        "controller_mappings_by_module": dict(mappings_by_mod),
        "feign_clients": sorted(feigns),
        "jdk11_plus_syntax": dict(jdk_features),
    }

def main():
    report = {
        "poms": audit_poms(),
        "java_features": audit_java_features(),
    }
    out_path = BASE / "reports" / "xhy-5.11-env-audit.json"
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Saved audit report to {out_path}")
    print("\n--- SUMMARY ---")
    print("Total main java files:", report["java_features"]["total_main_java"])
    print("Lombok files:", report["java_features"]["lombok_files"])
    print("Lombok annotations:", report["java_features"]["lombok_annotations"])
    print("MapStruct files:", report["java_features"]["mapstruct_files"])
    print("Controllers by module:", report["java_features"]["controllers_by_module"])
    print("Controller mappings by module:", report["java_features"]["controller_mappings_by_module"])
    print("Feign clients count:", len(report["java_features"]["feign_clients"]))
    print("Repositories declared in poms:", report["poms"]["repositories"])
    print("Annotation processors:", report["poms"]["annotation_processors"])
    print("Private/special deps:", report["poms"]["private_or_special_deps"])

if __name__ == "__main__":
    main()
