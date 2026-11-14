package pizza.pricing;

/**
 * Classic GoF visitor over all known {@link PriceRule} implementations.
 * <p>
 * Every new rule type requires a new method here and in every visitor - the compiler cannot tell
 * us whether a visitor handles all rule types in any other way.
 *
 * @param <R> result type of the operation
 */
public interface PriceRuleVisitor<R> {

    R visitPercentageDiscount(PercentageDiscount rule);

    R visitFixedAmountDiscount(FixedAmountDiscount rule);

    R visitFreeDelivery(FreeDelivery rule);
}
