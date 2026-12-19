package ftv.market.common.money;

import ftv.market.common.exceptions.InvalidMoneyException;
import ftv.market.common.model.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void normalizesValidAmountToTwoDecimals() {
        Money money = new Money(new BigDecimal("100"));

        assertEquals(new BigDecimal("100.00"), money.value());
        assertTrue(money.isPositive());
    }

    @Test
    void allowsZeroForBalancesButNotForPositiveAmounts() {
        Money zero = Money.zero();

        assertEquals(new BigDecimal("0.00"), zero.value());
        assertFalse(zero.isPositive());
        assertThrows(InvalidMoneyException.class, () -> Money.positive(BigDecimal.ZERO));
    }

    @Test
    void rejectsNullNegativePreciseAndTooLargeAmounts() {
        assertThrows(InvalidMoneyException.class, () -> new Money(null));
        assertThrows(InvalidMoneyException.class, () -> new Money(new BigDecimal("-1")));
        assertThrows(InvalidMoneyException.class, () -> new Money(new BigDecimal("1.005")));
        assertThrows(InvalidMoneyException.class, () -> new Money(new BigDecimal("100000000000000000")));
        assertThrows(InvalidMoneyException.class, () -> new Money(new BigDecimal("1E+1000000")));
    }

    @Test
    void acceptsMaximumDatabaseValue() {
        Money money = new Money(new BigDecimal("99999999999999999.99"));

        assertEquals(new BigDecimal("99999999999999999.99"), money.value());
    }
}
