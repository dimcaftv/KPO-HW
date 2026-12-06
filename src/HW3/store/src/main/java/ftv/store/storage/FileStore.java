package ftv.store.storage;

import ftv.common.dto.SubmissionDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;


@Component
public class FileStore {

    private final Path artifactsDir;
    private final Path submissionsDir;
    private final ObjectMapper objectMapper;

    public FileStore(@Value("${store.data-dir:data}") String dataDir, ObjectMapper objectMapper) {
        Path root = Path.of(dataDir).toAbsolutePath().normalize();
        this.artifactsDir = root.resolve("artifacts");
        this.submissionsDir = root.resolve("submissions");
        this.objectMapper = objectMapper;
        try {
            Files.createDirectories(artifactsDir);
            Files.createDirectories(submissionsDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create store directories in " + root, e);
        }
    }

    public SubmissionDto save(String studentId, String assignmentId, MultipartFile file) {
        String artifactId = storeArtifact(file);
        SubmissionDto submission = new SubmissionDto(
                UUID.randomUUID().toString(), studentId, assignmentId, artifactId, Instant.now());
        try {
            objectMapper.writeValue(submissionsDir.resolve(submission.id() + ".json").toFile(), submission);
        } catch (JacksonException e) {
            throw new IllegalStateException("Cannot save submission " + submission.id(), e);
        }
        return submission;
    }

    public Optional<SubmissionDto> findSubmission(String submissionId) {
        String id = parseUUID(submissionId);
        if (id == null) {
            return Optional.empty();
        }
        Path file = submissionsDir.resolve(id + ".json");
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(file.toFile(), SubmissionDto.class));
        } catch (JacksonException e) {
            throw new IllegalStateException("Cannot read submission " + id, e);
        }
    }

    public Optional<Resource> findArtifact(String artifactId) {
        String id = parseUUID(artifactId);
        if (id == null) {
            return Optional.empty();
        }
        Path file = artifactsDir.resolve(id);
        return Files.isRegularFile(file) ? Optional.of(new FileSystemResource(file)) : Optional.empty();
    }

    private String storeArtifact(MultipartFile file) {
        String artifactId = UUID.randomUUID().toString();
        try {
            InputStream in = file.getInputStream();
            Files.copy(in, artifactsDir.resolve(artifactId));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot store artifact " + artifactId, e);
        }
        return artifactId;
    }

    private static String parseUUID(String id) {
        try {
            return UUID.fromString(id).toString();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
