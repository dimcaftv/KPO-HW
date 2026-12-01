package ftv.analyze.analysis.utils;

import ftv.analyze.analysis.AnalysisException;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class CCompiler {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);
    private static final int MAX_LOG_BYTES = 1024;

    public CompileResult compile(byte[] source) {
        Path workspace = null;
        try {
            workspace = Files.createTempDirectory("analyze-");
            Path sourceFile = workspace.resolve("source.c");
            Path objectFile = workspace.resolve("source.o");
            Path logFile = workspace.resolve("gcc.log");
            Files.write(sourceFile, source);

            ProcessBuilder builder = new ProcessBuilder(List.of(
                    "gcc", "-x", "c", "-std=gnu17", "-Wall", "-Wextra", "-fmax-errors=25",
                    "-c", sourceFile.getFileName().toString(),
                    "-o", objectFile.getFileName().toString()));
            builder.directory(workspace.toFile());
            builder.redirectErrorStream(true);
            builder.redirectOutput(logFile.toFile());
            builder.environment().put("LC_ALL", "C");

            Process process;
            try {
                process = builder.start();
            } catch (IOException e) {
                throw new AnalysisException("compile", "gcc is not available: " + e.getMessage());
            }

            if (!process.waitFor(TIMEOUT.toSeconds(), TimeUnit.SECONDS)) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
                throw new AnalysisException("compile", "gcc timed out after " + TIMEOUT.toSeconds() + "s");
            }

            String log = readLog(logFile);
            int exitCode = process.exitValue();
            if (exitCode == 0) {
                return new CompileResult(true, log.isBlank() ? "gcc exit 0" : "gcc exit 0; warnings:\n" + log);
            }
            return new CompileResult(false, log.isBlank() ? "gcc exit " + exitCode : "gcc exit " + exitCode + ":\n" + log);
        } catch (IOException e) {
            throw new AnalysisException("compile", "compilation I/O error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AnalysisException("compile", "compilation interrupted");
        } finally {
            deleteQuietly(workspace);
        }
    }

    private static String readLog(Path logFile) {
        if (!Files.isRegularFile(logFile)) {
            return "";
        }
        try (InputStream in = Files.newInputStream(logFile)) {
            byte[] bytes = in.readNBytes(MAX_LOG_BYTES);
            String log = new String(bytes, StandardCharsets.UTF_8).strip();
            return Files.size(logFile) > MAX_LOG_BYTES ? log + "\n... (log truncated)" : log;
        } catch (IOException e) {
            return "";
        }
    }

    private static void deleteQuietly(Path dir) {
        try {
            FileSystemUtils.deleteRecursively(dir);
        } catch (IOException ignored) {
        }
    }

    public record CompileResult(boolean success, String details) {
    }
}
