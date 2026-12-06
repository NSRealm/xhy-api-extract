package com.codetosummary.spike.jp;

import com.codetosummary.spike.SpikeSpec;
import com.codetosummary.spike.SpikeSpec.*;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.resolution.declarations.ResolvedMethodDeclaration;
import com.github.javaparser.resolution.types.ResolvedReferenceType;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JarTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

public class JavaParserSpikeMain {

    private static final Set<String> CONTROLLER_ANNS = new HashSet<>(Arrays.asList("Controller", "RestController"));
    private static final Set<String> MAPPING_ANNS = new HashSet<>(Arrays.asList(
            "RequestMapping", "GetMapping", "PostMapping", "PutMapping", "DeleteMapping", "PatchMapping"));

    public static void main(String[] args) throws Exception {
        CliArgs cli = CliArgs.parse(args);
        long t0 = System.currentTimeMillis();
        double peakMem = SpikeSpec.currentUsedMemoryMb();

        SpikeReport report = new SpikeReport();
        report.engine.name = "javaparser";
        report.engine.version = "3.26.2";
        report.engine.lombokMode = cli.lombokMode;
        report.classpathMode = cli.classpathMode;
        report.runMode = cli.mode;

        List<Path> sourceRoots = SpikeSpec.discoverJavaSourceRoots(cli.sourceRoot);
        List<String> jars = SpikeSpec.loadClasspathJars(cli.classpathFile);

        CombinedTypeSolver typeSolver = new CombinedTypeSolver();
        typeSolver.add(new ReflectionTypeSolver(false));
        for (Path sr : sourceRoots) {
            typeSolver.add(new JavaParserTypeSolver(sr));
        }
        int loadedJars = 0;
        for (String jar : jars) {
            try {
                typeSolver.add(new JarTypeSolver(jar));
                loadedJars++;
            } catch (Exception e) {
                report.errors.add("JarTypeSolver skip " + jar + ": " + e.getMessage());
            }
        }

        ParserConfiguration cfg = new ParserConfiguration();
        cfg.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_8);
        cfg.setCharacterEncoding(StandardCharsets.UTF_8);
        cfg.setSymbolResolver(new JavaSymbolSolver(typeSolver));
        JavaParser parser = new JavaParser(cfg);

        long tInit = System.currentTimeMillis();
        report.metrics.initTimeMs = tInit - t0;
        peakMem = Math.max(peakMem, SpikeSpec.currentUsedMemoryMb());
        System.out.printf("[JavaParser] Init done in %d ms (sourceRoots=%d, jars=%d)%n",
                report.metrics.initTimeMs, sourceRoots.size(), loadedJars);

        if ("benchmark".equalsIgnoreCase(cli.mode)) {
            GroundTruthFile gt = SpikeSpec.MAPPER.readValue(cli.groundTruthFile.toFile(), GroundTruthFile.class);
            Map<String, CompilationUnit> cuCache = new HashMap<>();

            for (TargetUnit tu : gt.units) {
                UnitResult ur = new UnitResult();
                ur.unitId = tu.id;
                ur.file = tu.file;
                ur.ownerFqn = tu.ownerFqn;
                ur.methodName = tu.methodName;
                ur.paramCount = tu.paramCount;

                Path javaFile = cli.sourceRoot.resolve(tu.file);
                try {
                    CompilationUnit cu = cuCache.get(tu.file);
                    if (cu == null) {
                        ParseResult<CompilationUnit> pr = parser.parse(javaFile);
                        if (!pr.isSuccessful() || pr.getResult().isEmpty()) {
                            ur.found = false;
                            ur.error = "Parse failed: " + pr.getProblems();
                            report.metrics.filesFailed++;
                            report.units.add(ur);
                            continue;
                        }
                        cu = pr.getResult().get();
                        cuCache.put(tu.file, cu);
                        report.metrics.filesParsed++;
                    }

                    Optional<MethodDeclaration> optMethod = findMethod(cu, tu);
                    if (optMethod.isEmpty()) {
                        ur.found = false;
                        ur.error = "Method not found in CU";
                        report.units.add(ur);
                        continue;
                    }

                    MethodDeclaration md = optMethod.get();
                    ur.found = true;
                    ur.evidence = toEvidence(tu.file, md);
                    ur.declaredReturnType = resolveType(md.getType());

                    for (AnnotationExpr ae : md.getAnnotations()) {
                        AnnotationFact af = new AnnotationFact();
                        af.name = ae.getNameAsString();
                        try {
                            af.resolvedFqn = ae.resolve().getQualifiedName();
                        } catch (Throwable ex) {
                            af.resolvedFqn = null;
                        }
                        ur.annotations.add(af);
                    }

                    for (Parameter p : md.getParameters()) {
                        ParamFact pf = new ParamFact();
                        pf.name = p.getNameAsString();
                        pf.type = resolveType(p.getType());
                        for (AnnotationExpr ae : p.getAnnotations()) {
                            pf.annotations.add(ae.getNameAsString());
                        }
                        ur.parameters.add(pf);
                    }

                    for (MethodCallExpr call : md.findAll(MethodCallExpr.class)) {
                        CallFact cf = new CallFact();
                        cf.name = call.getNameAsString();
                        cf.argCount = call.getArguments().size();
                        cf.callExpr = truncate(call.toString(), 180);
                        call.getRange().ifPresent(r -> {
                            cf.line = r.begin.line;
                            cf.col = r.begin.column;
                        });
                        try {
                            ResolvedMethodDeclaration rmd = call.resolve();
                            cf.targetOwnerFqn = rmd.declaringType().getQualifiedName();
                            cf.targetMethodName = rmd.getName();
                            cf.targetParamCount = rmd.getNumberOfParams();
                            try {
                                cf.targetReturnType = rmd.getReturnType().describe();
                            } catch (Throwable rtEx) {
                                cf.targetReturnType = "UNRESOLVED_RETURN:" + rtEx.getClass().getSimpleName();
                            }
                            cf.resolutionStatus = "RESOLVED";
                        } catch (Throwable ex) {
                            cf.resolutionStatus = "UNRESOLVED";
                            cf.uncertaintyReason = ex.getClass().getSimpleName() + ": " + safeMsg(ex);
                        }
                        ur.calls.add(cf);
                    }
                    peakMem = Math.max(peakMem, SpikeSpec.currentUsedMemoryMb());
                } catch (Throwable ex) {
                    ur.error = ex.getClass().getSimpleName() + ": " + safeMsg(ex);
                }
                report.units.add(ur);
            }
            report.metrics.filesDiscovered = cuCache.size();
        } else {
            // Stress mode: parse all 4,464 files, find all controllers & mappings
            List<Path> allFiles = SpikeSpec.discoverAllJavaFiles(sourceRoots);
            report.metrics.filesDiscovered = allFiles.size();
            int idx = 0;
            for (Path jf : allFiles) {
                idx++;
                try {
                    ParseResult<CompilationUnit> pr = parser.parse(jf);
                    if (!pr.isSuccessful() || pr.getResult().isEmpty()) {
                        report.metrics.filesFailed++;
                        report.errors.add("Parse fail: " + cli.sourceRoot.relativize(jf));
                        continue;
                    }
                    report.metrics.filesParsed++;
                    CompilationUnit cu = pr.getResult().get();
                    for (ClassOrInterfaceDeclaration cls : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                        boolean isCtrl = cls.getAnnotations().stream()
                                .anyMatch(a -> CONTROLLER_ANNS.contains(a.getNameAsString()));
                        if (isCtrl) {
                            report.metrics.controllersFound++;
                            for (MethodDeclaration md : cls.getMethods()) {
                                boolean isEp = md.getAnnotations().stream()
                                        .anyMatch(a -> MAPPING_ANNS.contains(a.getNameAsString()));
                                if (isEp) {
                                    report.metrics.endpointsFound++;
                                }
                            }
                        }
                    }
                } catch (Throwable ex) {
                    report.metrics.filesFailed++;
                    report.errors.add("Exception on " + cli.sourceRoot.relativize(jf) + ": " + ex.getClass().getSimpleName());
                }
                if (idx % 500 == 0) {
                    peakMem = Math.max(peakMem, SpikeSpec.currentUsedMemoryMb());
                }
            }
        }

