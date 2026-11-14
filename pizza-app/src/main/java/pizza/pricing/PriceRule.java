package pizza.pricing;

/**
 * A rule that changes the price of an order. New operations on rules are added as
 * {@link PriceRuleVisitor} implementations, so the rule classes themselves stay untouched.
 */
public interface PriceRule {

    <R> R accept(PriceRuleVisitor<R> visitor);
}
