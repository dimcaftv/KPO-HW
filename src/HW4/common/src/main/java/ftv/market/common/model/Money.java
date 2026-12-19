package ftv.market.common.model;

import ftv.market.common.exceptions.InvalidMoneyException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Money(BigDecimal value) {

    public static final int SCALE = 2;
    public static final int MAX_INTEGER_DIGITS = 17;

    public Money {
        if (value == null) {
            throw new InvalidMoneyException("amount is required");
        }
        if (value.signum() < 0) {
            throw new InvalidMoneyException("amount must be positive");
        }
        if (value.stripTrailingZeros().scale() > SCALE) {
            throw new InvalidMoneyException("amount must have at most 2 decimal places");
        }
        if (value.precision() - value.scale() > MAX_INTEGER_DIGITS) {
            throw new InvalidMoneyException("amount is too large");
        }
        value = value.setScale(SCALE, RoundingMode.UNNECESSARY);
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO);
    }

    public static Money positive(BigDecimal value) {
        Money money = new Money(value);
        if (money.value.signum() == 0) {
            throw new InvalidMoneyException("amount must be positive");
        }
        return money;
    }

    public boolean isPositive() {
        return value.signum() > 0;
    }
}
