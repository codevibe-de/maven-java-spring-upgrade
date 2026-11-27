package pizza.order;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;

/**
 * Order settings, bound through the record constructor (immutable, no setters).
 */
@ConfigurationProperties("app.order")
public record OrderProperties(
        Integer deliveryTimeInMinutes,
        List<String> discountDays,
        Double discountRate,
        BigDecimal deliveryFee,
        BigDecimal freeDeliveryFrom) {
}
