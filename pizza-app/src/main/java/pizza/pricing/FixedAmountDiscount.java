package pizza.pricing;

import java.math.BigDecimal;

/**
 * Reduces the goods total by a fixed amount, e.g. for loyal customers.
 * <p>
 * The amount is stored without trailing zeros, see {@link PercentageDiscount}.
 */
public record FixedAmountDiscount(BigDecimal amount) implements PriceRule {

    public FixedAmountDiscount {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        // plain notation: 20.00 becomes 20, not 2E+1
        amount = new BigDecimal(amount.stripTrailingZeros().toPlainString());
    }
}
