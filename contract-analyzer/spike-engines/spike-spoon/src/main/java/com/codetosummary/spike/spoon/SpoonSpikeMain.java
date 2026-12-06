package com.codetosummary.spike.spoon;

import com.codetosummary.spike.SpikeSpec;
import com.codetosummary.spike.SpikeSpec.*;
import spoon.Launcher;
import spoon.compiler.Environment;
import spoon.reflect.CtModel;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.cu.SourcePosition;
import spoon.reflect.declaration.*;
import spoon.reflect.reference.CtExecutableReference;
import spoon.reflect.reference.CtTypeReference;
import spoon.reflect.visitor.filter.TypeFilter;

import java.nio.file.Path;
import java.util.*;

public class SpoonSpikeMain {

    private static final Set<String> CONTROLLER_ANNS = new HashSet<>(Arrays.asList("Controller", "RestController"));
    private static final Set<String> MAPPING_ANNS = new HashSet<>(Arrays.asList(
            "RequestMapping", "GetMapping", "PostMapping", "PutMapping", "DeleteMapping", "PatchMapping"));

    public static void main(String[] args) throws Exception {
        CliArgs cli = CliArgs.parse(args);
        long t0 = System.currentTimeMillis();
        double peakMem = SpikeSpec.currentUsedMemoryMb();

        SpikeReport report = new SpikeReport();
        report.engine.name = "spoon";
        report.engine.version = "10.1.1 (JDT 3.29.0)";
        report.engine.lombokMode = cli.lombokMode;
        report.classpathMode = cli.classpathMode;
        report.runMode = cli.mode;

        List<Path> sourceRoots = SpikeSpec.discoverJavaSourceRoots(cli.sourceRoot);
        List<Path> allFiles = SpikeSpec.discoverAllJavaFiles(sourceRoots);
        List<String> jars = SpikeSpec.loadClasspathJars(cli.classpathFile);

        Launcher launcher = new Launcher();
        Environment env = launcher.getEnvironment();
        env.setComplianceLevel(8);
        env.setNoClasspath(true); // Required when internal modules are not pre-compiled or Lombok raw source exists
        env.setIgnoreDuplicateDeclarations(true);
        env.setIgnoreSyntaxErrors(true);
        env.setCommentEnabled(false);
        if (!jars.isEmpty()) {
            env.setSourceClasspath(jars.toArray(new String[0]));
        }
        for (Path sr : sourceRoots) {
            launcher.addInputResource(sr.toString());
        }

        System.out.printf("[Spoon] Building CtModel over %d source roots (%d files, %d jars)...%n",
                sourceRoots.size(), allFiles.size(), jars.size());
        CtModel model = launcher.buildModel();

        long tInit = System.currentTimeMillis();
        report.metrics.initTimeMs = tInit - t0;
        report.metrics.filesDiscovered = allFiles.size();
        peakMem = Math.max(peakMem, SpikeSpec.currentUsedMemoryMb());
        System.out.printf("[Spoon] CtModel built in %d ms, peakMem=%.1fMB%n",
                report.metrics.initTimeMs, peakMem);

        if ("benchmark".equalsIgnoreCase(cli.mode)) {
            GroundTruthFile gt = SpikeSpec.MAPPER.readValue(cli.groundTruthFile.toFile(), GroundTruthFile.class);
            Map<String, CtType<?>> typeMap = new HashMap<>();
            for (CtType<?> t : model.getAllTypes()) {
                typeMap.put(t.getQualifiedName(), t);
            }
            report.metrics.filesParsed = typeMap.size();

            for (TargetUnit tu : gt.units) {
                UnitResult ur = new UnitResult();
                ur.unitId = tu.id;
                ur.file = tu.file;
                ur.ownerFqn = tu.ownerFqn;
                ur.methodName = tu.methodName;
                ur.paramCount = tu.paramCount;

                CtType<?> owner = typeMap.get(tu.ownerFqn);
                if (owner == null) {
                    ur.found = false;
                    ur.error = "Owner type not found in CtModel";
                    report.units.add(ur);
                    continue;
                }

                Optional<CtMethod<?>> optMethod = owner.getMethods().stream()
                        .filter(m -> m.getSimpleName().equals(tu.methodName) && m.getParameters().size() == tu.paramCount)
                        .min(Comparator.comparingInt(m -> {
                            SourcePosition sp = m.getPosition();
                            return (sp != null && sp.isValidPosition()) ? Math.abs(sp.getLine() - tu.startLine) : 999999;
                        }));

                if (optMethod.isEmpty()) {
                    ur.found = false;
                    ur.error = "Method not found on CtType";
                    report.units.add(ur);
                    continue;
                }

                CtMethod<?> md = optMethod.get();
                ur.found = true;
                ur.evidence = toEvidence(tu.file, md.getPosition());
                ur.declaredReturnType = resolveTypeRef(md.getType());

                for (CtAnnotation<?> ann : md.getAnnotations()) {
                    AnnotationFact af = new AnnotationFact();
                    af.name = ann.getAnnotationType().getSimpleName();
                    CtType<?> annDecl = safeTypeDecl(ann.getAnnotationType());
                    af.resolvedFqn = (annDecl != null) ? annDecl.getQualifiedName() : null;
                    ur.annotations.add(af);
                }

                for (CtParameter<?> p : md.getParameters()) {
                    ParamFact pf = new ParamFact();
                    pf.name = p.getSimpleName();
                    pf.type = resolveTypeRef(p.getType());
                    for (CtAnnotation<?> ann : p.getAnnotations()) {
                        pf.annotations.add(ann.getAnnotationType().getSimpleName());
                    }
                    ur.parameters.add(pf);
                }

                List<CtInvocation<?>> invocations = md.getElements(new TypeFilter<>(CtInvocation.class));
                for (CtInvocation<?> inv : invocations) {
                    CallFact cf = new CallFact();
                    CtExecutableReference<?> ref = inv.getExecutable();
                    cf.name = ref.getSimpleName();
                    cf.argCount = inv.getArguments().size();
                    cf.callExpr = truncate(inv.toString(), 180);
                    SourcePosition sp = inv.getPosition();
                    if (sp != null && sp.isValidPosition()) {
                        cf.line = sp.getLine();
                        cf.col = sp.getColumn();
                    }

                    // STRICT ZERO-HEURISTIC CHECK:
                    // In Spoon noClasspath mode, CtExecutableReference always carries a synthetic ref,
                    // so we MUST verify an actual source or classpath-reflection CtExecutable declaration exists!
                    CtExecutable<?> decl = null;
                    String failReason = null;
                    try {
                        decl = ref.getExecutableDeclaration();
                    } catch (Throwable ex) {
                        failReason = ex.getClass().getSimpleName() + ": " + safeMsg(ex);
                    }

                    if (decl == null) {
                        cf.resolutionStatus = "UNRESOLVED";
                        cf.uncertaintyReason = failReason != null ? failReason : "NO_EXECUTABLE_DECLARATION";
                    } else {
                        CtType<?> declType = (decl instanceof CtTypeMember) ? ((CtTypeMember) decl).getDeclaringType() : null;
                        String ownerFqn = declType != null ? declType.getQualifiedName() :
                                (ref.getDeclaringType() != null ? ref.getDeclaringType().getQualifiedName() : null);
                        if (ownerFqn == null || ownerFqn.equals("<nulltype>") || ownerFqn.isEmpty()) {
                            cf.resolutionStatus = "UNRESOLVED";
                            cf.uncertaintyReason = "EMPTY_DECLARING_TYPE";
                        } else {
                            cf.targetOwnerFqn = ownerFqn;
                            cf.targetMethodName = decl.getSimpleName();
                            cf.targetParamCount = decl.getParameters().size();
                            cf.targetReturnType = decl.getType() != null ? decl.getType().getQualifiedName() : null;
                            cf.resolutionStatus = "RESOLVED";
                        }
                    }
                    ur.calls.add(cf);
                }

                peakMem = Math.max(peakMem, SpikeSpec.currentUsedMemoryMb());
                report.units.add(ur);
            }
        } else {
            // Stress mode: inspect all types built in CtModel
            Collection<CtType<?>> allTypes = model.getAllTypes();
            report.metrics.filesParsed = allTypes.size();
            for (CtType<?> t : allTypes) {
                boolean isCtrl = t.getAnnotations().stream()
                        .anyMatch(a -> CONTROLLER_ANNS.contains(a.getAnnotationType().getSimpleName()));
                if (isCtrl) {
                    report.metrics.controllersFound++;
                    for (CtMethod<?> m : t.getMethods()) {
                        boolean isEp = m.getAnnotations().stream()
                                .anyMatch(a -> MAPPING_ANNS.contains(a.getAnnotationType().getSimpleName()));
                        if (isEp) {
                            report.metrics.endpointsFound++;
                        }
                    }
                }
            }
            peakMem = Math.max(peakMem, SpikeSpec.currentUsedMemoryMb());
        }

        long tEnd = System.currentTimeMillis();
        report.metrics.scanTimeMs = tEnd - tInit;
        report.metrics.totalTimeMs = tEnd - t0;
        report.metrics.peakUsedMemoryMb = Math.round(peakMem * 10.0) / 10.0;

        SpikeSpec.writeReport(report, cli.outputFile);
        System.out.printf("[Spoon] Done (%s/%s): total=%dms, init=%dms, scan=%dms, peakMem=%.1fMB, types=%d, ctrls=%d, eps=%d%n",
                cli.mode, cli.classpathMode, report.metrics.totalTimeMs, report.metrics.initTimeMs,
                report.metrics.scanTimeMs, report.metrics.peakUsedMemoryMb, report.metrics.filesParsed,
                report.metrics.controllersFound, report.metrics.endpointsFound);
    }

