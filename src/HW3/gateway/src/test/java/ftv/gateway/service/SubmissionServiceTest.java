package ftv.gateway.service;

import ftv.common.dto.BuildReportDto;
import ftv.common.dto.BuildStatus;
import ftv.common.dto.SubmissionDto;
import ftv.gateway.client.AnalyzeClient;
import ftv.gateway.client.StoreClient;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SubmissionServiceTest {

    private final StoreClient storeClient = mock(StoreClient.class);
    private final AnalyzeClient analyzeClient = mock(AnalyzeClient.class);
    private final SubmissionService service = new SubmissionService(storeClient, analyzeClient);

    @Test
    void savesSubmissionThenReturnsAnalysisReport() {
        MockMultipartFile file = new MockMultipartFile("file", "main.c", "text/plain", "int main(void) {}".getBytes());
        SubmissionDto submission = new SubmissionDto("sub-1", "ivanov", "hw-1", "art-1", Instant.now());
        BuildReportDto report = new BuildReportDto(
                "rep-1", "sub-1", "ivanov", "hw-1", BuildStatus.PASSED, List.of());
        when(storeClient.save("ivanov", "hw-1", file)).thenReturn(submission);
        when(analyzeClient.createReport("sub-1")).thenReturn(report);

        assertSame(report, service.submit("ivanov", "hw-1", file));

        var order = inOrder(storeClient, analyzeClient);
        order.verify(storeClient).save("ivanov", "hw-1", file);
        order.verify(analyzeClient).createReport("sub-1");
    }

    @Test
    void reportsSavedSubmissionWhenAnalysisFails() {
        MockMultipartFile file = new MockMultipartFile("file", "main.c", "text/plain", new byte[]{1});
        when(storeClient.save(any(), any(), any()))
                .thenReturn(new SubmissionDto("sub-1", "ivanov", "hw-1", "art-1", Instant.now()));
        when(analyzeClient.createReport("sub-1"))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze is unavailable"));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> service.submit("ivanov", "hw-1", file));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, e.getStatusCode());
        assertTrue(e.getReason().contains("sub-1"));
        assertTrue(e.getReason().contains("Analyze is unavailable"));
    }
}
