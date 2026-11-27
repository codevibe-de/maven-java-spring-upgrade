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
                case PercentageDiscount(BigDecimal percent) -> {
                    BigDecimal discount = goodsTotal.multiply(percent).divide(HUNDRED, 4, RoundingMode.HALF_UP);
                    goodsTotal = goodsTotal.subtract(discount);
                }
                case FixedAmountDiscount(BigDecimal amount) ->
                        goodsTotal = goodsTotal.subtract(amount).max(BigDecimal.ZERO);
                // the minimum order value refers to the goods before any discount
                case FreeDelivery(BigDecimal minimum) when basePrice.compareTo(minimum) >= 0 -> fee = BigDecimal.ZERO;
                case FreeDelivery(BigDecimal minimum) -> {
                    // minimum not reached: the delivery fee stays
                }
            }
        }
        return goodsTotal.add(fee).setScale(2, RoundingMode.HALF_UP);
    }
}
