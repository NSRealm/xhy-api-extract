package com.codetosummary.routes;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.compiler.IProblem;
import org.eclipse.jdt.core.dom.*;

/** Reads raw compilation units. Writes one versioned source fact per UTF-8 line. */
public final class RouteDiscovery extends ASTVisitor {
    private static final String MVC = "org.springframework.web.bind.annotation.";
    private static final Set<String> MAPPINGS = Set.of("RequestMapping", "GetMapping", "PostMapping", "PutMapping", "PatchMapping", "DeleteMapping");
    private static final Set<String> VERBS = Set.of("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "TRACE");
    private static final ObjectMapper JSON = new ObjectMapper();
    private final String module, file, source;
    private final CompilationUnit unit;
    private final BufferedWriter output;
    private final Map<String, String> imports = new HashMap<>();
    private final Set<String> packages = new HashSet<>();
    private final Set<String> staticImports = new HashSet<>();

    private RouteDiscovery(String module, String file, String source, CompilationUnit unit, BufferedWriter output) {
        this.module = module;
        this.file = file;
        this.source = source;
        this.unit = unit;
        this.output = output;
        for (Object item : unit.imports()) {
            ImportDeclaration declaration = (ImportDeclaration) item;
            String name = declaration.getName().getFullyQualifiedName();
            if (declaration.isStatic()) staticImports.add(name + (declaration.isOnDemand() ? ".*" : ""));
            else if (declaration.isOnDemand()) packages.add(name);
            else imports.put(simple(name), name);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) throw new IllegalArgumentException("Usage: route-discovery SOURCE_ROOT REACTOR_MODULE...");
        Path root = Path.of(args[0]).toRealPath();
        Map<String, String> options = JavaCore.getOptions();
        JavaCore.setComplianceOptions(JavaCore.VERSION_1_8, options);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8))) {
            for (int i = 1; i < args.length; i++) {
                String module = args[i];
                Path java = root.resolve(module).resolve("src/main/java");
                if (!Files.isDirectory(java)) continue;
                try (Stream<Path> walk = Files.walk(java)) {
                    List<Path> paths = walk.filter(p -> p.toString().endsWith(".java")).sorted().collect(Collectors.toList());
                    for (Path path : paths) {
                        byte[] bytes = Files.readAllBytes(path);
                        String text = new String(bytes, StandardCharsets.UTF_8);
                        ASTParser parser = ASTParser.newParser(AST.JLS11);
                        parser.setCompilerOptions(options);
                        parser.setResolveBindings(false);
                        parser.setSource(text.toCharArray());
                        CompilationUnit ast = (CompilationUnit) parser.createAST(null);
                        RouteDiscovery scan = new RouteDiscovery(module, root.relativize(path).toString().replace('\\', '/'), text, ast, out);
                        StringBuilder hash = new StringBuilder(64);
                        for (byte b : digest.digest(bytes)) hash.append(Character.forDigit((b & 255) >> 4, 16)).append(Character.forDigit(b & 15, 16));
                        scan.emit("unit", scan.file, scan.span(0, 0), Map.of("sha256", hash.toString()));
                        for (IProblem problem : ast.getProblems()) {
                            if (problem.isError()) scan.emit("diagnostic", scan.file, scan.span(problem.getSourceStart(), problem.getSourceEnd()),
                                Map.of("code", "JAVA_SYNTAX", "severity", "error", "message", problem.getMessage()));
                        }
                        ast.accept(scan);
                    }
                }
            }
        }
    }

    private static String simple(String name) { return name.substring(name.lastIndexOf('.') + 1); }

    private boolean resolves(String spelling, String fqn) {
        if (spelling.equals(fqn)) return true;
        if (!spelling.equals(simple(fqn))) return false;
        if (imports.containsKey(spelling)) return fqn.equals(imports.get(spelling));
        return packages.contains(fqn.substring(0, fqn.lastIndexOf('.')));
    }

    private String owner(ASTNode node) {
        Deque<String> names = new ArrayDeque<>();
        for (ASTNode n = node; n != null; n = n.getParent())
            if (n instanceof AbstractTypeDeclaration) names.addFirst(((AbstractTypeDeclaration)n).getName().getIdentifier());
        String pkg = unit.getPackage() == null ? "" : unit.getPackage().getName().getFullyQualifiedName() + ".";
        return pkg + String.join("$", names);
    }

    private Map<String, Object> span(int first, int last) {
        int start = Math.max(0, first), end = Math.max(start, last);
        return Map.of("file", file, "startLine", Math.max(1, unit.getLineNumber(start)),
            "startCol", Math.max(1, unit.getColumnNumber(start) + 1), "endLine", Math.max(1, unit.getLineNumber(end)),
            "endCol", Math.max(1, unit.getColumnNumber(end) + 1));
    }

    private Map<String, Object> span(ASTNode node) {
        return span(node.getStartPosition(), node.getStartPosition() + node.getLength() - 1);
    }

    private void emit(String kind, String owner, Map<String, Object> at, Map<String, ?> payload) {
        try {
            Map<String, Object> fact = new LinkedHashMap<>();
            fact.put("irVersion", "0.2.1");
            fact.put("module", module);
            fact.put("serviceContext", null);
            fact.put("owner", owner);
            fact.put("kind", kind);
            fact.put("span", at);
            fact.put("payload", payload);
            output.write(JSON.writeValueAsString(fact));
            output.newLine();
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    private List<Annotation> annotations(BodyDeclaration body) {
        List<Annotation> found = new ArrayList<>();
        for (Object modifier : body.modifiers()) if (modifier instanceof Annotation) found.add((Annotation) modifier);
        return found;
    }

    private List<Annotation> mappings(BodyDeclaration body) {
        List<Annotation> found = new ArrayList<>();
        for (Annotation a : annotations(body)) {
            String name = a.getTypeName().getFullyQualifiedName();
            if (MAPPINGS.contains(simple(name)) && resolves(name, MVC + simple(name))) found.add(a);
        }
        return found;
    }

    private static class Attributes {
        public final List<String> paths = new ArrayList<>(), methods = new ArrayList<>(), params = new ArrayList<>(),
            headers = new ArrayList<>(), consumes = new ArrayList<>(), produces = new ArrayList<>();
        public final List<Map<String, String>> unresolved = new ArrayList<>();
    }

    private Attributes attributes(Annotation a) {
        Attributes result = new Attributes();
        if (a == null) { result.paths.add(""); return result; }
        String kind = simple(a.getTypeName().getFullyQualifiedName());
        if (!kind.equals("RequestMapping")) result.methods.add(kind.replace("Mapping", "").toUpperCase(Locale.ROOT));
        if (a instanceof SingleMemberAnnotation) values(result, "value", ((SingleMemberAnnotation)a).getValue());
        if (a instanceof NormalAnnotation) for (Object v : ((NormalAnnotation)a).values()) {
            MemberValuePair pair = (MemberValuePair)v;
            values(result, pair.getName().getIdentifier(), pair.getValue());
        }
        if (result.paths.isEmpty() && result.unresolved.stream().noneMatch(x -> Set.of("value","path").contains(x.get("attribute"))))
            result.paths.add("");
        return result;
    }

    private void values(Attributes a, String key, Expression value) {
        if (value instanceof ArrayInitializer) {
            for (Object element : ((ArrayInitializer)value).expressions()) values(a, key, (Expression)element);
            return;
        }
        List<String> dest;
        switch (key) {
            case "value": case "path": dest = a.paths; break;
            case "method": dest = a.methods; break;
            case "params": dest = a.params; break;
            case "headers": dest = a.headers; break;
            case "consumes": dest = a.consumes; break;
            case "produces": dest = a.produces; break;
            default: return;
        }
        if (value instanceof StringLiteral) { dest.add(((StringLiteral)value).getLiteralValue()); return; }
        String raw = source.substring(value.getStartPosition(), value.getStartPosition() + value.getLength());
        String item = simple(raw);
        if (key.equals("method") && VERBS.contains(item) && constant(raw, MVC + "RequestMethod", item)) dest.add(item);
        else if (Set.of("produces","consumes").contains(key) && constant(raw, "org.springframework.http.MediaType", "TEXT_PLAIN_VALUE"))
            dest.add("text/plain");
        else a.unresolved.add(Map.of("attribute", key, "expression", raw));
    }

    private boolean constant(String raw, String type, String member) {
        if (raw.equals(member)) return staticImports.contains(type + "." + member) || staticImports.contains(type + ".*");
        return raw.endsWith("." + member) && resolves(raw.substring(0, raw.lastIndexOf('.')), type);
    }

    private void candidate(String category, ASTNode at, String declaration) {
        emit("registration", owner(at), span(at), Map.of("category", category, "declaration", declaration));
    }

    @Override public boolean visit(AnnotationTypeDeclaration type) {
        for (Annotation a : mappings(type)) candidate("composed_annotation", a, owner(type));
        return true;
    }

    @Override public boolean visit(TypeDeclaration type) {
        String owner = owner(type);
        boolean controller = false, feign = false;
        for (Annotation a : annotations(type)) {
            String n = a.getTypeName().getFullyQualifiedName();
            if (resolves(n, MVC + "RestController") || resolves(n, "org.springframework.stereotype.Controller")) controller = true;
            if (resolves(n, "org.springframework.cloud.openfeign.FeignClient")) feign = true;
            if (resolves(n, "javax.websocket.server.ServerEndpoint") || resolves(n, "jakarta.websocket.server.ServerEndpoint"))
                candidate("websocket", a, a.toString());
        }
        if (controller) {
            emit("controller", owner, span(type.getName()), Map.of("type", owner));
            if (type.getSuperclassType() != null || !type.superInterfaceTypes().isEmpty()) candidate("inheritance", type.getName(), owner);
        }
        List<Annotation> prefixes = mappings(type);
        if (prefixes.isEmpty()) prefixes.add(null);
        for (MethodDeclaration method : type.getMethods()) {
            if (method.getReturnType2() != null && method.getReturnType2().toString().contains("RouterFunction"))
                candidate("router_function", method.getName(), method.getName().getIdentifier());
            List<Annotation> local = mappings(method);
            if (local.isEmpty() || feign && !controller) continue;
            if (!controller) { candidate("non_controller_mapping", local.get(0), method.getName().getIdentifier()); continue; }
            List<String> parameters = new ArrayList<>();
            for (Object p : method.parameters()) {
                SingleVariableDeclaration var = (SingleVariableDeclaration)p;
                parameters.add(var.getType() + "[]".repeat(var.getExtraDimensions()) + (var.isVarargs() ? "[]" : ""));
            }
            String signature = owner + "#" + method.getName() + "(" + String.join(",", parameters) + ")";
            if (prefixes.size() > 1 || local.size() > 1) emit("diagnostic", signature, span(method.getName()),
                Map.of("code", "MAPPING_ANNOTATION_CONFLICT", "severity", "error", "message", "Multiple mapping annotations on one declaration"));
            for (Annotation prefix : prefixes) for (Annotation a : local)
                emit("mapping", signature, span(a), Map.of("type", owner, "signature", signature, "classMapping", attributes(prefix),
                    "methodMapping", attributes(a), "typeSpan", span(prefix == null ? type.getName() : prefix)));
        }
        return true;
    }

    @Override public boolean visit(MethodInvocation call) {
        if (call.getName().getIdentifier().equals("registerMapping")) candidate("programmatic", call.getName(), "registerMapping");
        return true;
    }
}
