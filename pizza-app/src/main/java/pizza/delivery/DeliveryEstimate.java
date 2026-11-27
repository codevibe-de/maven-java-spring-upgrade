package pizza.delivery;

/**
 * Result of a delivery time estimation.
 */
public record DeliveryEstimate(Long orderId, int minutes, String correlationId) {
}
