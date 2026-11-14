package pizza.pricing;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Describes price rules in German for customers, e.g. on the "offers" endpoint.
 */
public class PriceRuleDescriber implements PriceRuleVisitor<String> {

    public static List<String> describeAll(List<PriceRule> rules) {
        PriceRuleDescriber describer = new PriceRuleDescriber();
        List<String> descriptions = new ArrayList<String>();
        for (PriceRule rule : rules) {
            descriptions.add(rule.accept(describer));
        }
        return descriptions;
    }

    @Override
    public String visitPercentageDiscount(PercentageDiscount rule) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.GERMANY);
        format.setMaximumFractionDigits(2);
        return format.format(rule.getPercent()) + " % Rabatt auf alle Produkte";
    }

    @Override
    public String visitFixedAmountDiscount(FixedAmountDiscount rule) {
        return euro(rule.getAmount()) + " Treuerabatt pro Bestellung";
    }

    @Override
    public String visitFreeDelivery(FreeDelivery rule) {
        if (rule.getMinimumOrderValue().signum() == 0) {
            return "Lieferung immer kostenlos";
        }
        return "Kostenlose Lieferung ab " + euro(rule.getMinimumOrderValue()) + " Bestellwert";
    }

    private static String euro(BigDecimal amount) {
        return String.format(Locale.GERMANY, "%.2f EUR", amount);
    }
}
