package com.codetosummary.spike.jdt;

import com.codetosummary.spike.SpikeSpec;
import com.codetosummary.spike.SpikeSpec.*;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.dom.*;

import java.nio.file.Path;
import java.util.*;

public class JdtSpikeMain {

    private static final Set<String> CONTROLLER_ANNS = new HashSet<>(Arrays.asList("Controller", "RestController"));
    private static final Set<String> MAPPING_ANNS = new HashSet<>(Arrays.asList(
            "RequestMapping", "GetMapping", "PostMapping", "PutMapping", "DeleteMapping", "PatchMapping"));

    public static void main(String[] args) throws Exception {
        CliArgs cli = CliArgs.parse(args);
        long t0 = System.currentTimeMillis();
        double[] peakMem = new double[]{SpikeSpec.currentUsedMemoryMb()};

        SpikeReport report = new SpikeReport();
        report.engine.name = "eclipse-jdt";
        report.engine.version = "3.30.0";
        report.engine.lombokMode = cli.lombokMode;
        report.classpathMode = cli.classpathMode;
        report.runMode = cli.mode;

        List<Path> sourceRoots = SpikeSpec.discoverJavaSourceRoots(cli.sourceRoot);
        List<String> jars = SpikeSpec.loadClasspathJars(cli.classpathFile);

        String[] sourcepathEntries = sourceRoots.stream().map(Path::toString).toArray(String[]::new);
        String[] classpathEntries = jars.toArray(new String[0]);
        String[] spEncodings = new String[sourcepathEntries.length];
        Arrays.fill(spEncodings, "UTF-8");

        Map<String, String> options = JavaCore.getOptions();
        JavaCore.setComplianceOptions(JavaCore.VERSION_1_8, options);

        long tInit = System.currentTimeMillis();
        report.metrics.initTimeMs = tInit - t0;

        if ("benchmark".equalsIgnoreCase(cli.mode)) {
            GroundTruthFile gt = SpikeSpec.MAPPER.readValue(cli.groundTruthFile.toFile(), GroundTruthFile.class);
            Map<String, List<TargetUnit>> unitsByAbsPath = new LinkedHashMap<>();
            for (TargetUnit tu : gt.units) {
                String abs = cli.sourceRoot.resolve(tu.file).toAbsolutePath().normalize().toString();
                unitsByAbsPath.computeIfAbsent(abs, k -> new ArrayList<>()).add(tu);
            }

            String[] targetFiles = unitsByAbsPath.keySet().toArray(new String[0]);
            String[] fileEncodings = new String[targetFiles.length];
            Arrays.fill(fileEncodings, "UTF-8");
            report.metrics.filesDiscovered = targetFiles.length;

            ASTParser parser = ASTParser.newParser(AST.JLS11);
            parser.setKind(ASTParser.K_COMPILATION_UNIT);
            parser.setCompilerOptions(options);
            parser.setResolveBindings(true);
            parser.setBindingsRecovery(true);
            parser.setStatementsRecovery(true);
            parser.setEnvironment(classpathEntries, sourcepathEntries, spEncodings, true);

            Map<String, UnitResult> resultsById = new HashMap<>();

            FileASTRequestor requestor = new FileASTRequestor() {
                @Override
                public void acceptAST(String sourceFilePath, CompilationUnit cu) {
                    report.metrics.filesParsed++;
                    List<TargetUnit> targets = unitsByAbsPath.get(
                            Path.of(sourceFilePath).toAbsolutePath().normalize().toString());
                    if (targets == null) return;

                    List<MethodDeclaration> allMethods = new ArrayList<>();
                    cu.accept(new ASTVisitor() {
                        @Override
                        public boolean visit(MethodDeclaration node) {
                            allMethods.add(node);
                            return true;
                        }
                    });

                    for (TargetUnit tu : targets) {
                        UnitResult ur = new UnitResult();
                        ur.unitId = tu.id;
                        ur.file = tu.file;
                        ur.ownerFqn = tu.ownerFqn;
                        ur.methodName = tu.methodName;
                        ur.paramCount = tu.paramCount;

                        Optional<MethodDeclaration> opt = allMethods.stream()
                                .filter(m -> m.getName().getIdentifier().equals(tu.methodName)
                                        && m.parameters().size() == tu.paramCount)
                                .min(Comparator.comparingInt(m -> Math.abs(cu.getLineNumber(m.getStartPosition()) - tu.startLine)));

                        if (opt.isEmpty()) {
                            ur.found = false;
                            ur.error = "Method not found in CU";
                            resultsById.put(tu.id, ur);
                            continue;
                        }

                        MethodDeclaration md = opt.get();
                        ur.found = true;
                        ur.evidence = toEvidence(tu.file, cu, md);
                        ur.declaredReturnType = resolveType(md.getReturnType2());

                        for (Object mod : md.modifiers()) {
                            if (mod instanceof Annotation) {
                                Annotation ann = (Annotation) mod;
                                AnnotationFact af = new AnnotationFact();
                                af.name = ann.getTypeName().getFullyQualifiedName();
                                IAnnotationBinding ab = ann.resolveAnnotationBinding();
                                if (ab != null && ab.getAnnotationType() != null && !ab.getAnnotationType().isRecovered()) {
                                    af.resolvedFqn = ab.getAnnotationType().getQualifiedName();
                                }
                                ur.annotations.add(af);
                            }
                        }

                        for (Object po : md.parameters()) {
                            SingleVariableDeclaration svd = (SingleVariableDeclaration) po;
                            ParamFact pf = new ParamFact();
                            pf.name = svd.getName().getIdentifier();
                            pf.type = resolveType(svd.getType());
                            for (Object mod : svd.modifiers()) {
                                if (mod instanceof Annotation) {
                                    pf.annotations.add(((Annotation) mod).getTypeName().getFullyQualifiedName());
                                }
                            }
                            ur.parameters.add(pf);
                        }

                        md.accept(new ASTVisitor() {
                            @Override
                            public boolean visit(MethodInvocation node) {
                                CallFact cf = new CallFact();
                                cf.name = node.getName().getIdentifier();
                                cf.argCount = node.arguments().size();
                                cf.callExpr = truncate(node.toString(), 180);
                                cf.line = cu.getLineNumber(node.getStartPosition());
                                cf.col = cu.getColumnNumber(node.getStartPosition()) + 1;

                                // STRICT ZERO-HEURISTIC CHECK:
                                // Reject null OR recovered bindings so JDT recovery never masks unresolved calls!
                                IMethodBinding mb = node.resolveMethodBinding();
                                if (mb == null) {
                                    cf.resolutionStatus = "UNRESOLVED";
                                    cf.uncertaintyReason = "NULL_METHOD_BINDING";
                                } else if (mb.isRecovered()) {
                                    cf.resolutionStatus = "UNRESOLVED";
                                    cf.uncertaintyReason = "RECOVERED_METHOD_BINDING(" + mb.getName() + ")";
                                } else if (mb.getDeclaringClass() == null || mb.getDeclaringClass().isRecovered()) {
                                    cf.resolutionStatus = "UNRESOLVED";
                                    cf.uncertaintyReason = "RECOVERED_DECLARING_CLASS(" +
                                            (mb.getDeclaringClass() != null ? mb.getDeclaringClass().getQualifiedName() : "null") + ")";
                                } else {
                                    cf.targetOwnerFqn = toBinaryLikeFqn(mb.getDeclaringClass().getErasure());
                                    cf.targetMethodName = mb.getName();
                                    cf.targetParamCount = mb.getParameterTypes().length;
                                    ITypeBinding ret = mb.getReturnType();
                                    cf.targetReturnType = (ret != null && !ret.isRecovered()) ? ret.getQualifiedName() : "RECOVERED_RETURN";
                                    cf.resolutionStatus = "RESOLVED";
                                }
                                ur.calls.add(cf);
                                return true;
                            }
                        });

                        peakMem[0] = Math.max(peakMem[0], SpikeSpec.currentUsedMemoryMb());
                        resultsById.put(tu.id, ur);
                    }
                }
            };

            System.out.printf("[Eclipse-JDT] Parsing %d benchmark files (sourceRoots=%d, jars=%d)...%n",
                    targetFiles.length, sourcepathEntries.length, classpathEntries.length);
            parser.createASTs(targetFiles, fileEncodings, new String[0], requestor, null);

            for (TargetUnit tu : gt.units) {
                UnitResult ur = resultsById.get(tu.id);
                if (ur == null) {
                    ur = new UnitResult();
                    ur.unitId = tu.id;
                    ur.found = false;
                    ur.error = "File not visited by FileASTRequestor";
                }
                report.units.add(ur);
            }
        } else {
            // Stress mode: batch createASTs in chunks of 400 files to measure full-repo stability & memory
            List<Path> allFiles = SpikeSpec.discoverAllJavaFiles(sourceRoots);
            report.metrics.filesDiscovered = allFiles.size();
            int chunkSize = 400;
            for (int start = 0; start < allFiles.size(); start += chunkSize) {
                int end = Math.min(allFiles.size(), start + chunkSize);
                String[] batch = new String[end - start];
                String[] encs = new String[end - start];
                for (int i = 0; i < batch.length; i++) {
                    batch[i] = allFiles.get(start + i).toAbsolutePath().normalize().toString();
                    encs[i] = "UTF-8";
                }
                ASTParser parser = ASTParser.newParser(AST.JLS11);
                parser.setKind(ASTParser.K_COMPILATION_UNIT);
                parser.setCompilerOptions(options);
                parser.setResolveBindings(true);
                parser.setBindingsRecovery(true);
                parser.setStatementsRecovery(true);
                parser.setEnvironment(classpathEntries, sourcepathEntries, spEncodings, true);

                parser.createASTs(batch, encs, new String[0], new FileASTRequestor() {
                    @Override
                    public void acceptAST(String sourceFilePath, CompilationUnit cu) {
                        report.metrics.filesParsed++;
                        cu.accept(new ASTVisitor() {
                            @Override
                            public boolean visit(TypeDeclaration node) {
                                boolean isCtrl = hasAnyAnn(node.modifiers(), CONTROLLER_ANNS);
                                if (isCtrl) {
                                    report.metrics.controllersFound++;
                                    for (MethodDeclaration m : node.getMethods()) {
                                        if (hasAnyAnn(m.modifiers(), MAPPING_ANNS)) {
                                            report.metrics.endpointsFound++;
                                        }
                                    }
                                }
                                return true;
                            }
                        });
                    }
                }, null);
                peakMem[0] = Math.max(peakMem[0], SpikeSpec.currentUsedMemoryMb());
            }
        }

        long tEnd = System.currentTimeMillis();
        report.metrics.scanTimeMs = tEnd - tInit;
        report.metrics.totalTimeMs = tEnd - t0;
        report.metrics.peakUsedMemoryMb = Math.round(peakMem[0] * 10.0) / 10.0;

        SpikeSpec.writeReport(report, cli.outputFile);
        System.out.printf("[Eclipse-JDT] Done (%s/%s): total=%dms, scan=%dms, peakMem=%.1fMB, parsed=%d/%d, ctrls=%d, eps=%d%n",
                cli.mode, cli.classpathMode, report.metrics.totalTimeMs, report.metrics.scanTimeMs,
                report.metrics.peakUsedMemoryMb, report.metrics.filesParsed, report.metrics.filesDiscovered,
                report.metrics.controllersFound, report.metrics.endpointsFound);
    }

