package ftv.store.storage;

import ftv.common.dto.SubmissionDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStoreTest {

    @TempDir
    Path dataDir;

    @Test
    void savesAndReturnsSubmissionAndArtifact() throws Exception {
        FileStore store = new FileStore(dataDir.toString(), new ObjectMapper());
        byte[] source = "int main(void) { return 0; }".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "src/main.c", "text/plain", source);

        SubmissionDto saved = store.save("student-1", "hw-1", file);

        assertEquals(saved, store.findSubmission(saved.id()).orElseThrow());
        Resource artifact = store.findArtifact(saved.artifactId()).orElseThrow();
        assertArrayEquals(source, artifact.getContentAsByteArray());
    }

    @Test
    void returnsEmptyForUnknownOrUnsafeIds() {
        FileStore store = new FileStore(dataDir.toString(), new ObjectMapper());

        assertTrue(store.findSubmission("unknown").isEmpty());
        assertTrue(store.findSubmission("../../submissions").isEmpty());
        assertTrue(store.findArtifact("../../etc/passwd").isEmpty());
    }
}
