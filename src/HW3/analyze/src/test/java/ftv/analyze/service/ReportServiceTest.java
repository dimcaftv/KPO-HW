package ftv.analyze.service;

import ftv.analyze.analysis.ProjectAnalyzer;
import ftv.analyze.client.StoreClient;
import ftv.analyze.storage.ReportStore;
import ftv.common.dto.BuildReportDto;
import ftv.common.dto.BuildStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportServiceTest {

    private final StoreClient storeClient = mock(StoreClient.class);
    private final ProjectAnalyzer analyzer = mock(ProjectAnalyzer.class);
    private final ReportStore reportStore = mock(ReportStore.class);
    private final ReportService service = new ReportService(storeClient, analyzer, reportStore);

    @Test
    void returnsExistingReportWithoutAnalyzingAgain() {
        BuildReportDto existing = new BuildReportDto(
                "r1", "sub-1", "ivanov", "hw-1", BuildStatus.PASSED, List.of());
        when(reportStore.findBySubmission("sub-1")).thenReturn(Optional.of(existing));

        assertSame(existing, service.create("sub-1"));
        verifyNoInteractions(storeClient, analyzer);
        verify(reportStore, never()).save(any());
    }
}
