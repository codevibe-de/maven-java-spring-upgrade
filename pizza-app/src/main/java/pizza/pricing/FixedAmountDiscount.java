package pizza.pricing;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Reduces the goods total by a fixed amount, e.g. for loyal customers.
 */
public final class FixedAmountDiscount implements PriceRule {

    private final BigDecimal amount;

    public FixedAmountDiscount(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public <R> R accept(PriceRuleVisitor<R> visitor) {
        return visitor.visitFixedAmountDiscount(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        FixedAmountDiscount that = (FixedAmountDiscount) o;
        return amount.compareTo(that.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "FixedAmountDiscount{amount=" + amount + '}';
    }
}
