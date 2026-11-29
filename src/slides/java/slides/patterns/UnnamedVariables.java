package slides.patterns;

import slides.patterns.PriceRule.FixedAmountDiscount;
import slides.patterns.PriceRule.FreeDelivery;
import slides.patterns.PriceRule.PercentageDiscount;

import java.math.BigDecimal;
import java.util.Map;

/// Unnamed variables and patterns `_` (final in Java 22).
///
/// Branch 214 still has to bind `minimum` in `case FreeDelivery(BigDecimal minimum) -> ...` and
/// branch 234 binds `notFound` and `iae` without using them; with Java 22 that becomes `_`.
///
/// Run: `java -cp target/classes slides.patterns.UnnamedVariables`
public class UnnamedVariables {

    static String describe(PriceRule rule) {
        return switch (rule) {
            case PercentageDiscount(BigDecimal percent) -> percent + " % Rabatt";
            case FixedAmountDiscount(BigDecimal amount) -> amount + " EUR Rabatt";
            case FreeDelivery _ -> "Lieferung frei";       // type matters, value does not
        };
    }

    static int parseOrDefault(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException _) {               // exception not needed
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println(describe(new FreeDelivery(new BigDecimal("20"))));
        System.out.println(parseOrDefault("zwölf"));

        Map<String, Integer> pizzasPerCustomer = Map.of("Anna", 3, "Ben", 1);
        pizzasPerCustomer.forEach((_, pizzas) -> System.out.println(pizzas)); // key not needed
    }
}
