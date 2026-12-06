package ftv.analyze.repositories;

import ftv.analyze.models.ReportsList;
import ftv.common.dto.BuildReportDto;
import ftv.common.dto.BuildStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportsRepositoryTest {

    @TempDir
    Path dataDir;

    @Test
    void savesReportsAndSurvivesRestart() {
        ReportsList reports = new ReportsList();
        ReportsRepository store = new ReportsRepository(dataDir.toString(), new ObjectMapper());
        reports.addReport(report("r1", "sub-r1", "hw-1", BuildStatus.PASSED));
        reports.addReport(report("r2", "sub-r2", "hw-2", BuildStatus.FAILED));
        reports.addReport(report("r3", "sub-r3", "hw-1", BuildStatus.FAILED));
        store.save(reports);

        List<BuildReportDto> hw1 = reports.findByAssignment("hw-1");
        assertEquals(2, hw1.size());

        ReportsRepository reloaded = new ReportsRepository(dataDir.toString(), new ObjectMapper());
        reports = reloaded.load();
        assertEquals(2, reports.findByAssignment("hw-1").size());
        assertTrue(reports.findByAssignment("missing").isEmpty());
    }


    private static BuildReportDto report(String id, String submissionId, String assignmentId, BuildStatus status) {
        return new BuildReportDto(id, submissionId, "ivanov", assignmentId, status, List.of());
    }
}
