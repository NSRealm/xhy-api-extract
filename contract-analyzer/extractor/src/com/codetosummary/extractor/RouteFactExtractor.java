package com.codetosummary.extractor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.dom.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 按服务抽取：Controller / FeignClient / ControllerAdvice 的声明与返回事实，以及入参/出参引用到的项目内及二进制父类类型目录。
 * 原始源码用于解析 AST（保证行号精确），Delombok 镜像置于 sourcepath 前置以解析 Lombok 合成方法。
 *
 * 用法:
 *   --service xhy-api --repo-root ../xhy-5.11/xhy --own-root xhy-api/src/main/java
 *   --source-roots a;b;c (相对 repo-root) --delombok-root .delombok-mirror
 *   --classpath-file cp.txt --output facts.json
 */
public class RouteFactExtractor {

    static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    static final Pattern ENTRY_HINT = Pattern.compile(
            "@(RestController|Controller|FeignClient|RestControllerAdvice|ControllerAdvice)\\b");
    static final Set<String> ENTRY_ANNS = new HashSet<>(Arrays.asList(
            "org.springframework.web.bind.annotation.RestController",
            "org.springframework.stereotype.Controller",
            "org.springframework.cloud.openfeign.FeignClient",
            "org.springframework.web.bind.annotation.RestControllerAdvice",
            "org.springframework.web.bind.annotation.ControllerAdvice"));

    Path repoRoot;
    Path delombokRoot;
    String service;
    String[] sourcepath;
    String[] classpath;
    Map<String, String> compilerOptions;
    /** 顶层类型 FQN -> 文件绝对路径（可见源码根内） */
    Map<String, Path> fqnIndex = new HashMap<>();
    List<Path> roots = new ArrayList<>();

    final List<Map<String, Object>> entries = new ArrayList<>();
    final Map<String, Map<String, Object>> types = new TreeMap<>();
    final Set<String> wantedTypes = new LinkedHashSet<>();
    final Set<String> emittedTypes = new HashSet<>();
    final Set<String> parsedFiles = new HashSet<>();
    final List<Map<String, Object>> diagnostics = new ArrayList<>();
    final Map<String, Integer> stats = new TreeMap<>();

