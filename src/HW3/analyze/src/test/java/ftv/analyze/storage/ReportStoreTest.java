package ftv.analyze.storage;

import ftv.common.dto.BuildReportDto;
import ftv.common.dto.BuildStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportStoreTest {

    @TempDir
    Path dataDir;

    @Test
    void savesReportsAndSurvivesRestart() {
        ReportStore store = new ReportStore(dataDir.toString(), new ObjectMapper());
        store.save(report("r1", "hw-1", BuildStatus.PASSED));
        store.save(report("r2", "hw-2", BuildStatus.FAILED));
        store.save(report("r3", "hw-1", BuildStatus.FAILED));

        List<BuildReportDto> hw1 = store.findByAssignment("hw-1");
        assertEquals(2, hw1.size());
        assertEquals("r3", hw1.get(0).id());
        assertEquals("r1", hw1.get(1).id());

        ReportStore reloaded = new ReportStore(dataDir.toString(), new ObjectMapper());
        assertEquals(2, reloaded.findByAssignment("hw-1").size());
        assertTrue(reloaded.findByAssignment("missing").isEmpty());
    }

    private static BuildReportDto report(String id, String assignmentId, BuildStatus status) {
        return new BuildReportDto(id, "sub-" + id, "ivanov", assignmentId, status, List.of());
    }
}
