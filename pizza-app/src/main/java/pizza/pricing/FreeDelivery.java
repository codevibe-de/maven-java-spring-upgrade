package pizza.pricing;

import java.math.BigDecimal;

/**
 * Waives the delivery fee once the goods total reaches a minimum order value.
 * <p>
 * The minimum order value is stored without trailing zeros, see {@link PercentageDiscount}.
 */
public record FreeDelivery(BigDecimal minimumOrderValue) implements PriceRule {

    public FreeDelivery {
        if (minimumOrderValue == null || minimumOrderValue.signum() < 0) {
            throw new IllegalArgumentException("minimumOrderValue must not be negative: " + minimumOrderValue);
        }
        // plain notation: 20.00 becomes 20, not 2E+1
        minimumOrderValue = new BigDecimal(minimumOrderValue.stripTrailingZeros().toPlainString());
    }
}
