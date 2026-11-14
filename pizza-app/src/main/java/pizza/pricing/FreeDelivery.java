package pizza.pricing;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Waives the delivery fee once the goods total reaches a minimum order value.
 */
public final class FreeDelivery implements PriceRule {

    private final BigDecimal minimumOrderValue;

    public FreeDelivery(BigDecimal minimumOrderValue) {
        if (minimumOrderValue == null || minimumOrderValue.signum() < 0) {
            throw new IllegalArgumentException("minimumOrderValue must not be negative: " + minimumOrderValue);
        }
        this.minimumOrderValue = minimumOrderValue;
    }

    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    @Override
    public <R> R accept(PriceRuleVisitor<R> visitor) {
        return visitor.visitFreeDelivery(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        FreeDelivery that = (FreeDelivery) o;
        return minimumOrderValue.compareTo(that.minimumOrderValue) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minimumOrderValue.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "FreeDelivery{minimumOrderValue=" + minimumOrderValue + '}';
    }
}
