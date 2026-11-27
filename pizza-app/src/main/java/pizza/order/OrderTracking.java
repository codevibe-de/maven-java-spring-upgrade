package pizza.order;

/**
 * Read model for the tracking endpoint.
 */
public record OrderTracking(Long orderId, OrderStatus status, String statusText, int remainingMinutes) {

    public static OrderTracking of(Order order) {
        OrderStatus status = order.getStatus();
        return new OrderTracking(order.getId(), status, status.getLabel(), status.getRemainingMinutes());
    }
}
