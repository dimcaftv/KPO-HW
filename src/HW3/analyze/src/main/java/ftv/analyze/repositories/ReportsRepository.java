package ftv.analyze.repositories;

import ftv.analyze.models.ReportsList;
import ftv.common.dto.BuildReportDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Repository
public class ReportsRepository {

    private static final TypeReference<List<BuildReportDto>> REPORT_LIST = new TypeReference<>() {
    };

    private final Path file;
    private final ObjectMapper objectMapper;

    public ReportsRepository(@Value("${analyze.data-dir:data}") String dataDir, ObjectMapper objectMapper) {
        Path root = Path.of(dataDir).toAbsolutePath().normalize();
        this.file = root.resolve("reports.json");
        this.objectMapper = objectMapper;
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot initialize report store in " + root, e);
        }
    }

    public void save(ReportsList reports) {
        try {
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            objectMapper.writeValue(temp.toFile(), reports);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | JacksonException e) {
            throw new IllegalStateException("Cannot save reports", e);
        }
    }


    public ReportsList load() {
        try {
            if (!Files.isRegularFile(file) || Files.size(file) == 0) return new ReportsList();
            return objectMapper.readValue(file.toFile(), ReportsList.class);
        } catch (JacksonException | IOException e) {
            return new ReportsList();
        }
    }
}