    private static boolean hasAnyAnn(List<?> modifiers, Set<String> names) {
        for (Object o : modifiers) {
            if (o instanceof Annotation) {
                String n = ((Annotation) o).getTypeName().getFullyQualifiedName();
                int dot = n.lastIndexOf('.');
                String simple = dot >= 0 ? n.substring(dot + 1) : n;
                if (names.contains(simple)) return true;
            }
        }
        return false;
    }

    private static String toBinaryLikeFqn(ITypeBinding tb) {
        String bn = tb.getBinaryName();
        if (bn != null && !bn.isEmpty()) return bn;
        return tb.getQualifiedName();
    }

    private static TypeRefFact resolveType(Type type) {
        TypeRefFact tf = new TypeRefFact();
        if (type == null) {
            tf.rawText = "void";
            tf.resolvedFqn = "void";
            tf.resolutionStatus = "RESOLVED";
            return tf;
        }
        tf.rawText = type.toString();
        ITypeBinding tb = type.resolveBinding();
        if (tb == null || tb.isRecovered()) {
            tf.resolutionStatus = "UNRESOLVED";
            tf.uncertaintyReason = (tb == null) ? "NULL_TYPE_BINDING" : "RECOVERED_TYPE_BINDING(" + tb.getQualifiedName() + ")";
            return tf;
        }
        tf.resolvedFqn = tb.getErasure().getQualifiedName();
        boolean allArgsOk = true;
        for (ITypeBinding arg : tb.getTypeArguments()) {
            tf.typeArguments.add(arg.getQualifiedName());
            if (arg.isRecovered()) allArgsOk = false;
        }
        tf.resolutionStatus = allArgsOk ? "RESOLVED" : "PARTIAL";
        if (!allArgsOk) tf.uncertaintyReason = "RECOVERED_TYPE_ARG";
        return tf;
    }

    private static SourceEvidence toEvidence(String file, CompilationUnit cu, MethodDeclaration md) {
        SourceEvidence ev = new SourceEvidence();
        ev.file = file;
        int start = md.getStartPosition();
        int end = start + md.getLength();
        ev.startLine = cu.getLineNumber(start);
        ev.endLine = cu.getLineNumber(end);
        ev.startCol = cu.getColumnNumber(start) + 1;
        ev.endCol = cu.getColumnNumber(end) + 1;
        return ev;
    }

    private static String truncate(String s, int max) {
        s = s.replaceAll("\\s+", " ");
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }
}
