package ftv.analyze.client;

import ftv.common.dto.SubmissionDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Component
public class StoreClient {

    private final RestClient restClient;

    public StoreClient(@Qualifier("storeRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public SubmissionDto getSubmission(String submissionId) {
        try {
            SubmissionDto submission = restClient.get()
                    .uri("/api/submissions/{submissionId}", submissionId)
                    .retrieve()
                    .body(SubmissionDto.class);
            if (submission == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Store returned empty submission");
            }
            return submission;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission not found: " + submissionId);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Store error: " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Store is unavailable", e);
        }
    }

    public Optional<byte[]> getArtifact(String artifactId) {
        try {
            byte[] artifact = restClient.get()
                    .uri("/api/artifacts/{artifactId}", artifactId)
                    .retrieve()
                    .body(byte[].class);
            return Optional.ofNullable(artifact);
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return Optional.empty();
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Store error: " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Store is unavailable", e);
        }
    }
}
