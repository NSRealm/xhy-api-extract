package com.codetosummary.spike;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class SpikeSpec {

    public static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GroundTruthFile {
        public String repoRoot;
        public List<TargetUnit> units = new ArrayList<>();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TargetUnit {
        public String id;
        public String kind;
        public String service;
        public String file;
        public String ownerFqn;
        public String methodName;
        public int paramCount;
        public int startLine;
    }

    public static class SpikeReport {
        public String irVersion = "0.1.0-draft";
        public EngineInfo engine = new EngineInfo();
        public String classpathMode;
        public String runMode; // benchmark | stress
        public String generatedAt = java.time.Instant.now().toString();
        public Metrics metrics = new Metrics();
        public List<UnitResult> units = new ArrayList<>();
        public List<String> errors = new ArrayList<>();
    }

    public static class EngineInfo {
        public String name;
        public String version;
        public String lombokMode;
    }

    public static class Metrics {
        public long initTimeMs;
        public long scanTimeMs;
        public long totalTimeMs;
        public double peakUsedMemoryMb;
        public int filesDiscovered;
        public int filesParsed;
        public int filesFailed;
        public int controllersFound;
        public int endpointsFound;
    }

    public static class UnitResult {
        public String unitId;
        public boolean found;
        public String file;
        public String ownerFqn;
        public String methodName;
        public int paramCount;
        public SourceEvidence evidence;
        public TypeRefFact declaredReturnType;
        public List<AnnotationFact> annotations = new ArrayList<>();
        public List<ParamFact> parameters = new ArrayList<>();
        public List<CallFact> calls = new ArrayList<>();
        public String error;
    }

    public static class SourceEvidence {
        public String file;
        public int startLine;
        public int endLine;
        public int startCol;
        public int endCol;
    }

    public static class TypeRefFact {
        public String rawText;
        public String resolvedFqn;
        public List<String> typeArguments = new ArrayList<>();
        public String resolutionStatus; // RESOLVED, PARTIAL, UNRESOLVED
        public String uncertaintyReason;
    }

    public static class AnnotationFact {
        public String name;
        public String resolvedFqn;
    }

    public static class ParamFact {
        public String name;
        public TypeRefFact type;
        public List<String> annotations = new ArrayList<>();
    }

    public static class CallFact {
        public int line;
        public int col;
        public String name;
        public int argCount;
        public String callExpr;
        public String targetOwnerFqn;
        public String targetMethodName;
        public int targetParamCount = -1;
        public String targetReturnType;
        public List<String> candidateTargets = new ArrayList<>();
        public String resolutionStatus; // RESOLVED, AMBIGUOUS, UNRESOLVED
        public String uncertaintyReason;
    }

    public static class CliArgs {
        public String mode = "benchmark"; // benchmark | stress
        public Path sourceRoot;
        public Path groundTruthFile;
        public Path classpathFile;
        public String classpathMode = "degraded-no-deps";
        public String lombokMode = "raw";
        public Path outputFile;

        public static CliArgs parse(String[] args) {
            CliArgs c = new CliArgs();
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--mode": c.mode = args[++i]; break;
                    case "--source-root": c.sourceRoot = Paths.get(args[++i]); break;
                    case "--ground-truth": c.groundTruthFile = Paths.get(args[++i]); break;
                    case "--classpath-file": c.classpathFile = Paths.get(args[++i]); break;
                    case "--classpath-mode": c.classpathMode = args[++i]; break;
                    case "--lombok-mode": c.lombokMode = args[++i]; break;
                    case "--output": c.outputFile = Paths.get(args[++i]); break;
                    default: throw new IllegalArgumentException("Unknown arg: " + args[i]);
                }
            }
            return c;
        }
    }

    public static List<Path> discoverJavaSourceRoots(Path repoRoot) throws IOException {
        List<Path> roots = new ArrayList<>();
        Files.walk(repoRoot)
                .filter(Files::isDirectory)
                .filter(p -> p.endsWith(Paths.get("src", "main", "java")))
                .filter(p -> !p.toString().contains("xhy-gateway"))
                .sorted()
                .forEach(roots::add);
        return roots;
    }

    public static List<Path> discoverAllJavaFiles(List<Path> sourceRoots) throws IOException {
        List<Path> files = new ArrayList<>();
        for (Path r : sourceRoots) {
            Files.walk(r)
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(files::add);
        }
        Collections.sort(files);
        return files;
    }

    public static List<String> loadClasspathJars(Path classpathFile) throws IOException {
        if (classpathFile == null || !Files.exists(classpathFile)) {
            return Collections.emptyList();
        }
        Path directory = classpathFile.toAbsolutePath().getParent();
        List<String> jars = new ArrayList<>();
        for (String line : Files.readAllLines(classpathFile, StandardCharsets.UTF_8)) {
            String s = line.trim();
            if (!s.isEmpty()) {
                Path jar = directory.resolve(s).normalize();
                if (!Files.exists(jar)) {
                    jar = Paths.get(s).toAbsolutePath().normalize();
                }
                if (Files.exists(jar)) {
                    jars.add(jar.toString());
                }
            }
        }
        return jars;
    }

    public static double currentUsedMemoryMb() {
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
    }

    public static void writeReport(SpikeReport report, Path out) throws IOException {
        if (out.getParent() != null) {
            Files.createDirectories(out.getParent());
        }
        MAPPER.writeValue(out.toFile(), report);
    }
}
