package pizza.delivery;

/**
 * Driver assigned to an order by the delivery service.
 */
public record DriverAssignment(Long orderId, String driver, int etaMinutes, String correlationId) {
}
