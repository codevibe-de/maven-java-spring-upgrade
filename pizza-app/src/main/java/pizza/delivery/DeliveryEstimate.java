package pizza.delivery;

import java.util.Objects;

/**
 * Result of a delivery time estimation.
 */
public final class DeliveryEstimate {

    private final Long orderId;
    private final int minutes;
    private final String correlationId;

    public DeliveryEstimate(Long orderId, int minutes, String correlationId) {
        this.orderId = orderId;
        this.minutes = minutes;
        this.correlationId = correlationId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public int getMinutes() {
        return minutes;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DeliveryEstimate that = (DeliveryEstimate) o;
        return minutes == that.minutes
                && Objects.equals(orderId, that.orderId)
                && Objects.equals(correlationId, that.correlationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, minutes, correlationId);
    }

    @Override
    public String toString() {
        return "DeliveryEstimate{" +
                "orderId=" + orderId +
                ", minutes=" + minutes +
                ", correlationId='" + correlationId + '\'' +
                '}';
    }
}
