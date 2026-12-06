package ftv.gateway.client;

import ftv.common.dto.SubmissionDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Component
public class StoreClient {

    private final RestClient restClient;

    public StoreClient(@Qualifier("storeRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public SubmissionDto save(String studentId, String assignmentId, MultipartFile file) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("studentId", studentId);
        body.add("assignmentId", assignmentId);
        body.add("file", file.getResource());

        try {
            SubmissionDto submission = restClient.post()
                    .uri("/api/submissions/save")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(SubmissionDto.class);
            if (submission == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Store returned empty submission");
            }
            return submission;
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Store error: HTTP " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Store is unavailable", e);
        }
    }

    public String openApiDocs() {
        try {
            String docs = restClient.get()
                    .uri("/v3/api-docs")
                    .retrieve()
                    .body(String.class);
            if (docs == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Store returned empty OpenAPI document");
            }
            return docs;
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Store error: HTTP " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Store is unavailable", e);
        }
    }
}
