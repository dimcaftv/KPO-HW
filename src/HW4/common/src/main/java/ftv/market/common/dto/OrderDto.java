package ftv.market.common.dto;

import java.math.BigDecimal;

public record OrderDto(
        String id,
        String userId,
        BigDecimal amount,
        String description,
        OrderStatus status
) {
}
