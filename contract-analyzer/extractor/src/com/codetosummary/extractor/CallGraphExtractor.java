package com.codetosummary.extractor;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.dom.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 按服务抽取行为调用图事实（call-graph/0.1）：
 * 从 Controller 出发按需迭代展开项目内 Service / Impl / Dao / Mapper / Component / Helper 方法体，
 * 记录调用边（含所在分支条件）、显式抛异常与 AssertUtils、事务/异步/事件注解、实体与表名映射、以及精确源码行范围（供切片）。
 *
 * 原始源码用于解析 AST（保证行号精确），Delombok 镜像置于 sourcepath 前置以解析 DTO getter/builder，
 * 且不将 DTO/Entity 加入解析批次，避免 Lombok 遮蔽。
 */
public class CallGraphExtractor {

    static final ObjectMapper MAPPER = new ObjectMapper();
    static final Pattern CTRL_HINT = Pattern.compile("@(RestController|Controller)\\b");
    static final Pattern BEAN_HINT = Pattern.compile("@(Service|Component|Repository|Mapper|RestController|Controller|FeignClient)\\b");
    static final Pattern TABLE_NAME_PAT = Pattern.compile("@TableName\\s*\\(\\s*(?:value\\s*=\\s*)?\"([^\"]+)\"");
    static final Pattern JPA_TABLE_PAT = Pattern.compile("@Table\\s*\\(\\s*name\\s*=\\s*\"([^\"]+)\"");
    static final Pattern IMPLEMENTS_PAT = Pattern.compile("\\bclass\\s+(\\w+)(?:<[^>]+>)?(?:\\s+extends\\s+([\\w.$]+)(?:<[^>]+>)?)?(?:\\s+implements\\s+([^{]+))?\\s*\\{");
    static final Pattern IMPORT_PAT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+);$", Pattern.MULTILINE);
    static final Pattern PACKAGE_PAT = Pattern.compile("^package\\s+([\\w.]+);$", Pattern.MULTILINE);

    static final Set<String> TRACKED_METHOD_ANNS = Set.of(
            "Transactional", "Async", "EventListener", "TransactionalEventListener",
            "DataSource", "Cacheable", "CacheEvict", "CachePut", "Scheduled",
            "Idempotent", "AdminPerm", "RoleLimit", "AdminOperateLog", "AuditOperate",
            "OpLogAnnotation", "NeedSecCheck", "SecCheck", "TokenRateLimit", "DesensitizationData"
    );

    Path repoRoot;
    Path delombokRoot;
    String service;
    String[] sourcepath;
    String[] classpath;
    Map<String, String> compilerOptions;

    List<Path> roots = new ArrayList<>();
    Map<String, Path> fqnIndex = new HashMap<>();
    /** 实体 FQN -> 数据库表名（来自 @TableName / @Table） */
    Map<String, String> entityTables = new TreeMap<>();
    /** 接口/父类 FQN -> 具体实现类 FQN 列表 */
    Map<String, List<String>> implIndex = new TreeMap<>();
    /** 类 FQN -> 元数据与方法列表 */
    Map<String, Map<String, Object>> classes = new TreeMap<>();

    Set<String> wantedClasses = new LinkedHashSet<>();
    Set<String> parsedFiles = new HashSet<>();
    List<Map<String, Object>> diagnostics = new ArrayList<>();
    Map<String, Integer> stats = new TreeMap<>();

    public static void main(String[] args) throws Exception {
        Map<String, String> a = new HashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) a.put(args[i].replaceFirst("^--", ""), args[i + 1]);
        new CallGraphExtractor().run(a);
    }

    void run(Map<String, String> a) throws Exception {
        long t0 = System.currentTimeMillis();
        repoRoot = Paths.get(a.get("repo-root")).toAbsolutePath().normalize();
        if (a.containsKey("delombok-root") && !a.get("delombok-root").isBlank()) {
            Path dp = Paths.get(a.get("delombok-root")).toAbsolutePath().normalize();
            if (Files.isDirectory(dp)) delombokRoot = dp;
        }
        service = a.get("service");
        int maxDepth = Integer.parseInt(a.getOrDefault("max-depth", "5"));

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

        // Pass 0: 快速扫描可见源码根，建立 FQN 索引、实体->表名映射、接口->实现索引、Controller 种子集
        List<Path> controllerFiles = new ArrayList<>();
        Map<String, String> simpleToFqnUnique = new HashMap<>();
        List<String[]> rawImplPairs = new ArrayList<>(); // [implFqn, targetSimpleOrFqn, pkg, importsJoined]

        for (Path root : roots) {
            try (Stream<Path> s = Files.walk(root)) {
                for (Path f : (Iterable<Path>) s.filter(p -> p.toString().endsWith(".java"))::iterator) {
                    String relDot = root.relativize(f).toString().replace(File.separatorChar, '.');
                    String fqn = relDot.substring(0, relDot.length() - 5);
                    if (fqnIndex.containsKey(fqn)) continue;
                    fqnIndex.put(fqn, f);
                    String simple = fqn.substring(fqn.lastIndexOf('.') + 1);
                    simpleToFqnUnique.merge(simple, fqn, (old, nw) -> "*");

                    String text = new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
                    // 实体表名
                    Matcher tm = TABLE_NAME_PAT.matcher(text);
                    if (tm.find()) entityTables.put(fqn, tm.group(1));
                    else {
                        Matcher jm = JPA_TABLE_PAT.matcher(text);
                        if (jm.find()) entityTables.put(fqn, jm.group(1));
                    }
                    // Controller 种子
                    if (CTRL_HINT.matcher(text).find()) {
                        controllerFiles.add(f);
                        wantedClasses.add(fqn);
                    }
                    // 实现类粗索引（供接口调用自动追到 Impl）
                    if (BEAN_HINT.matcher(text).find() || simple.endsWith("Impl") || simple.endsWith("Dao") || simple.endsWith("Service")) {
                        Matcher cm = IMPLEMENTS_PAT.matcher(text);
                        if (cm.find()) {
                            String pkg = fqn.contains(".") ? fqn.substring(0, fqn.lastIndexOf('.')) : "";
                            Map<String, String> impMap = new HashMap<>();
                            Matcher im = IMPORT_PAT.matcher(text);
                            while (im.find()) {
                                String imp = im.group(1);
                                if (!imp.endsWith(".*")) impMap.put(imp.substring(imp.lastIndexOf('.') + 1), imp);
                            }
                            String impls = cm.group(3);
                            if (impls != null) {
                                for (String raw : impls.split(",")) {
                                    String clean = raw.replaceAll("<.*>", "").trim();
                                    if (clean.isEmpty()) continue;
                                    String resolved = impMap.getOrDefault(clean, clean.contains(".") ? clean : pkg + "." + clean);
                                    rawImplPairs.add(new String[]{fqn, clean, resolved});
                                }
                            }
                        }
                    }
                }
            }
        }
        // 归一接口->实现索引
        for (String[] pair : rawImplPairs) {
            String implFqn = pair[0], simpleTarget = pair[1], guessed = pair[2];
            String target = fqnIndex.containsKey(guessed) ? guessed
                    : (simpleToFqnUnique.containsKey(simpleTarget) && !"*".equals(simpleToFqnUnique.get(simpleTarget))
                    ? simpleToFqnUnique.get(simpleTarget) : guessed);
            implIndex.computeIfAbsent(target, k -> new ArrayList<>());
            if (!implIndex.get(target).contains(implFqn)) implIndex.get(target).add(implFqn);
        }

        stats.put("visibleJavaFiles", fqnIndex.size());
        stats.put("entityTables", entityTables.size());
        stats.put("controllerSeedFiles", controllerFiles.size());

        // Pass 1: 解析所有 Controller
        parseBatch(controllerFiles);

        // Pass 2..maxDepth: 沿调用图逐层展开项目内 Service / Impl / Dao / Mapper / Component / Helper
        for (int depth = 1; depth <= maxDepth; depth++) {
            Set<Path> nextFiles = new LinkedHashSet<>();
            for (String fqn : new ArrayList<>(wantedClasses)) {
                if (classes.containsKey(fqn)) continue;
                if (isLikelyDtoOrEntity(fqn)) continue;
                Path f = locate(fqn);
                if (f != null && !parsedFiles.contains(f.toString())) nextFiles.add(f);
                // 若是接口，同时拉入其实现类
                for (String impl : implIndex.getOrDefault(fqn, Collections.emptyList())) {
                    if (classes.containsKey(impl)) continue;
                    Path fi = locate(impl);
                    if (fi != null && !parsedFiles.contains(fi.toString())) nextFiles.add(fi);
                }
            }
            if (nextFiles.isEmpty()) break;
            stats.put("depth" + depth + "Files", nextFiles.size());
            parseBatch(new ArrayList<>(nextFiles));
        }

        stats.put("classesEmitted", classes.size());
        stats.put("filesParsed", parsedFiles.size());
        stats.put("elapsedMs", (int) (System.currentTimeMillis() - t0));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("schema", "call-graph/0.1");
        out.put("service", service);
        out.put("delombokActive", delombokRoot != null);
        out.put("stats", stats);
        out.put("entityTables", entityTables);
        out.put("implIndex", implIndex);
        out.put("classes", classes);
        out.put("diagnostics", diagnostics);

        Path o = Paths.get(a.get("output"));
        Files.createDirectories(o.toAbsolutePath().getParent());
        MAPPER.writeValue(o.toFile(), out);
        System.out.printf("[callgraph:%s] classes=%d files=%d tables=%d elapsed=%dms%n",
                service, classes.size(), parsedFiles.size(), entityTables.size(), System.currentTimeMillis() - t0);
    }

    /** 跳过纯 DTO/VO/BO/Entity/Enum 类，防止将其混入解析批次遮蔽 Delombok 镜像，且避免无意义的 getter 展开 */
    boolean isLikelyDtoOrEntity(String fqn) {
        if (entityTables.containsKey(fqn)) return true;
        String lower = fqn.toLowerCase(Locale.ROOT);
        if (lower.contains(".entity.") || lower.contains(".domain.") || lower.contains(".model.")
                || lower.contains(".dto.") || lower.contains(".vo.") || lower.contains(".bo.")
                || lower.contains(".po.") || lower.contains(".qo.") || lower.contains(".param.")
                || lower.contains(".enums.") || lower.contains(".constant.")) {
            // 但保留 Service / Dao / Mapper / Manager / Helper / Converter
            String simple = fqn.substring(fqn.lastIndexOf('.') + 1);
            return !(simple.endsWith("Service") || simple.endsWith("ServiceImpl")
                    || simple.endsWith("Dao") || simple.endsWith("DaoImpl")
                    || simple.endsWith("Mapper") || simple.endsWith("Manager")
                    || simple.endsWith("Helper") || simple.endsWith("Util") || simple.endsWith("Utils"));
        }
        return false;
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

    void parseBatch(List<Path> files) {
        int chunk = 250;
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
                        visitUnit(Paths.get(sourceFilePath), cu);
                    } catch (RuntimeException e) {
                        diagnostics.add(Map.of("kind", "VISIT_ERROR", "file", rel(Paths.get(sourceFilePath)), "message", String.valueOf(e)));
                    }
                }
            }, null);
        }
    }

    void visitUnit(Path file, CompilationUnit cu) {
        String relFile = rel(file);
        cu.accept(new ASTVisitor() {
            @Override
            public boolean visit(TypeDeclaration td) {
                ITypeBinding tb = td.resolveBinding();
                if (tb == null) return true;
                String fqn = binName(tb);
                if (classes.containsKey(fqn)) return true;
                classes.put(fqn, extractClass(td, tb, relFile, cu));
                return true;
            }
        });
    }

    Map<String, Object> extractClass(TypeDeclaration td, ITypeBinding tb, String relFile, CompilationUnit cu) {
        Map<String, Object> cls = new LinkedHashMap<>();
        String fqn = binName(tb);
        cls.put("fqn", fqn);
        cls.put("file", relFile);
        cls.put("line", cu.getLineNumber(td.getName().getStartPosition()));
        cls.put("isInterface", tb.isInterface());

        List<String> annNames = new ArrayList<>();
        for (IAnnotationBinding ab : tb.getAnnotations()) {
            String n = ab.getName();
            annNames.add(n);
        }
        cls.put("annotations", annNames);
        cls.put("kind", classifyKind(fqn, tb, annNames));

        List<String> ifaces = new ArrayList<>();
        for (ITypeBinding itf : tb.getInterfaces()) {
            String er = binName(itf.getErasure());
            ifaces.add(er);
            // 同步补全准确的 JDT 接口->实现索引
            if (!tb.isInterface() && !er.startsWith("java.")) {
                implIndex.computeIfAbsent(er, k -> new ArrayList<>());
                if (!implIndex.get(er).contains(fqn)) implIndex.get(er).add(fqn);
            }
        }
        if (!ifaces.isEmpty()) cls.put("interfaces", ifaces);

        ITypeBinding sup = tb.getSuperclass();
        if (sup != null && !"java.lang.Object".equals(sup.getErasure().getQualifiedName())) {
            String supEr = binName(sup.getErasure());
            cls.put("superclass", supEr);
            if (!tb.isInterface() && !supEr.startsWith("java.") && fqnIndex.containsKey(supEr)) {
                implIndex.computeIfAbsent(supEr, k -> new ArrayList<>());
                if (!implIndex.get(supEr).contains(fqn)) implIndex.get(supEr).add(fqn);
            }
        }

        // 探测 MyBatis-Plus / tk.mybatis 的 Entity 与 Mapper 绑定
        String entityFqn = detectEntityType(tb);
        if (entityFqn != null) {
            cls.put("entityType", entityFqn);
            String tbl = entityTables.get(entityFqn);
            if (tbl != null) cls.put("tableName", tbl);
        }
        String mapperFqn = detectServiceImplMapper(tb);
        if (mapperFqn != null) cls.put("mapperType", mapperFqn);

        // 方法明细
        Map<String, Map<String, Object>> methods = new LinkedHashMap<>();
        for (MethodDeclaration md : td.getMethods()) {
            if (md.isConstructor()) continue;
            IMethodBinding mb = md.resolveBinding();
            String sigStr = mb != null ? sig(mb) : md.getName().getIdentifier() + "(" + md.parameters().size() + "?)";
            methods.put(sigStr, extractMethod(md, mb, sigStr, cu));
        }
        cls.put("methods", methods);
        return cls;
    }

    String classifyKind(String fqn, ITypeBinding tb, List<String> anns) {
        if (anns.contains("RestController") || anns.contains("Controller")) return "controller";
        if (anns.contains("FeignClient")) return "feign";
        if (anns.contains("Mapper")) return "mapper";
        if (anns.contains("Service")) return "service";
        if (anns.contains("Repository")) return "dao";
        String simple = fqn.substring(fqn.lastIndexOf('.') + 1);
        if (simple.endsWith("Mapper")) return "mapper";
        if (simple.endsWith("Dao") || simple.endsWith("DaoImpl")) return "dao";
        if (simple.endsWith("Service") || simple.endsWith("ServiceImpl")) return "service";
        if (anns.contains("Component")) return "component";
        return "other";
    }

    String detectEntityType(ITypeBinding tb) {
        Deque<ITypeBinding> q = new ArrayDeque<>();
        q.add(tb);
        Set<String> seen = new HashSet<>();
        while (!q.isEmpty()) {
            ITypeBinding cur = q.poll();
            if (cur == null || !seen.add(cur.getQualifiedName())) continue;
            String er = cur.getErasure().getQualifiedName();
            ITypeBinding[] args = cur.getTypeArguments();
            if (er.equals("com.baomidou.mybatisplus.extension.service.impl.ServiceImpl") && args.length >= 2) {
                return binName(args[1].getErasure());
            }
            if ((er.equals("com.baomidou.mybatisplus.extension.service.IService")
                    || er.equals("com.baomidou.mybatisplus.core.mapper.BaseMapper")
                    || er.equals("tk.mybatis.mapper.common.Mapper")
                    || er.equals("tk.mybatis.mapper.common.BaseMapper")
                    || er.endsWith("MyMapper")) && args.length >= 1) {
                return binName(args[0].getErasure());
            }
            if (cur.getSuperclass() != null) q.add(cur.getSuperclass());
            q.addAll(Arrays.asList(cur.getInterfaces()));
        }
        return null;
    }

    String detectServiceImplMapper(ITypeBinding tb) {
        for (ITypeBinding cur = tb; cur != null; cur = cur.getSuperclass()) {
            String er = cur.getErasure().getQualifiedName();
            if (er.equals("com.baomidou.mybatisplus.extension.service.impl.ServiceImpl")) {
                ITypeBinding[] args = cur.getTypeArguments();
                if (args.length >= 1) return binName(args[0].getErasure());
            }
        }
        return null;
    }

    Map<String, Object> extractMethod(MethodDeclaration md, IMethodBinding mb, String sigStr, CompilationUnit cu) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", md.getName().getIdentifier());
        m.put("sig", sigStr);
        int start = md.getStartPosition();
        m.put("startLine", cu.getLineNumber(start));
        m.put("endLine", cu.getLineNumber(start + md.getLength()));
        m.put("nameLine", cu.getLineNumber(md.getName().getStartPosition()));

        // 关注的注解（事务、异步、事件、数据源、缓存、切面）
        List<Map<String, Object>> trackedAnns = new ArrayList<>();
        for (Object o : md.modifiers()) {
            if (!(o instanceof Annotation)) continue;
            Annotation an = (Annotation) o;
            String simple = an.getTypeName().getFullyQualifiedName();
            if (simple.contains(".")) simple = simple.substring(simple.lastIndexOf('.') + 1);
            if (!TRACKED_METHOD_ANNS.contains(simple)) continue;
            Map<String, Object> am = new LinkedHashMap<>();
            am.put("name", simple);
            am.put("line", cu.getLineNumber(an.getStartPosition()));
            am.put("src", trunc(an.toString(), 120));
            trackedAnns.add(am);
        }
        if (!trackedAnns.isEmpty()) m.put("annotations", trackedAnns);

        if (md.getBody() == null) return m;

        List<Map<String, Object>> calls = new ArrayList<>();
        List<Map<String, Object>> bodyThrows = new ArrayList<>();
        List<Map<String, Object>> events = new ArrayList<>();

        md.getBody().accept(new ASTVisitor() {
            @Override
            public boolean visit(MethodInvocation node) {
                IMethodBinding cb = node.resolveMethodBinding();
                int ln = cu.getLineNumber(node.getStartPosition());
                String name = node.getName().getIdentifier();
                String owner = (cb != null && cb.getDeclaringClass() != null && !cb.isRecovered())
                        ? binName(cb.getDeclaringClass().getErasure()) : null;
                String csig = (cb != null && !cb.isRecovered()) ? sig(cb.getMethodDeclaration()) : name + "(" + node.arguments().size() + "?)";

                // 忽略明显无行为价值的噪音调用（java.* 集合/String/Object、Slf4j log）
                if (owner != null && (owner.startsWith("java.lang.") || owner.startsWith("java.util.")
                        || owner.equals("org.slf4j.Logger") || owner.startsWith("java.time.")
                        || owner.startsWith("java.math."))) {
                    return true;
                }
                // 忽略无参 DTO getter/setter（若 owner 是实体/DTO），保留业务类/DAO/Mapper/Feign/框架调用
                if (owner != null && isLikelyDtoOrEntity(owner)) {
                    return true;
                }

                String branch = nearestBranch(node, cu);

                // AssertUtils.error -> 当作业务异常抛出记录
                if (owner != null && owner.endsWith("AssertUtils") && ("error".equals(name) || "isTrue".equals(name) || "notNull".equals(name))) {
                    Map<String, Object> t = new LinkedHashMap<>();
                    t.put("line", ln);
                    t.put("via", owner.substring(owner.lastIndexOf('.') + 1) + "." + name);
                    t.put("snippet", trunc(node.toString(), 160));
                    if (branch != null) t.put("branch", branch);
                    bodyThrows.add(t);
                    return true;
                }

                // 事件/MQ/Redis/异步工具提示
                if (owner != null && (owner.contains("EventPublisher") || owner.contains("Redis") || owner.contains("Rabbit")
                        || owner.contains("RocketMQ") || owner.contains("Kafka") || owner.contains("Redisson")
                        || name.equals("publishEvent"))) {
                    Map<String, Object> ev = new LinkedHashMap<>();
                    ev.put("line", ln);
                    ev.put("owner", owner);
                    ev.put("method", name);
                    ev.put("snippet", trunc(node.toString(), 140));
                    if (branch != null) ev.put("branch", branch);
                    events.add(ev);
                }

                // 记录所有项目内调用、MyBatis/tk.mybatis CRUD、Feign、以及关键外部调用
                boolean isProject = owner != null && (fqnIndex.containsKey(owner) || locate(owner) != null);
                boolean isMybatis = owner != null && (owner.startsWith("com.baomidou.mybatisplus.") || owner.startsWith("tk.mybatis."));
                if (isProject || isMybatis || owner == null) {
                    Map<String, Object> c = new LinkedHashMap<>();
                    c.put("line", ln);
                    c.put("owner", owner);
                    c.put("sig", csig);
                    c.put("name", name);
                    c.put("snippet", trunc(node.toString(), 140));
                    if (branch != null) c.put("branch", branch);
                    // 当调用方通过子类的 MyBatis-Plus 继承方法（如 expertGroupUserDao.getById(id)）调用时，
                    // cb.getDeclaringClass() 可能是 IService/BaseMapper，记录接收者实际类型以绑定到正确的 DAO/表！
                    Expression recv = node.getExpression();
                    if (recv != null) {
                        ITypeBinding rtb = recv.resolveTypeBinding();
                        if (rtb != null && !rtb.isRecovered()) {
                            String recvFqn = binName(rtb.getErasure());
                            if (!recvFqn.equals(owner)) c.put("receiverType", recvFqn);
                            if (fqnIndex.containsKey(recvFqn) || locate(recvFqn) != null) wantedClasses.add(recvFqn);
                        }
                    }
                    calls.add(c);
                    if (isProject) wantedClasses.add(owner);
                }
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
                    t.put("snippet", trunc(expr.toString(), 160));
                }
                String branch = nearestBranch(node, cu);
                if (branch != null) t.put("branch", branch);
                bodyThrows.add(t);
                return true;
            }
        });

        if (!calls.isEmpty()) m.put("calls", calls);
        if (!bodyThrows.isEmpty()) m.put("throws", bodyThrows);
        if (!events.isEmpty()) m.put("events", events);
        return m;
    }

    /** 记录节点所在的最近一层 if/else/switch 分支提示，便于理解条件调用与条件写入 */
    String nearestBranch(ASTNode node, CompilationUnit cu) {
        ASTNode cur = node;
        while (cur != null && !(cur instanceof MethodDeclaration)) {
            ASTNode parent = cur.getParent();
            if (parent instanceof IfStatement) {
                IfStatement ifs = (IfStatement) parent;
                int ln = cu.getLineNumber(ifs.getExpression().getStartPosition());
                String cond = trunc(ifs.getExpression().toString(), 100);
                if (cur == ifs.getThenStatement()) return "L" + ln + " if (" + cond + ")";
                if (cur == ifs.getElseStatement()) return "L" + ln + " else !(" + cond + ")";
            } else if (parent instanceof SwitchStatement) {
                SwitchStatement sw = (SwitchStatement) parent;
                return "L" + cu.getLineNumber(sw.getExpression().getStartPosition()) + " switch (" + trunc(sw.getExpression().toString(), 60) + ")";
            }
            cur = parent;
        }
        return null;
    }

    static String binName(ITypeBinding tb) {
        String bn = tb.getBinaryName();
        if (bn != null && !bn.isEmpty()) return bn.replace('$', '.');
        return tb.getQualifiedName();
    }

    static String sig(IMethodBinding mb) {
        return mb.getName() + "(" + Arrays.stream(mb.getParameterTypes()).map(p -> p.getErasure().getQualifiedName()).collect(Collectors.joining(",")) + ")";
    }

    static String trunc(String s, int n) {
        s = s.replaceAll("\\s+", " ");
        return s.length() <= n ? s : s.substring(0, n) + "...";
    }
}