    public static void main(String[] args) throws Exception {
        Map<String, String> a = new HashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) a.put(args[i].replaceFirst("^--", ""), args[i + 1]);
        RouteFactExtractor x = new RouteFactExtractor();
        x.run(a);
    }

    void run(Map<String, String> a) throws Exception {
        long t0 = System.currentTimeMillis();
        repoRoot = Paths.get(a.get("repo-root")).toAbsolutePath().normalize();
        if (a.containsKey("delombok-root") && !a.get("delombok-root").isBlank()) {
            Path dp = Paths.get(a.get("delombok-root")).toAbsolutePath().normalize();
            if (Files.isDirectory(dp)) delombokRoot = dp;
        }
        service = a.get("service");
        Path ownRoot = repoRoot.resolve(a.get("own-root")).normalize();
        List<String> relRoots = new ArrayList<>();
        for (String r : a.get("source-roots").split(";")) {
            if (r.isBlank()) continue;
            String normRel = r.trim().replace('\\', '/');
            Path p = repoRoot.resolve(normRel).normalize();
            if (Files.isDirectory(p)) {
                roots.add(p);
                relRoots.add(normRel);
            }
        }
        if (!roots.contains(ownRoot)) {
            roots.add(0, ownRoot);
            relRoots.add(0, rel(ownRoot));
        }

        // sourcepath: Delombok 镜像优先（解析外部依赖的 Lombok 合成方法），原始源码根兜底
        List<String> spList = new ArrayList<>();
        if (delombokRoot != null) {
            for (String relR : relRoots) {
                Path dp = delombokRoot.resolve(relR).normalize();
                if (Files.isDirectory(dp)) spList.add(dp.toString());
            }
        }
        for (Path p : roots) spList.add(p.toString());
        sourcepath = spList.stream().distinct().toArray(String[]::new);

        Path classpathFile = Paths.get(a.get("classpath-file")).toAbsolutePath();
        classpath = Files.readAllLines(classpathFile, StandardCharsets.UTF_8).stream()
                .flatMap(l -> Arrays.stream(l.split(";"))).map(String::trim)
                .filter(s -> s.endsWith(".jar"))
                .map(s -> {
                    Path jar = classpathFile.getParent().resolve(s).normalize();
                    return Files.exists(jar) ? jar : Paths.get(s).toAbsolutePath().normalize();
                })
                .filter(Files::exists).map(Path::toString).distinct().toArray(String[]::new);
        compilerOptions = JavaCore.getOptions();
        JavaCore.setComplianceOptions(JavaCore.VERSION_1_8, compilerOptions);

        // 1) 建立 FQN 索引，挑选入口候选文件
        List<Path> entryFiles = new ArrayList<>();
        for (Path root : roots) {
            try (Stream<Path> s = Files.walk(root)) {
                for (Path f : (Iterable<Path>) s.filter(p -> p.toString().endsWith(".java"))::iterator) {
                    String rel = root.relativize(f).toString().replace(File.separatorChar, '.');
                    fqnIndex.putIfAbsent(rel.substring(0, rel.length() - 5), f);
                    String text = new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
                    if (ENTRY_HINT.matcher(text).find()) entryFiles.add(f);
                }
            }
        }
        stats.put("visibleJavaFiles", fqnIndex.size());
        stats.put("entryCandidateFiles", entryFiles.size());
        stats.put("delombokActive", delombokRoot != null ? 1 : 0);

        // 2) 解析入口文件（与 DTO 批次隔离，保证 DTO 依赖从 Delombok 镜像绑定）
        parseBatch(entryFiles, true);

        // 3) 迭代解析被入参、出参、ResponseUtil/ApiResult 参数引用到的项目类型
        int pass = 0;
        while (pass++ < 12) {
            Set<Path> files = new LinkedHashSet<>();
            for (String fqn : new ArrayList<>(wantedTypes)) {
                if (emittedTypes.contains(fqn)) continue;
                Path f = locate(fqn);
                if (f != null && !parsedFiles.contains(f.toString())) files.add(f);
            }
            if (files.isEmpty()) break;
            parseBatch(new ArrayList<>(files), false);
        }
        stats.put("typePasses", pass);
        stats.put("typesEmitted", types.size());
        List<String> missing = wantedTypes.stream().filter(t -> !emittedTypes.contains(t)).sorted().collect(Collectors.toList());

        Path output = Paths.get(a.get("output")).toAbsolutePath().normalize();
        Path outputDir = output.getParent();
        Path sourceLocation = outputDir.getRoot().equals(repoRoot.getRoot())
                ? outputDir.relativize(repoRoot) : repoRoot;
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("schema", "route-facts/0.2");
        out.put("service", service);
        out.put("repoRoot", sourceLocation.toString().replace('\\', '/'));
        out.put("delombokActive", delombokRoot != null);
        out.put("ownRoot", rel(ownRoot));
        out.put("sourceRoots", roots.stream().map(this::rel).collect(Collectors.toList()));
        out.put("classpathJars", classpath.length);
        stats.put("elapsedMs", (int) (System.currentTimeMillis() - t0));
        out.put("stats", stats);
        out.put("entries", entries);
        out.put("types", types);
        out.put("unlocatedTypes", missing);
        out.put("diagnostics", diagnostics);
        Files.createDirectories(outputDir);
        MAPPER.writeValue(output.toFile(), out);
        System.out.printf("[%s] entries=%d types=%d files=%d elapsed=%dms%n", service, entries.size(), types.size(),
                parsedFiles.size(), System.currentTimeMillis() - t0);
    }

    Path locate(String fqn) {
        String f = fqn;
        while (true) {
            Path p = fqnIndex.get(f);
            if (p != null) return p;
            int i = f.lastIndexOf('.');
            if (i < 0) return null;
            f = f.substring(0, i);
        }
    }

    String rel(Path p) {
        return repoRoot.relativize(p.toAbsolutePath().normalize()).toString().replace('\\', '/');
    }

    void parseBatch(List<Path> files, boolean entryPass) {
        int chunk = 300;
        for (int s = 0; s < files.size(); s += chunk) {
            List<Path> part = files.subList(s, Math.min(files.size(), s + chunk));
            String[] paths = part.stream().map(Path::toString).toArray(String[]::new);
            String[] encs = new String[paths.length];
            Arrays.fill(encs, "UTF-8");
            String[] spEnc = new String[sourcepath.length];
            Arrays.fill(spEnc, "UTF-8");
            ASTParser parser = ASTParser.newParser(AST.JLS11);
            parser.setKind(ASTParser.K_COMPILATION_UNIT);
            parser.setCompilerOptions(compilerOptions);
            parser.setResolveBindings(true);
            parser.setBindingsRecovery(true);
            parser.setStatementsRecovery(true);
            parser.setEnvironment(classpath, sourcepath, spEnc, true);
            parser.createASTs(paths, encs, new String[0], new FileASTRequestor() {
                @Override
                public void acceptAST(String sourceFilePath, CompilationUnit cu) {
                    parsedFiles.add(Paths.get(sourceFilePath).toString());
                    try {
                        visitUnit(Paths.get(sourceFilePath), cu, entryPass);
                    } catch (RuntimeException e) {
                        Map<String, Object> d = new LinkedHashMap<>();
                        d.put("kind", "VISIT_ERROR");
                        d.put("file", rel(Paths.get(sourceFilePath)));
                        d.put("message", String.valueOf(e));
                        diagnostics.add(d);
                    }
                }
            }, null);
        }
    }

    String currentSource;

    void visitUnit(Path file, CompilationUnit cu, boolean entryPass) {
        String relFile = rel(file);
        try {
            currentSource = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            if (currentSource.startsWith("\uFEFF")) currentSource = currentSource.substring(1);
        } catch (Exception ex) {
            currentSource = null;
        }
        int problems = 0;
        for (org.eclipse.jdt.core.compiler.IProblem p : cu.getProblems()) if (p.isError()) problems++;
        if (problems > 0) inc("filesWithCompileErrors");
        cu.accept(new ASTVisitor() {
            @Override
            public boolean visit(TypeDeclaration td) {
                handleType(td, relFile, cu, entryPass);
                return true;
            }

            @Override
            public boolean visit(EnumDeclaration ed) {
                handleEnum(ed, relFile, cu);
                return true;
            }
        });
    }

    // ------------------------------------------------------------------ 入口类型

    void handleType(TypeDeclaration td, String relFile, CompilationUnit cu, boolean entryPass) {
        ITypeBinding tb = td.resolveBinding();
        if (tb == null) return;
        String fqn = binName(tb);
        String kind = null;
        for (IAnnotationBinding ab : tb.getAnnotations()) {
            String an = annFqn(ab);
            if (ENTRY_ANNS.contains(an)) {
                kind = an.endsWith("FeignClient") ? "feign" : an.endsWith("Advice") ? "advice" : "controller";
                break;
            }
        }
        if (kind != null && entryPass) {
            entries.add(entryFacts(td, tb, kind, relFile, cu));
            inc("entries." + kind);
        }
        if (wantedTypes.contains(fqn) && !emittedTypes.contains(fqn)) {
            types.put(fqn, typeFacts(td, tb, relFile, cu));
            emittedTypes.add(fqn);
        }
    }

    void handleEnum(EnumDeclaration ed, String relFile, CompilationUnit cu) {
        ITypeBinding tb = ed.resolveBinding();
        if (tb == null) return;
        String fqn = binName(tb);
        if (!wantedTypes.contains(fqn) || emittedTypes.contains(fqn)) return;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("kind", "enum");
        m.put("file", relFile);
        m.put("line", line(cu, ed));
        m.put("doc", doc(ed.getJavadoc()));
        m.put("annotations", anns(ed.modifiers(), cu));
        List<Map<String, Object>> consts = new ArrayList<>();
        for (Object o : ed.enumConstants()) {
            EnumConstantDeclaration ec = (EnumConstantDeclaration) o;
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("name", ec.getName().getIdentifier());
            c.put("args", ((List<?>) ec.arguments()).stream().map(Object::toString).collect(Collectors.toList()));
            c.put("doc", doc(ec.getJavadoc()));
            consts.add(c);
        }
        m.put("constants", consts);
        List<Map<String, Object>> getters = new ArrayList<>();
        for (Object bd : ed.bodyDeclarations()) {
            if (bd instanceof MethodDeclaration) {
                MethodDeclaration md = (MethodDeclaration) bd;
                List<Map<String, Object>> a = anns(md.modifiers(), cu);
                if (a.stream().anyMatch(x -> String.valueOf(x.get("fqn")).endsWith("JsonValue")))
                    getters.add(Map.of("name", md.getName().getIdentifier(), "annotations", a));
            }
        }
        m.put("jsonValueMethods", getters);
        types.put(fqn, m);
        emittedTypes.add(fqn);
    }

    Map<String, Object> entryFacts(TypeDeclaration td, ITypeBinding tb, String kind, String relFile, CompilationUnit cu) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("kind", kind);
        e.put("fqn", binName(tb));
        e.put("file", relFile);
        e.put("line", line(cu, td));
        e.put("isInterface", tb.isInterface());
        e.put("isAbstract", Modifier.isAbstract(tb.getModifiers()));
        e.put("doc", doc(td.getJavadoc()));
        e.put("annotations", anns(td.modifiers(), cu));
        e.put("metaAnnotations", metaAnns(tb));
        List<String> supers = new ArrayList<>();
        for (ITypeBinding s = tb.getSuperclass(); s != null && !"java.lang.Object".equals(s.getErasure().getQualifiedName()); s = s.getSuperclass())
            supers.add(s.getQualifiedName());
        e.put("superclasses", supers);
        e.put("interfaces", Arrays.stream(tb.getInterfaces()).map(ITypeBinding::getQualifiedName).collect(Collectors.toList()));
        List<Map<String, Object>> methods = new ArrayList<>();
        for (MethodDeclaration md : td.getMethods()) {
            if (md.isConstructor()) continue;
            methods.add(methodFacts(md, cu, relFile, kind));
        }
        e.put("methods", methods);
        // 父类/接口上声明、本类未覆盖的映射方法（Spring 会继承）
        List<Map<String, Object>> inherited = new ArrayList<>();
        Set<String> own = new HashSet<>();
        for (MethodDeclaration md : td.getMethods()) {
            IMethodBinding mb = md.resolveBinding();
            if (mb != null) own.add(sig(mb));
        }
        Deque<ITypeBinding> q = new ArrayDeque<>();
        if (tb.getSuperclass() != null) q.add(tb.getSuperclass());
        q.addAll(Arrays.asList(tb.getInterfaces()));
        Set<String> seen = new HashSet<>();
        while (!q.isEmpty()) {
            ITypeBinding s = q.poll();
            if (s == null || !seen.add(s.getErasure().getQualifiedName())) continue;
            if (s.getErasure().getQualifiedName().startsWith("java.")) continue;
            for (IMethodBinding mb : s.getDeclaredMethods()) {
                if (mb.isConstructor() || own.contains(sig(mb))) continue;
                boolean mapped = Arrays.stream(mb.getAnnotations()).anyMatch(ab -> annFqn(ab).startsWith("org.springframework.web.bind.annotation.") && annFqn(ab).endsWith("Mapping"));
                if (!mapped) continue;
                Map<String, Object> im = new LinkedHashMap<>();
                im.put("declaredIn", binName(s.getErasure()));
                im.put("name", mb.getName());
                im.put("signature", sig(mb));
                im.put("annotations", Arrays.stream(mb.getAnnotations()).map(this::annBinding).collect(Collectors.toList()));
                inherited.add(im);
                own.add(sig(mb));
            }
            if (s.getSuperclass() != null) q.add(s.getSuperclass());
            q.addAll(Arrays.asList(s.getInterfaces()));
        }
        e.put("inheritedMappedMethods", inherited);
        return e;
    }

    Map<String, Object> methodFacts(MethodDeclaration md, CompilationUnit cu, String relFile, String kind) {
        Map<String, Object> m = new LinkedHashMap<>();
        IMethodBinding mb = md.resolveBinding();
        m.put("name", md.getName().getIdentifier());
        m.put("signature", mb != null ? sig(mb) : md.getName().getIdentifier() + "(?)");
        m.put("bindingOk", mb != null && !mb.isRecovered());
        m.put("modifiers", modText(md.getModifiers()));
        int start = md.getStartPosition();
        m.put("line", cu.getLineNumber(start));
        m.put("endLine", cu.getLineNumber(start + md.getLength()));
        m.put("nameLine", cu.getLineNumber(md.getName().getStartPosition()));
        m.put("doc", doc(md.getJavadoc()));
        m.put("annotations", anns(md.modifiers(), cu));
        Type rt = md.getReturnType2();
        Map<String, Object> ret = typeRef(rt == null ? null : rt.resolveBinding(), rt == null ? "void" : rt.toString(), 0);
        m.put("returnType", ret);
        List<Map<String, Object>> params = new ArrayList<>();
        int idx = 0;
        for (Object po : md.parameters()) {
            SingleVariableDeclaration svd = (SingleVariableDeclaration) po;
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("index", idx++);
            p.put("name", svd.getName().getIdentifier());
            ITypeBinding ptb = svd.getType().resolveBinding();
            if (svd.isVarargs() && ptb != null) ptb = ptb.createArrayType(1);
            p.put("type", typeRef(ptb, svd.getType().toString() + (svd.isVarargs() ? "[]" : ""), 0));
            p.put("annotations", anns(svd.modifiers(), cu));
            p.put("line", cu.getLineNumber(svd.getStartPosition()));
            params.add(p);
        }
        m.put("params", params);
        m.put("throws", ((List<?>) md.thrownExceptionTypes()).stream().map(Object::toString).collect(Collectors.toList()));

        if (md.getBody() != null && !"feign".equals(kind)) {
            List<Map<String, Object>> calls = new ArrayList<>();
            List<Map<String, Object>> returns = new ArrayList<>();
            List<Map<String, Object>> bodyThrows = new ArrayList<>();
            List<Map<String, Object>> headerOps = new ArrayList<>();
            Set<String> mapPutKeys = new LinkedHashSet<>();

            md.getBody().accept(new ASTVisitor() {
                @Override
                public boolean visit(MethodInvocation node) {
                    IMethodBinding cb = node.resolveMethodBinding();
                    Map<String, Object> c = new LinkedHashMap<>();
                    int ln = cu.getLineNumber(node.getStartPosition());
                    c.put("line", ln);
                    c.put("name", node.getName().getIdentifier());
                    String owner = null;
                    if (cb != null && cb.getDeclaringClass() != null && !cb.isRecovered()) {
                        owner = binName(cb.getDeclaringClass().getErasure());
                        c.put("owner", owner);
                        c.put("sig", sig(cb.getMethodDeclaration()));
                        c.put("ret", cb.getReturnType() == null ? null : cb.getReturnType().getQualifiedName());
                    } else {
                        c.put("owner", null);
                        c.put("expr", trunc(node.toString(), 160));
                    }
                    calls.add(c);

                    // 收集 HttpHeaders / HttpServletResponse 头设置
                    if (owner != null && (owner.equals("org.springframework.http.HttpHeaders")
                            || owner.equals("javax.servlet.http.HttpServletResponse")
                            || owner.equals("org.springframework.http.ResponseEntity.BodyBuilder")
                            || owner.equals("org.springframework.http.ResponseEntity.HeadersBuilder"))) {
                        String mn = node.getName().getIdentifier();
                        if (mn.startsWith("setContent") || mn.equals("setHeader") || mn.equals("addHeader") || mn.equals("contentType")) {
                            Map<String, Object> h = new LinkedHashMap<>();
                            h.put("line", ln);
                            h.put("method", mn);
                            h.put("args", extractArgSummaries(node.arguments()));
                            headerOps.add(h);
                        }
                    }

                    // 收集 AssertUtils.error(...)
                    if (owner != null && owner.endsWith("AssertUtils") && node.getName().getIdentifier().equals("error")) {
                        Map<String, Object> t = new LinkedHashMap<>();
                        t.put("line", ln);
                        t.put("via", "AssertUtils.error");
                        t.put("args", extractArgSummaries(node.arguments()));
                        bodyThrows.add(t);
                    }

                    // 收集 Map.put("constKey", ...) 提示
                    if ("put".equals(node.getName().getIdentifier()) && node.arguments().size() == 2) {
                        Object k0 = literalVal((Expression) node.arguments().get(0));
                        if (k0 instanceof String) mapPutKeys.add((String) k0);
                    }
                    return true;
                }

                @Override
                public boolean visit(ReturnStatement node) {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("line", cu.getLineNumber(node.getStartPosition()));
                    Expression expr = node.getExpression();
                    if (expr == null) {
                        r.put("expr", null);
                    } else {
                        r.put("expr", trunc(expr.toString(), 180));
                        ITypeBinding eb = expr.resolveTypeBinding();
                        r.put("resolvedType", typeRef(eb, eb != null ? eb.getQualifiedName() : expr.toString(), 0));
                        inspectReturnExpr(expr, r);
                    }
                    returns.add(r);
                    return true;
                }

                @Override
                public boolean visit(ThrowStatement node) {
                    Map<String, Object> t = new LinkedHashMap<>();
                    t.put("line", cu.getLineNumber(node.getStartPosition()));
                    t.put("via", "throw");
                    Expression expr = node.getExpression();
                    if (expr != null) {
                        ITypeBinding eb = expr.resolveTypeBinding();
                        t.put("exceptionType", eb != null ? binName(eb.getErasure()) : null);
                        t.put("expr", trunc(expr.toString(), 180));
                        if (expr instanceof ClassInstanceCreation) {
                            t.put("args", extractArgSummaries(((ClassInstanceCreation) expr).arguments()));
                        }
                    }
                    bodyThrows.add(t);
                    return true;
                }
            });
            m.put("calls", calls);
            m.put("returns", returns);
            if (!bodyThrows.isEmpty()) m.put("bodyThrows", bodyThrows);
            if (!headerOps.isEmpty()) m.put("responseHeaderOps", headerOps);
            if (!mapPutKeys.isEmpty()) m.put("mapPutKeys", new ArrayList<>(mapPutKeys));
        }
        return m;
    }

    void inspectReturnExpr(Expression expr, Map<String, Object> out) {
        if (expr instanceof ParenthesizedExpression) {
            inspectReturnExpr(((ParenthesizedExpression) expr).getExpression(), out);
            return;
        }
        if (expr instanceof ConditionalExpression) {
            ConditionalExpression ce = (ConditionalExpression) expr;
            List<Object> lits = new ArrayList<>();
            Object t = literalVal(ce.getThenExpression());
            Object f = literalVal(ce.getElseExpression());
            if (t != null) lits.add(t);
            if (f != null) lits.add(f);
            if (!lits.isEmpty()) out.put("literalValues", lits);
            List<Map<String, Object>> branches = new ArrayList<>();
            for (Expression br : new Expression[]{ce.getThenExpression(), ce.getElseExpression()}) {
                Map<String, Object> bm = new LinkedHashMap<>();
                bm.put("expr", trunc(br.toString(), 140));
                inspectReturnExpr(br, bm);
                branches.add(bm);
            }
            out.put("ternaryBranches", branches);
            return;
        }
        Object lit = literalVal(expr);
        if (lit != null) {
            out.put("literalValues", List.of(lit));
            return;
        }
        if (expr instanceof MethodInvocation) {
            MethodInvocation mi = (MethodInvocation) expr;
            IMethodBinding mb = mi.resolveMethodBinding();
            String owner = (mb != null && mb.getDeclaringClass() != null) ? binName(mb.getDeclaringClass().getErasure()) : null;
            if (owner != null && (owner.equals("com.shy.common.util.ResponseUtil") || owner.equals("com.shy.common.entity.ApiResult"))) {
                Map<String, Object> w = new LinkedHashMap<>();
                w.put("owner", owner.substring(owner.lastIndexOf('.') + 1));
                w.put("ownerFqn", owner);
                w.put("method", mi.getName().getIdentifier());
                w.put("sig", sig(mb.getMethodDeclaration()));
                List<Map<String, Object>> args = new ArrayList<>();
                for (Object ao : mi.arguments()) {
                    Expression ae = (Expression) ao;
                    Map<String, Object> am = new LinkedHashMap<>();
                    am.put("expr", trunc(ae.toString(), 120));
                    Object lv = literalVal(ae);
                    if (lv != null) am.put("literal", lv);
                    ITypeBinding ab = ae.resolveTypeBinding();
                    am.put("type", typeRef(ab, ab != null ? ab.getQualifiedName() : ae.toString(), 0));
                    args.add(am);
                }
                w.put("args", args);
                out.put("wrapper", w);
            } else if (owner != null && owner.startsWith("org.springframework.http.ResponseEntity")) {
                out.put("isResponseEntity", true);
                if ("body".equals(mi.getName().getIdentifier()) && mi.arguments().size() == 1) {
                    Expression bodyExpr = (Expression) mi.arguments().get(0);
                    ITypeBinding bb = bodyExpr.resolveTypeBinding();
                    out.put("entityBodyType", typeRef(bb, bb != null ? bb.getQualifiedName() : bodyExpr.toString(), 0));
                }
            }
        }
    }

    List<Map<String, Object>> extractArgSummaries(List<?> rawArgs) {
        List<Map<String, Object>> res = new ArrayList<>();
        for (Object o : rawArgs) {
            Expression e = (Expression) o;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("expr", trunc(e.toString(), 120));
            Object lv = literalVal(e);
            if (lv != null) m.put("literal", lv);
            res.add(m);
        }
        return res;
    }

    Object literalVal(Expression e) {
        if (e == null) return null;
        if (e instanceof StringLiteral) return ((StringLiteral) e).getLiteralValue();
        if (e instanceof BooleanLiteral) return ((BooleanLiteral) e).booleanValue();
        if (e instanceof NullLiteral) return null;
        if (e instanceof NumberLiteral) {
            String tok = ((NumberLiteral) e).getToken();
            try {
                if (tok.endsWith("L") || tok.endsWith("l")) return Long.parseLong(tok.substring(0, tok.length() - 1));
                if (tok.contains(".")) return Double.parseDouble(tok);
                return Integer.parseInt(tok);
            } catch (NumberFormatException ignored) {
                return tok;
            }
        }
        Object cv = e.resolveConstantExpressionValue();
        if (cv instanceof String || cv instanceof Number || cv instanceof Boolean) return cv;
        return null;
    }

    // ------------------------------------------------------------------ 类型目录

    Map<String, Object> typeFacts(TypeDeclaration td, ITypeBinding tb, String relFile, CompilationUnit cu) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("kind", tb.isInterface() ? "interface" : "class");
        m.put("file", relFile);
        m.put("line", line(cu, td));
        m.put("doc", doc(td.getJavadoc()));
        m.put("typeParameters", Arrays.stream(tb.getTypeParameters()).map(ITypeBinding::getName).collect(Collectors.toList()));
        m.put("annotations", anns(td.modifiers(), cu));
        ITypeBinding sup = tb.getSuperclass();
        if (sup != null && !"java.lang.Object".equals(sup.getErasure().getQualifiedName())) {
            m.put("superclass", typeRef(sup, sup.getQualifiedName(), 0));
            // 若父类来自外部 JAR（如 MyBatis-Plus Page<T> / PageHelper PageInfo<T>），自动抽取二进制父类定义
            emitBinaryTypeIfNeeded(sup.getErasure());
        }
        List<Map<String, Object>> fields = new ArrayList<>();
        for (FieldDeclaration fd : td.getFields()) {
            int mods = fd.getModifiers();
            if (Modifier.isStatic(mods)) continue;
            List<Map<String, Object>> fa = anns(fd.modifiers(), cu);
            String fdoc = doc(fd.getJavadoc());
            String trailing = trailingComment(cu, fd);
            for (Object fo : fd.fragments()) {
                VariableDeclarationFragment vf = (VariableDeclarationFragment) fo;
                Map<String, Object> f = new LinkedHashMap<>();
                f.put("name", vf.getName().getIdentifier());
                IVariableBinding vb = vf.resolveBinding();
                ITypeBinding ftb = vb != null ? vb.getType() : fd.getType().resolveBinding();
                f.put("type", typeRef(ftb, fd.getType().toString(), 0));
                f.put("modifiers", modText(mods));
                f.put("annotations", fa);
                f.put("doc", fdoc != null ? fdoc : trailing);
                f.put("initializer", vf.getInitializer() == null ? null : trunc(vf.getInitializer().toString(), 80));
                f.put("line", cu.getLineNumber(vf.getStartPosition()));
                fields.add(f);
            }
        }
        m.put("fields", fields);
        List<Map<String, Object>> accessors = new ArrayList<>();
        for (MethodDeclaration md : td.getMethods()) {
            String n = md.getName().getIdentifier();
            if (md.isConstructor() || Modifier.isStatic(md.getModifiers()) || !Modifier.isPublic(md.getModifiers())) continue;
            boolean getter = (n.startsWith("get") && n.length() > 3 || n.startsWith("is") && n.length() > 2) && md.parameters().isEmpty() && md.getReturnType2() != null && !"void".equals(md.getReturnType2().toString());
            boolean setter = n.startsWith("set") && n.length() > 3 && md.parameters().size() == 1;
            List<Map<String, Object>> a = anns(md.modifiers(), cu);
            boolean jsonAnn = a.stream().anyMatch(x -> String.valueOf(x.get("fqn")).matches(".*(Json\\w+|JSONField)$"));
            if (!getter && !setter && !jsonAnn) continue;
            Map<String, Object> g = new LinkedHashMap<>();
            g.put("name", n);
            g.put("kind", getter ? "getter" : setter ? "setter" : "other");
            Type rt = md.getReturnType2();
            if (getter) g.put("type", typeRef(rt.resolveBinding(), rt.toString(), 0));
            if (setter) {
                SingleVariableDeclaration p = (SingleVariableDeclaration) md.parameters().get(0);
                g.put("type", typeRef(p.getType().resolveBinding(), p.getType().toString(), 0));
            }
            g.put("annotations", a);
            g.put("line", cu.getLineNumber(md.getStartPosition()));
            accessors.add(g);
        }
        m.put("accessors", accessors);
        return m;
    }

    /** 抽取外部 JAR 类型的声明信息（如 Page<T>、PageInfo<T>），补齐 Jackson 继承属性推导。 */
    void emitBinaryTypeIfNeeded(ITypeBinding er) {
        if (er == null || er.isPrimitive() || er.isArray() || er.isTypeVariable()) return;
        String fqn = binName(er);
        if (fqn.startsWith("java.") || fqn.startsWith("javax.") || fqn.startsWith("sun.")) return;
        if (emittedTypes.contains(fqn) || locate(fqn) != null) return;
        emittedTypes.add(fqn);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("kind", er.isEnum() ? "enum" : er.isInterface() ? "interface" : "class");
        m.put("binary", true);
        m.put("typeParameters", Arrays.stream(er.getTypeParameters()).map(ITypeBinding::getName).collect(Collectors.toList()));
        m.put("annotations", Arrays.stream(er.getAnnotations()).map(this::annBinding).collect(Collectors.toList()));
        ITypeBinding sup = er.getSuperclass();
        if (sup != null && !"java.lang.Object".equals(sup.getErasure().getQualifiedName())) {
            m.put("superclass", typeRef(sup, sup.getQualifiedName(), 0));
            emitBinaryTypeIfNeeded(sup.getErasure());
        }
        List<Map<String, Object>> fields = new ArrayList<>();
        for (IVariableBinding fb : er.getDeclaredFields()) {
            if (Modifier.isStatic(fb.getModifiers()) || fb.isSynthetic()) continue;
            Map<String, Object> f = new LinkedHashMap<>();
            f.put("name", fb.getName());
            f.put("type", typeRef(fb.getType(), fb.getType().getQualifiedName(), 0));
            f.put("modifiers", modText(fb.getModifiers()));
            f.put("annotations", Arrays.stream(fb.getAnnotations()).map(this::annBinding).collect(Collectors.toList()));
            fields.add(f);
        }
        m.put("fields", fields);

        List<Map<String, Object>> accessors = new ArrayList<>();
        for (IMethodBinding mb : er.getDeclaredMethods()) {
            if (mb.isConstructor() || Modifier.isStatic(mb.getModifiers()) || !Modifier.isPublic(mb.getModifiers()) || mb.isSynthetic()) continue;
            String n = mb.getName();
            boolean getter = (n.startsWith("get") && n.length() > 3 || n.startsWith("is") && n.length() > 2)
                    && mb.getParameterTypes().length == 0
                    && mb.getReturnType() != null && !"void".equals(mb.getReturnType().getName());
            if (!getter) continue;
            Map<String, Object> g = new LinkedHashMap<>();
            g.put("name", n);
            g.put("kind", "getter");
            g.put("type", typeRef(mb.getReturnType(), mb.getReturnType().getQualifiedName(), 0));
            g.put("annotations", Arrays.stream(mb.getAnnotations()).map(this::annBinding).collect(Collectors.toList()));
            accessors.add(g);
        }
        m.put("accessors", accessors);
        types.put(fqn, m);
    }

    // ------------------------------------------------------------------ 工具

    Map<String, Object> typeRef(ITypeBinding b, String raw, int depth) {
        Map<String, Object> t = new LinkedHashMap<>();
        t.put("raw", raw);
        if (b == null) {
            t.put("status", "UNRESOLVED");
            return t;
        }
        t.put("qualified", b.getQualifiedName());
        t.put("erasure", b.isTypeVariable() ? b.getName() : binName(b.getErasure()));
        if (b.isRecovered()) t.put("status", "RECOVERED");
        else t.put("status", "RESOLVED");
        if (b.isTypeVariable()) t.put("typeVariable", true);
        if (b.isArray()) {
            t.put("isArray", true);
            if (depth < 5) t.put("elementType", typeRef(b.getElementType(), b.getElementType().getQualifiedName(), depth + 1));
        }
        if (b.isWildcardType() && b.getBound() != null && depth < 5) {
            t.put("bound", typeRef(b.getBound(), b.getBound().getQualifiedName(), depth + 1));
        }
        ITypeBinding[] targs = b.getTypeArguments();
        if (targs != null && targs.length > 0 && depth < 5) {
            List<Map<String, Object>> args = new ArrayList<>();
            for (ITypeBinding ta : targs) args.add(typeRef(ta, ta.getQualifiedName(), depth + 1));
            t.put("args", args);
        }
        want(b);
        return t;
    }

    void want(ITypeBinding b) {
        if (b == null) return;
        if (b.isArray()) { want(b.getElementType()); return; }
        if (b.isWildcardType()) { want(b.getBound()); return; }
        if (b.isTypeVariable() || b.isPrimitive()) return;
        for (ITypeBinding a : b.getTypeArguments()) want(a);
        ITypeBinding er = b.getErasure();
        String n = binName(er);
        if (er.isFromSource() || fqnIndex.containsKey(er.getQualifiedName())) {
            if (locate(n) != null || locate(er.getQualifiedName()) != null) wantedTypes.add(n);
        } else if (n.equals("com.baomidou.mybatisplus.extension.plugins.pagination.Page")
                || n.equals("com.github.pagehelper.PageInfo")
                || n.equals("org.springframework.data.domain.Page")) {
            emitBinaryTypeIfNeeded(er);
        }
    }

    List<Map<String, Object>> anns(List<?> modifiers, CompilationUnit cu) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object o : modifiers) {
            if (!(o instanceof Annotation)) continue;
            Annotation an = (Annotation) o;
            Map<String, Object> m = new LinkedHashMap<>();
            IAnnotationBinding ab = an.resolveAnnotationBinding();
            String simple = an.getTypeName().getFullyQualifiedName();
            m.put("name", simple.contains(".") ? simple.substring(simple.lastIndexOf('.') + 1) : simple);
            m.put("fqn", ab != null && ab.getAnnotationType() != null && !ab.getAnnotationType().isRecovered() ? annFqn(ab) : null);
            m.put("line", cu.getLineNumber(an.getStartPosition()));
            Map<String, Object> src = new LinkedHashMap<>();
            if (an instanceof SingleMemberAnnotation) src.put("value", ((SingleMemberAnnotation) an).getValue().toString());
            if (an instanceof NormalAnnotation) for (Object p : ((NormalAnnotation) an).values()) {
                MemberValuePair mvp = (MemberValuePair) p;
                src.put(mvp.getName().getIdentifier(), mvp.getValue().toString());
            }
            m.put("src", src);
            if (ab != null) {
                Map<String, Object> vals = new LinkedHashMap<>();
                for (IMemberValuePairBinding p : ab.getDeclaredMemberValuePairs()) vals.put(p.getName(), val(p.getValue()));
                m.put("values", vals);
            }
            list.add(m);
        }
        return list;
    }

    Map<String, Object> annBinding(IAnnotationBinding ab) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", ab.getName());
        m.put("fqn", annFqn(ab));
        Map<String, Object> vals = new LinkedHashMap<>();
        for (IMemberValuePairBinding p : ab.getDeclaredMemberValuePairs()) vals.put(p.getName(), val(p.getValue()));
        m.put("values", vals);
        return m;
    }

    List<Map<String, Object>> metaAnns(ITypeBinding tb) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (IAnnotationBinding ab : tb.getAnnotations()) {
            String f = annFqn(ab);
            if (f.startsWith("org.springframework.") || f.startsWith("java.") || f.startsWith("lombok.") || f.startsWith("io.swagger")) continue;
            ITypeBinding at = ab.getAnnotationType();
            if (at == null) continue;
            for (IAnnotationBinding meta : at.getAnnotations()) {
                Map<String, Object> m = annBinding(meta);
                m.put("via", f);
                list.add(m);
            }
        }
        return list;
    }

    Object val(Object v) {
        if (v == null) return null;
        if (v instanceof Object[]) return Arrays.stream((Object[]) v).map(this::val).collect(Collectors.toList());
        if (v instanceof ITypeBinding) return Map.of("class", binName((ITypeBinding) v));
        if (v instanceof IVariableBinding) {
            IVariableBinding vb = (IVariableBinding) v;
            return Map.of("enum", (vb.getDeclaringClass() != null ? binName(vb.getDeclaringClass()) + "." : "") + vb.getName());
        }
        if (v instanceof IAnnotationBinding) return annBinding((IAnnotationBinding) v);
        return v;
    }

    String annFqn(IAnnotationBinding ab) {
        ITypeBinding t = ab.getAnnotationType();
        return t == null ? ab.getName() : t.getQualifiedName();
    }

    static String binName(ITypeBinding tb) {
        String bn = tb.getBinaryName();
        if (bn != null && !bn.isEmpty()) return bn.replace('$', '.');
        return tb.getQualifiedName();
    }

    static String sig(IMethodBinding mb) {
        return mb.getName() + "(" + Arrays.stream(mb.getParameterTypes()).map(p -> p.getErasure().getQualifiedName()).collect(Collectors.joining(",")) + ")";
    }

    static String modText(int mods) {
        List<String> l = new ArrayList<>();
        if (Modifier.isPublic(mods)) l.add("public");
        if (Modifier.isProtected(mods)) l.add("protected");
        if (Modifier.isPrivate(mods)) l.add("private");
        if (Modifier.isStatic(mods)) l.add("static");
        if (Modifier.isAbstract(mods)) l.add("abstract");
        if (Modifier.isTransient(mods)) l.add("transient");
        if (Modifier.isFinal(mods)) l.add("final");
        return String.join(" ", l);
    }

    static int line(CompilationUnit cu, ASTNode n) {
        int pos = n.getStartPosition();
        if (n instanceof AbstractTypeDeclaration) pos = ((AbstractTypeDeclaration) n).getName().getStartPosition();
        return cu.getLineNumber(pos);
    }

    static String doc(Javadoc jd) {
        if (jd == null) return null;
        StringBuilder sb = new StringBuilder();
        for (Object t : jd.tags()) {
            TagElement te = (TagElement) t;
            String name = te.getTagName();
            StringBuilder part = new StringBuilder();
            for (Object f : te.fragments()) {
                if (f instanceof TextElement) part.append(((TextElement) f).getText());
                else if (f instanceof TagElement) part.append(f.toString());
                else part.append(f.toString()).append(' ');
            }
            String txt = part.toString().trim();
            if (name == null) sb.append(txt).append('\n');
            else if (name.equals("@param") || name.equals("@return") || name.equals("@apiNote") || name.equals("@description") || name.equals("@Description"))
                sb.append(name).append(' ').append(txt).append('\n');
        }
        String s = sb.toString().trim();
        return s.isEmpty() ? null : s;
    }

    String trailingComment(CompilationUnit cu, ASTNode node) {
        String src = currentSource;
        if (src == null) return null;
        int startLine = cu.getLineNumber(node.getStartPosition());
        int endLine = cu.getLineNumber(node.getStartPosition() + node.getLength());
        String above = null;
        for (Object c : cu.getCommentList()) {
            Comment cm = (Comment) c;
            if (cm.isDocComment()) continue;
            int cl = cu.getLineNumber(cm.getStartPosition());
            int ce = cu.getLineNumber(cm.getStartPosition() + cm.getLength());
            int s = cm.getStartPosition(), e = Math.min(src.length(), s + cm.getLength());
            if (s < 0 || s >= src.length()) continue;
            String txt = src.substring(s, e).replaceAll("^/[/*]+|\\*+/$", "").replaceAll("(?m)^\\s*\\*", "").trim();
            if (cl == endLine && s > node.getStartPosition()) return txt;
            if (ce == startLine - 1) above = txt;
        }
        return above;
    }

    static String trunc(String s, int n) {
        s = s.replaceAll("\\s+", " ");
        return s.length() <= n ? s : s.substring(0, n) + "...";
    }

    void inc(String k) {
        stats.merge(k, 1, Integer::sum);
    }
}
