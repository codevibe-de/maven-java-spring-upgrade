package pizza.pricing;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Describes price rules in German for customers, e.g. on the "offers" endpoint.
 */
public final class PriceRuleDescriber {

    private PriceRuleDescriber() {
    }

    public static List<String> describeAll(List<PriceRule> rules) {
        List<String> descriptions = new ArrayList<String>();
        for (PriceRule rule : rules) {
            descriptions.add(describe(rule));
        }
        return descriptions;
    }

    public static String describe(PriceRule rule) {
        return switch (rule) {
            case PercentageDiscount(BigDecimal percent) -> percent(percent) + " % Rabatt auf alle Produkte";
            case FixedAmountDiscount(BigDecimal amount) -> euro(amount) + " Treuerabatt pro Bestellung";
            case FreeDelivery(BigDecimal minimum) when minimum.signum() == 0 -> "Lieferung immer kostenlos";
            case FreeDelivery(BigDecimal minimum) -> "Kostenlose Lieferung ab " + euro(minimum) + " Bestellwert";
        };
    }

    private static String percent(BigDecimal percent) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.GERMANY);
        format.setMaximumFractionDigits(2);
        return format.format(percent);
    }

    private static String euro(BigDecimal amount) {
        return String.format(Locale.GERMANY, "%.2f EUR", amount);
    }
}
