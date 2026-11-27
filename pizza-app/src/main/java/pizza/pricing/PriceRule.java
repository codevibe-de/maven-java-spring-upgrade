package pizza.pricing;

/**
 * A rule that changes the price of an order.
 * <p>
 * The interface is sealed: the compiler knows every rule type, so a {@code switch} over a
 * {@code PriceRule} without a {@code default} branch must handle all of them. Adding a new rule
 * makes every such {@code switch} fail to compile until it handles the new type.
 */
public sealed interface PriceRule permits PercentageDiscount, FixedAmountDiscount, FreeDelivery {
}
