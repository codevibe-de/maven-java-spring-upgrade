package pizza.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PriceCalculatorTest {

    private static final BigDecimal FEE = new BigDecimal("2.50");

    @Test
    void noRules_addsDeliveryFee() {
        BigDecimal total = PriceCalculator.calculateTotal(new BigDecimal("10.00"), FEE, Collections.<PriceRule>emptyList());

        assertThat(total).isEqualByComparingTo("12.50");
    }

    @Test
    void percentageDiscount_reducesGoodsOnly() {
        BigDecimal total = PriceCalculator.calculateTotal(new BigDecimal("10.00"), FEE,
                Collections.<PriceRule>singletonList(new PercentageDiscount(new BigDecimal("10"))));

        assertThat(total).isEqualByComparingTo("11.50");
    }

    @Test
    void fixedAmountDiscount_neverBelowZero() {
        BigDecimal total = PriceCalculator.calculateTotal(new BigDecimal("1.50"), FEE,
                Collections.<PriceRule>singletonList(new FixedAmountDiscount(new BigDecimal("2.00"))));

        assertThat(total).isEqualByComparingTo("2.50");
    }

    @Test
    void freeDelivery_whenMinimumReached() {
        BigDecimal total = PriceCalculator.calculateTotal(new BigDecimal("20.00"), FEE,
                Collections.<PriceRule>singletonList(new FreeDelivery(new BigDecimal("20.00"))));

        assertThat(total).isEqualByComparingTo("20.00");
    }

    @Test
    void freeDelivery_notWhenMinimumMissed() {
        BigDecimal total = PriceCalculator.calculateTotal(new BigDecimal("19.99"), FEE,
                Collections.<PriceRule>singletonList(new FreeDelivery(new BigDecimal("20.00"))));

        assertThat(total).isEqualByComparingTo("22.49");
    }

    @Test
    void allRules_appliedInOrder() {
        // 30.00 - 6.5 % = 28.05, - 2.00 = 26.05, delivery free (based on 30.00 before discounts)
        BigDecimal total = PriceCalculator.calculateTotal(new BigDecimal("30.00"), FEE, Arrays.<PriceRule>asList(
                new PercentageDiscount(new BigDecimal("6.5")),
                new FixedAmountDiscount(new BigDecimal("2.00")),
                new FreeDelivery(new BigDecimal("20.00"))
        ));

        assertThat(total).isEqualByComparingTo("26.05");
    }

    @Test
    void invalidRules_rejected() {
        assertThatThrownBy(() -> new PercentageDiscount(new BigDecimal("101")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new FixedAmountDiscount(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rulesAreValueObjects() {
        assertThat(new PercentageDiscount(new BigDecimal("10")))
                .isEqualTo(new PercentageDiscount(new BigDecimal("10.0")))
                .hasSameHashCodeAs(new PercentageDiscount(new BigDecimal("10.0")));
    }
}
