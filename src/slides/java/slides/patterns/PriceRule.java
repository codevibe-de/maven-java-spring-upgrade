package slides.patterns;

import java.math.BigDecimal;

/// The price rules of the guiding application as of branch 214, reduced to what the slides need.
public sealed interface PriceRule {

    record PercentageDiscount(BigDecimal percent) implements PriceRule {
    }

    record FixedAmountDiscount(BigDecimal amount) implements PriceRule {
    }

    record FreeDelivery(BigDecimal minimumOrderValue) implements PriceRule {
    }
}
