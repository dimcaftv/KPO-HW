package ftv.market.gateway.client;

import ftv.market.common.dto.AccountDto;
import ftv.market.common.dto.CreateAccountRequest;
import ftv.market.common.dto.TopUpRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.function.Supplier;

@Component
public class PaymentsClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public PaymentsClient(@Qualifier("paymentsRestClient") RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public AccountDto create(CreateAccountRequest request) {
        return execute(() -> restClient.post()
                .uri("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AccountDto.class));
    }

    public AccountDto topUp(String userId, TopUpRequest request) {
        return execute(() -> restClient.post()
                .uri("/api/accounts/{userId}/top-up", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AccountDto.class));
    }

    public AccountDto get(String userId) {
        return execute(() -> restClient.get()
                .uri("/api/accounts/{userId}", userId)
                .retrieve()
                .body(AccountDto.class));
    }

    private <T> T execute(Supplier<T> call) {
        try {
            T result = call.get();
            if (result == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Payments returned empty response");
            }
            return result;
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(e.getStatusCode(), errorDetail(e), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Payments is unavailable", e);
        }
    }

    private String errorDetail(RestClientResponseException e) {
        try {
            ErrorBody body = objectMapper.readValue(e.getResponseBodyAsString(), ErrorBody.class);
            if (body != null && body.detail() != null && !body.detail().isBlank()) {
                return body.detail();
            }
        } catch (Exception ignored) {
        }
        return "Payments error: HTTP " + e.getStatusCode().value();
    }

    private record ErrorBody(String detail) {
    }
}
