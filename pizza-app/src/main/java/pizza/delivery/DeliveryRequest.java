package pizza.delivery;

import java.util.Objects;

/**
 * Input of a delivery time estimation.
 */
public final class DeliveryRequest {

    private final Long orderId;
    private final String postalCode;
    private final int preparationMinutes;

    public DeliveryRequest(Long orderId, String postalCode, int preparationMinutes) {
        this.orderId = orderId;
        this.postalCode = postalCode;
        this.preparationMinutes = preparationMinutes;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public int getPreparationMinutes() {
        return preparationMinutes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DeliveryRequest that = (DeliveryRequest) o;
        return preparationMinutes == that.preparationMinutes
                && Objects.equals(orderId, that.orderId)
                && Objects.equals(postalCode, that.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, postalCode, preparationMinutes);
    }

    @Override
    public String toString() {
        return "DeliveryRequest{" +
                "orderId=" + orderId +
                ", postalCode='" + postalCode + '\'' +
                ", preparationMinutes=" + preparationMinutes +
                '}';
    }
}
