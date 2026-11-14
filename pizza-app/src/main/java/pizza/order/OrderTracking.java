package pizza.order;

import java.util.Objects;

/**
 * Read model for the tracking endpoint.
 */
public final class OrderTracking {

    private final Long orderId;
    private final OrderStatus status;
    private final String statusText;
    private final int remainingMinutes;

    public OrderTracking(Long orderId, OrderStatus status, String statusText, int remainingMinutes) {
        this.orderId = orderId;
        this.status = status;
        this.statusText = statusText;
        this.remainingMinutes = remainingMinutes;
    }

    public static OrderTracking of(Order order) {
        OrderStatus status = order.getStatus();
        return new OrderTracking(order.getId(), status, status.getLabel(), status.getRemainingMinutes());
    }

    public Long getOrderId() {
        return orderId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getStatusText() {
        return statusText;
    }

    public int getRemainingMinutes() {
        return remainingMinutes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        OrderTracking that = (OrderTracking) o;
        return remainingMinutes == that.remainingMinutes
                && Objects.equals(orderId, that.orderId)
                && status == that.status
                && Objects.equals(statusText, that.statusText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, status, statusText, remainingMinutes);
    }

    @Override
    public String toString() {
        return "OrderTracking{" +
                "orderId=" + orderId +
                ", status=" + status +
                ", statusText='" + statusText + '\'' +
                ", remainingMinutes=" + remainingMinutes +
                '}';
    }
}
