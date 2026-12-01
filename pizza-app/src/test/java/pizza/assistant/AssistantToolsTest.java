package pizza.assistant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import pizza.delivery.DeliveryTimeEstimator;
import pizza.order.OrderService;
import pizza.pricing.FreeDelivery;
import pizza.product.Product;
import pizza.product.ProductService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * The tools are plain methods: they can be tested without a model, first as Java calls, then the
 * way Spring AI calls them, with JSON arguments from the model.
 */
@ExtendWith(MockitoExtension.class)
class AssistantToolsTest {

    @Mock
    ProductService productService;

    @Mock
    OrderService orderService;

    @Mock
    DeliveryTimeEstimator deliveryTimeEstimator;

    @InjectMocks
    AssistantTools assistantTools;

    @Test
    void listProducts() {
        when(productService.getAllProducts()).thenReturn(List.of(new Product("P-11", "Pizza Capricciosa", 7.50)));

        assertThat(assistantTools.listProducts())
                .containsExactly(new AssistantTools.ProductInfo("P-11", "Pizza Capricciosa", 7.50));
    }

    @Test
    void currentOffers_inGerman() {
        when(orderService.getCurrentPriceRules()).thenReturn(List.of(new FreeDelivery(new BigDecimal("20.00"))));

        assertThat(assistantTools.currentOffers()).containsExactly("Kostenlose Lieferung ab 20,00 EUR Bestellwert");
    }

    @Test
    void quoteOrder_sumsQuantitiesPerProduct() {
        when(orderService.quoteOrder(Map.of("P-11", 3))).thenReturn(new BigDecimal("22.50"));

        BigDecimal total = assistantTools.quoteOrder(List.of(
                new AssistantTools.OrderLine("P-11", 1),
                new AssistantTools.OrderLine("P-11", 2)));

        assertThat(total).isEqualByComparingTo("22.50");
    }

    @Test
    void toolDefinitions_describeEveryToolForTheModel() {
        ToolCallback[] callbacks = ToolCallbacks.from(assistantTools);

        assertThat(Arrays.stream(callbacks).map(callback -> callback.getToolDefinition().name()))
                .containsExactlyInAnyOrder("listProducts", "currentOffers", "quoteOrder", "estimateDeliveryMinutes");
        ToolCallback estimate = find(callbacks, "estimateDeliveryMinutes");
        assertThat(estimate.getToolDefinition().inputSchema())
                .contains("\"postalCode\"")
                .contains("German postal code");
    }

    @Test
    void toolCallback_callsMethodWithJsonArguments() {
        when(deliveryTimeEstimator.estimateMinutes("40302")).thenReturn(27);
        ToolCallback estimate = find(ToolCallbacks.from(assistantTools), "estimateDeliveryMinutes");

        // what Spring AI does when the model asks for the tool
        String result = estimate.call("{\"postalCode\": \"40302\"}");

        assertThat(result).isEqualTo("27");
    }

    private static ToolCallback find(ToolCallback[] callbacks, String name) {
        return Arrays.stream(callbacks)
                .filter(callback -> callback.getToolDefinition().name().equals(name))
                .findFirst()
                .orElseThrow();
    }
}
