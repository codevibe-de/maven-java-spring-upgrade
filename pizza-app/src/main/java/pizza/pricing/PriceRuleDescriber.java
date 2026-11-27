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
            case PercentageDiscount percentage -> percent(percentage.getPercent()) + " % Rabatt auf alle Produkte";
            case FixedAmountDiscount fixed -> euro(fixed.getAmount()) + " Treuerabatt pro Bestellung";
            case FreeDelivery freeDelivery -> {
                if (freeDelivery.getMinimumOrderValue().signum() == 0) {
                    yield "Lieferung immer kostenlos";
                }
                yield "Kostenlose Lieferung ab " + euro(freeDelivery.getMinimumOrderValue()) + " Bestellwert";
            }
            default -> throw new IllegalArgumentException("Unknown price rule: " + rule);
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
