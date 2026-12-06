package ftv.analyze.analysis;

import ftv.analyze.analysis.analyzers.CProjectAnalyzer;
import ftv.analyze.analysis.checks.CompileCheck;
import ftv.analyze.analysis.checks.SourceCheck;
import ftv.analyze.analysis.utils.CCompiler;
import ftv.analyze.models.AnalysisResult;
import ftv.common.dto.BuildStatus;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CProjectAnalyzerTest {

    private final CProjectAnalyzer analyzer =
            new CProjectAnalyzer(new SourceCheck(), new CompileCheck(new CCompiler()));

    @Test
    void rejectsEmptyArtifact() {
        AnalysisResult result = analyzer.analyze(new byte[0]);

        assertEquals(BuildStatus.FAILED, result.status());
        assertEquals(1, result.checks().size());
        assertFalse(result.checks().get(0).passed());
    }

    @Test
    void rejectsArchiveWithoutCompiling() {
        AnalysisResult result = analyzer.analyze(new byte[]{'P', 'K', 3, 4, 1, 2});

        assertEquals(BuildStatus.FAILED, result.status());
        assertEquals("source", result.checks().get(0).name());
    }

    @Test
    void passesValidC() {
        assumeGcc();
        AnalysisResult result = analyzer.analyze(
                "int main(void) { return 0; }".getBytes(StandardCharsets.UTF_8));

        assertEquals(BuildStatus.PASSED, result.status());
        assertEquals(2, result.checks().size());
    }

    @Test
    void failsInvalidC() {
        assumeGcc();
        AnalysisResult result = analyzer.analyze(
                "int main(void) { return 0 }".getBytes(StandardCharsets.UTF_8));

        assertEquals(BuildStatus.FAILED, result.status());
        assertEquals("compile", result.checks().get(1).name());
        assertFalse(result.checks().get(1).passed());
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
