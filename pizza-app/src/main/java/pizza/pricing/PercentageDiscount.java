package pizza.pricing;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Reduces the goods total by a percentage, e.g. on discount days.
 */
public final class PercentageDiscount implements PriceRule {

    private final BigDecimal percent;

    public PercentageDiscount(BigDecimal percent) {
        if (percent == null || percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("percent must be between 0 and 100: " + percent);
        }
        this.percent = percent;
    }

    public BigDecimal getPercent() {
        return percent;
    }

    @Override
    public <R> R accept(PriceRuleVisitor<R> visitor) {
        return visitor.visitPercentageDiscount(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PercentageDiscount that = (PercentageDiscount) o;
        return percent.compareTo(that.percent) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(percent.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "PercentageDiscount{percent=" + percent + '}';
    }
}
