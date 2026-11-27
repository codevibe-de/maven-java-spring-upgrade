package pizza.delivery;

/**
 * Input of a delivery time estimation.
 */
public record DeliveryRequest(Long orderId, String postalCode, int preparationMinutes) {
}
