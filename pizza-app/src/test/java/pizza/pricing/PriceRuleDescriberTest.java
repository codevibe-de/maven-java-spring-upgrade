package pizza.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PriceRuleDescriberTest {

    @Test
    void describeAll() {
        List<String> descriptions = PriceRuleDescriber.describeAll(Arrays.<PriceRule>asList(
                new PercentageDiscount(new BigDecimal("6.5")),
                new FixedAmountDiscount(new BigDecimal("2")),
                new FreeDelivery(new BigDecimal("20")),
                new FreeDelivery(BigDecimal.ZERO)
        ));

        assertThat(descriptions).containsExactly(
                "6,5 % Rabatt auf alle Produkte",
                "2,00 EUR Treuerabatt pro Bestellung",
                "Kostenlose Lieferung ab 20,00 EUR Bestellwert",
                "Lieferung immer kostenlos"
        );
    }
}
