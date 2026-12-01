package ftv.analyze.storage;

import ftv.common.dto.BuildReportDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ReportStore {

    private static final TypeReference<List<BuildReportDto>> REPORT_LIST = new TypeReference<>() {
    };

    private final Path file;
    private final ObjectMapper objectMapper;
    private final List<BuildReportDto> reports;

    public ReportStore(@Value("${analyze.data-dir:data}") String dataDir, ObjectMapper objectMapper) {
        Path root = Path.of(dataDir).toAbsolutePath().normalize();
        this.file = root.resolve("reports.json");
        this.objectMapper = objectMapper;
        try {
            Files.createDirectories(root);
            this.reports = load();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot initialize report store in " + root, e);
        }
    }

    public synchronized BuildReportDto save(BuildReportDto report) {
        reports.add(report);
        try {
            persist();
        } catch (IOException | JacksonException e) {
            reports.removeLast();
            throw new IllegalStateException("Cannot save report " + report.id(), e);
        }
        return report;
    }

    public synchronized Optional<BuildReportDto> findBySubmission(String submissionId) {
        return reports.stream().filter(report -> report.submissionId().equals(submissionId)).findFirst();
    }

    public synchronized List<BuildReportDto> findByAssignment(String assignmentId) {
        return reports.stream().filter(report -> report.assignmentId().equals(assignmentId)).toList();
    }

    private List<BuildReportDto> load() throws IOException {
        if (!Files.isRegularFile(file) || Files.size(file) == 0) {
            return new ArrayList<>();
        }
        try {
            return new ArrayList<>(objectMapper.readValue(file.toFile(), REPORT_LIST));
        } catch (JacksonException e) {
            throw new IllegalStateException("Cannot read reports from " + file, e);
        }
    }

    private void persist() throws IOException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        objectMapper.writeValue(temp.toFile(), reports);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
