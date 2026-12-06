package ftv.analyze.analysis.utils;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CCompilerTest {

    private final CCompiler compiler = new CCompiler();

    @Test
    void compilesValidC() {
        assumeGcc();
        CCompiler.CompileResult result = compiler.compile("""
                #include <stdio.h>
                int main(void) {
                    puts("ok");
                    return 0;
                }
                """.getBytes(StandardCharsets.UTF_8));
        assertTrue(result.success(), result.details());
    }

    @Test
    void reportsCompilationError() {
        assumeGcc();
        CCompiler.CompileResult result = compiler.compile("int main(void) { return 0 }".getBytes(StandardCharsets.UTF_8));
        assertFalse(result.success());
        assertTrue(result.details().contains("error"), result.details());
    }

    private static void assumeGcc() {
        Assumptions.assumeTrue(gccAvailable(), "gcc is not installed");
    }

    private static boolean gccAvailable() {
        try {
            Process process = new ProcessBuilder("gcc", "--version")
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start();
            return process.waitFor(5, TimeUnit.SECONDS) && process.exitValue() == 0;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
