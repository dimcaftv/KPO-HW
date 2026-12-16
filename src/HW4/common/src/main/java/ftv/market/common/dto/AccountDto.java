package ftv.market.common.dto;

import java.math.BigDecimal;

public record AccountDto(
        String userId,
        BigDecimal balance
) {
}
