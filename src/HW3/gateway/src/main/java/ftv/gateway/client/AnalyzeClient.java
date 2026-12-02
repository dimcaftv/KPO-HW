package ftv.gateway.client;

import ftv.common.dto.AssignmentReportsDto;
import ftv.common.dto.BuildReportDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AnalyzeClient {

    private final RestClient restClient;

    public AnalyzeClient(@Qualifier("analyzeRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public BuildReportDto createReport(String submissionId) {
        try {
            BuildReportDto report = restClient.post()
                    .uri(uriBuilder -> uriBuilder.path("/api/reports/create")
                            .queryParam("submissionId", submissionId)
                            .build())
                    .retrieve()
                    .body(BuildReportDto.class);
            if (report == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze returned empty report");
            }
            return report;
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Analyze error: HTTP " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze is unavailable", e);
        }
    }

    public AssignmentReportsDto getAssignmentReports(String assignmentId) {
        try {
            AssignmentReportsDto reports = restClient.get()
                    .uri("/api/reports/assignment/{assignmentId}", assignmentId)
                    .retrieve()
                    .body(AssignmentReportsDto.class);
            if (reports == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze returned empty response");
            }
            return reports;
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Analyze error: HTTP " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze is unavailable", e);
        }
    }

    public String openApiDocs() {
        try {
            String docs = restClient.get()
                    .uri("/v3/api-docs")
                    .retrieve()
                    .body(String.class);
            if (docs == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze returned empty OpenAPI document");
            }
            return docs;
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Analyze error: HTTP " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Analyze is unavailable", e);
        }
    }
}
