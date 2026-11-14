package pizza.order;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void remainingMinutes_addUpLaterSteps() {
        assertThat(OrderStatus.NEW.getRemainingMinutes()).isEqualTo(32);
        assertThat(OrderStatus.CONFIRMED.getRemainingMinutes()).isEqualTo(30);
        assertThat(OrderStatus.BAKING.getRemainingMinutes()).isEqualTo(27);
        assertThat(OrderStatus.OUT_FOR_DELIVERY.getRemainingMinutes()).isEqualTo(15);
        assertThat(OrderStatus.DELIVERED.getRemainingMinutes()).isZero();
        assertThat(OrderStatus.CANCELLED.getRemainingMinutes()).isZero();
    }

    @Test
    void everyStatusHasALabel() {
        for (OrderStatus status : OrderStatus.values()) {
            assertThat(status.getLabel()).isNotBlank();
        }
        assertThat(OrderStatus.OUT_FOR_DELIVERY.getLabel()).isEqualTo("Fahrer ist unterwegs");
    }
}
