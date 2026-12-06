import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.dom.*;

/** Run using the same JDT as route-discovery. The caller and DTO are synthetic. */
class JdtBatchProbe {
    static boolean getterBinds(Path mirror, Path lombok, String... targets) {
        ASTParser parser = ASTParser.newParser(AST.JLS11);
        Map<String, String> options = JavaCore.getOptions();
        JavaCore.setComplianceOptions(JavaCore.VERSION_1_8, options);
        parser.setCompilerOptions(options);
        parser.setResolveBindings(true);
        parser.setBindingsRecovery(false);
        parser.setEnvironment(new String[]{lombok.toString()}, new String[]{mirror.toString()},
                              new String[]{"UTF-8"}, true);
        boolean[] seen = {false}, bound = {false};
        parser.createASTs(targets, null, new String[0], new FileASTRequestor() {
            @Override public void acceptAST(String name, CompilationUnit ast) {
                ast.accept(new ASTVisitor() {
                    @Override public boolean visit(MethodInvocation call) {
                        if (call.getName().getIdentifier().equals("getValue")) {
                            seen[0] = true;
                            IMethodBinding binding = call.resolveMethodBinding();
                            bound[0] = binding != null && !binding.isRecovered()
                                && binding.getDeclaringClass().getQualifiedName().equals("p.Dto");
                        }
                        return true;
                    }
                });
            }
        }, null);
        if (!seen[0]) throw new AssertionError("No getter call visited");
        return bound[0];
    }

    public static void main(String[] args) throws Exception {
        Path work = Path.of(args[0]).toAbsolutePath(), lombok = Path.of(args[1]).toAbsolutePath();
        Path raw = work.resolve("raw"), mirror = work.resolve("mirror");
        Files.createDirectories(raw.resolve("p"));
        Path dto = raw.resolve("p/Dto.java"), caller = raw.resolve("p/Caller.java");
        Files.writeString(dto, "package p; @lombok.Data public class Dto { private int value; }", StandardCharsets.UTF_8);
        Files.writeString(caller, "package p; class Caller { int read(Dto d) { return d.getValue(); } }", StandardCharsets.UTF_8);
        int code = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
            "-jar", lombok.toString(), "delombok", raw.toString(), "-d", mirror.toString()).inheritIO().start().waitFor();
        if (code != 0 || !Files.readString(mirror.resolve("p/Dto.java")).contains("getValue()"))
            throw new AssertionError("Delombok mirror missing a generated getter");
        boolean mixed = getterBinds(mirror, lombok, dto.toString(), caller.toString());
        boolean reversed = getterBinds(mirror, lombok, caller.toString(), dto.toString());
        boolean isolated = getterBinds(mirror, lombok, caller.toString());
        System.out.printf("getValue bound: mixed=%s, reversed=%s, isolated=%s%n", mixed, reversed, isolated);
        if (mixed || reversed || !isolated) throw new AssertionError("Unexpected JDT batch resolution");
    }
}
