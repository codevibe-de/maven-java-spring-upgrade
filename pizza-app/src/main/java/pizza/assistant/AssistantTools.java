package pizza.assistant;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pizza.delivery.DeliveryTimeEstimator;
import pizza.order.OrderService;
import pizza.pricing.PriceRuleDescriber;
import pizza.product.Product;
import pizza.product.ProductService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Tools the order assistant may call: plain methods on the real services, described for the model.
 * <p>
 * All tools only read. Placing an order stays with the customer ({@code POST /orders}): a model
 * that can be talked into anything by a cleverly worded message must not spend the customer's money.
 */
@Component
@Profile("default | order")
public class AssistantTools {

    private final ProductService productService;
    private final OrderService orderService;
    private final DeliveryTimeEstimator deliveryTimeEstimator;

    public AssistantTools(ProductService productService, OrderService orderService,
                          DeliveryTimeEstimator deliveryTimeEstimator) {
        this.productService = productService;
        this.orderService = orderService;
        this.deliveryTimeEstimator = deliveryTimeEstimator;
    }

    @Tool(description = "Lists all products of the menu with id, name and price in EUR")
    public List<ProductInfo> listProducts() {
        var products = new ArrayList<ProductInfo>();
        for (Product product : productService.getAllProducts()) {
            products.add(ProductInfo.of(product));
        }
        return products;
    }

    @Tool(description = "Today's offers: discounts and free delivery, as German text for the customer")
    public List<String> currentOffers() {
        return PriceRuleDescriber.describeAll(orderService.getCurrentPriceRules());
    }

    @Tool(description = "Calculates the total price in EUR of an order without placing it, "
            + "including today's discounts and the delivery fee")
    public BigDecimal quoteOrder(@ToolParam(description = "Products and quantities") List<OrderLine> lines) {
        var quantities = new LinkedHashMap<String, Integer>();
        for (OrderLine line : lines) {
            quantities.merge(line.productId(), line.quantity(), Integer::sum);
        }
        return orderService.quoteOrder(quantities);
    }

    @Tool(description = "Estimates the minutes until delivery for an order placed now")
    public int estimateDeliveryMinutes(@ToolParam(description = "German postal code, e.g. 40302") String postalCode) {
        return deliveryTimeEstimator.estimateMinutes(postalCode);
    }

    public record ProductInfo(String productId, String name, Double price) {

        static ProductInfo of(Product product) {
            return new ProductInfo(product.getProductId(), product.getName(), product.getPrice());
        }
    }

    public record OrderLine(@ToolParam(description = "Product id, e.g. P-11") String productId,
                            @ToolParam(description = "Number of items, at least 1") int quantity) {
    }
}