    private static CtType<?> safeTypeDecl(CtTypeReference<?> tr) {
        if (tr == null) return null;
        try {
            return tr.getTypeDeclaration();
        } catch (Throwable ex) {
            return null;
        }
    }

    private static TypeRefFact resolveTypeRef(CtTypeReference<?> tr) {
        TypeRefFact tf = new TypeRefFact();
        if (tr == null) {
            tf.rawText = "null";
            tf.resolutionStatus = "UNRESOLVED";
            return tf;
        }
        tf.rawText = tr.toString();
        if (tr.isPrimitive()) {
            tf.resolvedFqn = tr.getQualifiedName();
            tf.resolutionStatus = "RESOLVED";
            return tf;
        }
        CtType<?> decl = safeTypeDecl(tr);
        if (decl == null) {
            tf.resolutionStatus = "UNRESOLVED";
            tf.uncertaintyReason = "NO_TYPE_DECLARATION(" + tr.getQualifiedName() + ")";
            return tf;
        }
        tf.resolvedFqn = decl.getQualifiedName();
        boolean allArgsOk = true;
        for (CtTypeReference<?> arg : tr.getActualTypeArguments()) {
            tf.typeArguments.add(arg.toString());
            if (!arg.isPrimitive() && safeTypeDecl(arg) == null) {
                allArgsOk = false;
            }
        }
        tf.resolutionStatus = allArgsOk ? "RESOLVED" : "PARTIAL";
        if (!allArgsOk) tf.uncertaintyReason = "UNRESOLVED_TYPE_ARG";
        return tf;
    }

    private static SourceEvidence toEvidence(String file, SourcePosition sp) {
        SourceEvidence ev = new SourceEvidence();
        ev.file = file;
        if (sp != null && sp.isValidPosition()) {
            ev.startLine = sp.getLine();
            ev.endLine = sp.getEndLine();
            ev.startCol = sp.getColumn();
            ev.endCol = sp.getEndColumn();
        }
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
