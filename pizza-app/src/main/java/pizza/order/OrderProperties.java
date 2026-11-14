package pizza.order;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;

/**
 * Order settings, bound JavaBean style (getters and setters).
 */
@ConfigurationProperties("app.order")
public class OrderProperties {

    private Integer deliveryTimeInMinutes;

    private List<String> discountDays;

    private Double discountRate;

    private BigDecimal deliveryFee;

    private BigDecimal freeDeliveryFrom;

    public Integer getDeliveryTimeInMinutes() {
        return deliveryTimeInMinutes;
    }

    public void setDeliveryTimeInMinutes(Integer deliveryTimeInMinutes) {
        this.deliveryTimeInMinutes = deliveryTimeInMinutes;
    }

    public List<String> getDiscountDays() {
        return discountDays;
    }

    public void setDiscountDays(List<String> discountDays) {
        this.discountDays = discountDays;
    }

    public Double getDiscountRate() {
        return discountRate;
    }

    public void setDiscountRate(Double discountRate) {
        this.discountRate = discountRate;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public BigDecimal getFreeDeliveryFrom() {
        return freeDeliveryFrom;
    }

    public void setFreeDeliveryFrom(BigDecimal freeDeliveryFrom) {
        this.freeDeliveryFrom = freeDeliveryFrom;
    }

    @Override
    public String toString() {
        return "OrderProperties{" +
                "deliveryTimeInMinutes=" + deliveryTimeInMinutes +
                ", discountDays=" + discountDays +
                ", discountRate=" + discountRate +
                ", deliveryFee=" + deliveryFee +
                ", freeDeliveryFrom=" + freeDeliveryFrom +
                '}';
    }
}
