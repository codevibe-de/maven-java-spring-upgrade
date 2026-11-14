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
        String label;
        switch (this) {
            case NEW:
                label = "Bestellung eingegangen";
                break;
            case CONFIRMED:
                label = "Bestellung bestätigt";
                break;
            case BAKING:
                label = "Pizza im Ofen";
                break;
            case OUT_FOR_DELIVERY:
                label = "Fahrer ist unterwegs";
                break;
            case DELIVERED:
                label = "Zugestellt";
                break;
            case CANCELLED:
                label = "Storniert";
                break;
            default:
                throw new IllegalStateException("Unknown status: " + this);
        }
        return label;
    }

    /**
     * Rough number of minutes until the order arrives. Every step adds the time of all later
     * steps, hence the deliberate fall-through.
     */
    public int getRemainingMinutes() {
        int minutes = 0;
        switch (this) {
            case NEW:
                minutes += 2;
                // fall through
            case CONFIRMED:
                minutes += 3;
                // fall through
            case BAKING:
                minutes += 12;
                // fall through
            case OUT_FOR_DELIVERY:
                minutes += 15;
                break;
            case DELIVERED:
            case CANCELLED:
                break;
            default:
                throw new IllegalStateException("Unknown status: " + this);
        }
        return minutes;
    }
}
