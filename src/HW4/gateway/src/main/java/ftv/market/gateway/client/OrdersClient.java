package ftv.market.gateway.client;

import ftv.market.common.dto.CreateOrderRequest;
import ftv.market.common.dto.OrderDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.function.Supplier;

@Component
public class OrdersClient {

    private static final ParameterizedTypeReference<List<OrderDto>> ORDER_LIST =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OrdersClient(@Qualifier("ordersRestClient") RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public OrderDto create(CreateOrderRequest request) {
        return execute(() -> restClient.post()
                .uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OrderDto.class));
    }

    public List<OrderDto> list(String userId) {
        return execute(() -> restClient.get()
                .uri(uri -> uri.path("/api/orders").queryParam("userId", userId).build())
                .retrieve()
                .body(ORDER_LIST));
    }

    public OrderDto get(String orderId, String userId) {
        return execute(() -> restClient.get()
                .uri("/api/orders/{orderId}?userId={userId}", orderId, userId)
                .retrieve()
                .body(OrderDto.class));
    }

    private <T> T execute(Supplier<T> call) {
        try {
            T result = call.get();
            if (result == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Orders returned empty response");
            }
            return result;
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(e.getStatusCode(), errorDetail(e), e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Orders is unavailable", e);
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
        return "Orders error: HTTP " + e.getStatusCode().value();
    }

    private record ErrorBody(String detail) {
    }
}
