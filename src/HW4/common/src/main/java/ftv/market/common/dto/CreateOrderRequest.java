package ftv.market.common.dto;

import java.math.BigDecimal;

public record CreateOrderRequest(
        String userId,
        BigDecimal amount,
        String description
) {
}