        long tEnd = System.currentTimeMillis();
        report.metrics.scanTimeMs = tEnd - tInit;
        report.metrics.totalTimeMs = tEnd - t0;
        report.metrics.peakUsedMemoryMb = Math.round(peakMem * 10.0) / 10.0;

        SpikeSpec.writeReport(report, cli.outputFile);
        System.out.printf("[JavaParser] Done (%s/%s): total=%dms, scan=%dms, peakMem=%.1fMB, parsed=%d/%d, ctrls=%d, eps=%d%n",
                cli.mode, cli.classpathMode, report.metrics.totalTimeMs, report.metrics.scanTimeMs,
                report.metrics.peakUsedMemoryMb, report.metrics.filesParsed, report.metrics.filesDiscovered,
                report.metrics.controllersFound, report.metrics.endpointsFound);
    }

    private static Optional<MethodDeclaration> findMethod(CompilationUnit cu, TargetUnit tu) {
        return cu.findAll(MethodDeclaration.class).stream()
                .filter(m -> m.getNameAsString().equals(tu.methodName) && m.getParameters().size() == tu.paramCount)
                .min(Comparator.comparingInt(m -> m.getRange().map(r -> Math.abs(r.begin.line - tu.startLine)).orElse(999999)));
    }

    private static TypeRefFact resolveType(Type type) {
        TypeRefFact tf = new TypeRefFact();
        tf.rawText = type.asString();
        try {
            ResolvedType rt = type.resolve();
            if (rt.isReferenceType()) {
                ResolvedReferenceType rrt = rt.asReferenceType();
                tf.resolvedFqn = rrt.getQualifiedName();
                for (ResolvedType tv : rrt.typeParametersValues()) {
                    tf.typeArguments.add(tv.describe());
                }
                tf.resolutionStatus = "RESOLVED";
            } else {
                tf.resolvedFqn = rt.describe();
                tf.resolutionStatus = "RESOLVED";
            }
        } catch (Throwable ex) {
            tf.resolutionStatus = "UNRESOLVED";
            tf.uncertaintyReason = ex.getClass().getSimpleName() + ": " + safeMsg(ex);
        }
        return tf;
    }

    private static SourceEvidence toEvidence(String file, MethodDeclaration md) {
        SourceEvidence ev = new SourceEvidence();
        ev.file = file;
        md.getRange().ifPresent(r -> {
            ev.startLine = r.begin.line;
            ev.endLine = r.end.line;
            ev.startCol = r.begin.column;
            ev.endCol = r.end.column;
        });
        return ev;
    }

    private static String truncate(String s, int max) {
        s = s.replaceAll("\\s+", " ");
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    private static String safeMsg(Throwable ex) {
        String m = ex.getMessage();
        return m == null ? "" : truncate(m, 160);
    }
}
