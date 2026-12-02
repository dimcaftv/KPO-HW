package ftv.gateway.controller;

import ftv.gateway.client.AnalyzeClient;
import ftv.gateway.client.StoreClient;
import ftv.gateway.service.SubmissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({SubmissionController.class, AssignmentController.class, OpenApiDocsController.class})
class GatewayApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubmissionService submissionService;

    @MockitoBean
    private AnalyzeClient analyzeClient;

    @MockitoBean
    private StoreClient storeClient;

    @Test
    void rejectsSubmissionWithoutFileAsProblemDetail() throws Exception {
        mockMvc.perform(multipart("/api/submissions/submit")
                        .param("studentId", "ivanov")
                        .param("assignmentId", "hw-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rejectsNonMultipartSubmissionAsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/submissions/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void returnsProblemDetailWhenAnalysisFailsAfterSave() throws Exception {
        when(submissionService.submit(eq("ivanov"), eq("hw-1"), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "submission sub-1 saved, but analysis failed: Analyze is unavailable"));

        mockMvc.perform(multipart("/api/submissions/submit")
                        .file(new MockMultipartFile("file", "main.c", "text/plain", "int main(void) {}".getBytes()))
                        .param("studentId", "ivanov")
                        .param("assignmentId", "hw-1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(containsString("sub-1 saved")));
    }

    @Test
    void returnsProblemDetailWhenAnalyzeIsUnavailable() throws Exception {
        when(analyzeClient.getAssignmentReports("hw-1"))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze is unavailable"));

        mockMvc.perform(get("/api/assignments/hw-1/reports"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Analyze is unavailable"));
    }

    @Test
    void proxiesStoreOpenApiDocument() throws Exception {
        when(storeClient.openApiDocs()).thenReturn("{\"openapi\":\"3.1.0\"}");

        mockMvc.perform(get("/api-docs/store"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"openapi\":\"3.1.0\"}"));
    }
}
