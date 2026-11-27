package pizza.pricing;

import java.math.BigDecimal;

/**
 * Reduces the goods total by a percentage, e.g. on discount days.
 * <p>
 * The percentage is stored without trailing zeros, so that {@code 10} and {@code 10.0} are equal:
 * a record compares its components with {@code equals}, and {@link BigDecimal#equals} also
 * compares the scale.
 */
public record PercentageDiscount(BigDecimal percent) implements PriceRule {

    public PercentageDiscount {
        if (percent == null || percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("percent must be between 0 and 100: " + percent);
        }
        // plain notation: 20.00 becomes 20, not 2E+1
        percent = new BigDecimal(percent.stripTrailingZeros().toPlainString());
    }
}
