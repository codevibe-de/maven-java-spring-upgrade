package pizza.order;

/**
 * Life cycle of an order.
 */
public enum OrderStatus {
    NEW,
    CONFIRMED,
    BAKING,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;

    /**
     * German text for customers.
     */
    public String getLabel() {
        return switch (this) {
            case NEW -> "Bestellung eingegangen";
            case CONFIRMED -> "Bestellung bestätigt";
            case BAKING -> "Pizza im Ofen";
            case OUT_FOR_DELIVERY -> "Fahrer ist unterwegs";
            case DELIVERED -> "Zugestellt";
            case CANCELLED -> "Storniert";
        };
    }

    /**
     * Rough number of minutes until the order arrives: the time of this step plus the time of all
     * later steps.
     */
    public int getRemainingMinutes() {
        return switch (this) {
            case NEW -> 2 + CONFIRMED.getRemainingMinutes();
            case CONFIRMED -> 3 + BAKING.getRemainingMinutes();
            case BAKING -> 12 + OUT_FOR_DELIVERY.getRemainingMinutes();
            case OUT_FOR_DELIVERY -> 15;
            case DELIVERED, CANCELLED -> 0;
        };
    }
}
