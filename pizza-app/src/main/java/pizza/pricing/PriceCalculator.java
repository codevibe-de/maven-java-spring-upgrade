package pizza.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/**
 * Computes an order total from the goods total (base price), the delivery fee and a list of
 * {@link PriceRule}s.
 */
public final class PriceCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private PriceCalculator() {
    }

    /**
     * Applies all rules in the given order and returns the total.
     */
    public static BigDecimal calculateTotal(BigDecimal basePrice, BigDecimal deliveryFee, List<PriceRule> rules) {
        Objects.requireNonNull(basePrice, "basePrice is required");
        Objects.requireNonNull(deliveryFee, "deliveryFee is required");

        BigDecimal goodsTotal = basePrice;
        BigDecimal fee = deliveryFee;
        for (PriceRule rule : rules) {
            switch (rule) {
                case PercentageDiscount percentage -> {
                    BigDecimal discount = goodsTotal.multiply(percentage.getPercent())
                            .divide(HUNDRED, 4, RoundingMode.HALF_UP);
                    goodsTotal = goodsTotal.subtract(discount);
                }
                case FixedAmountDiscount fixed ->
                        goodsTotal = goodsTotal.subtract(fixed.getAmount()).max(BigDecimal.ZERO);
                case FreeDelivery freeDelivery -> {
                    // the minimum order value refers to the goods before any discount
                    if (basePrice.compareTo(freeDelivery.getMinimumOrderValue()) >= 0) {
                        fee = BigDecimal.ZERO;
                    }
                }
                default -> throw new IllegalArgumentException("Unknown price rule: " + rule);
            }
        }
        return goodsTotal.add(fee).setScale(2, RoundingMode.HALF_UP);
    }
}
