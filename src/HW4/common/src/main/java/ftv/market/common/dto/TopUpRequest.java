package ftv.market.common.dto;

import java.math.BigDecimal;

public record TopUpRequest(
        BigDecimal amount
) {
}
