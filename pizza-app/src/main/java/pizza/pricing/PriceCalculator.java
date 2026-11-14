package pizza.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Computes an order total from the goods total (base price), the delivery fee and a list of
 * {@link PriceRule}s.
 * <p>
 * Implemented as a stateful visitor: one instance per calculation, the visit methods mutate the
 * running totals and return {@code null} because {@link Void} is the only way to say "nothing".
 */
public class PriceCalculator implements PriceRuleVisitor<Void> {

    private final BigDecimal basePrice;
    private BigDecimal goodsTotal;
    private BigDecimal deliveryFee;

    public PriceCalculator(BigDecimal basePrice, BigDecimal deliveryFee) {
        if (basePrice == null || deliveryFee == null) {
            throw new IllegalArgumentException("basePrice and deliveryFee are required");
        }
        this.basePrice = basePrice;
        this.goodsTotal = basePrice;
        this.deliveryFee = deliveryFee;
    }

    /**
     * Convenience entry point: applies all rules in the given order and returns the total.
     */
    public static BigDecimal calculateTotal(BigDecimal basePrice, BigDecimal deliveryFee, List<PriceRule> rules) {
        PriceCalculator calculator = new PriceCalculator(basePrice, deliveryFee);
        for (PriceRule rule : rules) {
            rule.accept(calculator);
        }
        return calculator.getTotal();
    }

    @Override
    public Void visitPercentageDiscount(PercentageDiscount rule) {
        BigDecimal reduction = goodsTotal.multiply(rule.getPercent())
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        goodsTotal = goodsTotal.subtract(reduction);
        return null;
    }

    @Override
    public Void visitFixedAmountDiscount(FixedAmountDiscount rule) {
        goodsTotal = goodsTotal.subtract(rule.getAmount());
        if (goodsTotal.signum() < 0) {
            goodsTotal = BigDecimal.ZERO;
        }
        return null;
    }

    @Override
    public Void visitFreeDelivery(FreeDelivery rule) {
        // the minimum order value refers to the goods before any discount
        if (basePrice.compareTo(rule.getMinimumOrderValue()) >= 0) {
            deliveryFee = BigDecimal.ZERO;
        }
        return null;
    }

    public BigDecimal getTotal() {
        return goodsTotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP);
    }
}
