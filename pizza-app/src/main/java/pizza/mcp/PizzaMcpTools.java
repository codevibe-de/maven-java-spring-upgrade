package pizza.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpTool.McpAnnotations;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pizza.order.OrderService;
import pizza.order.OrderTracking;
import pizza.pricing.PriceRuleDescriber;
import pizza.product.Product;
import pizza.product.ProductService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tools of the MCP server at {@code /mcp}, for MCP clients such as Claude Code or an IDE.
 * <p>
 * The MCP server starter finds {@code @McpTool} methods in beans and publishes them with a JSON
 * schema built from the parameters. Without {@code annotations} a tool counts as destructive for
 * the client; these only read, which the hints tell the client. The endpoint requires the ADMIN role.
 */
@Component
@Profile("default | order")
public class PizzaMcpTools {

    private final ProductService productService;
    private final OrderService orderService;

    public PizzaMcpTools(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @McpTool(name = "search-products", description = "Searches the menu by part of the product name or id",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<ProductHit> searchProducts(
            @McpToolParam(description = "Part of the name or id, e.g. 'salat' or 'P-1'; empty for all",
                    required = false) String query) {
        String needle = query == null ? "" : query.toLowerCase(Locale.ROOT);
        var hits = new ArrayList<ProductHit>();
        for (Product product : productService.getAllProducts()) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(needle)
                    || product.getProductId().toLowerCase(Locale.ROOT).contains(needle)) {
                hits.add(new ProductHit(product.getProductId(), product.getName(), product.getPrice()));
            }
        }
        return hits;
    }

    @McpTool(name = "order-status", description = "Status of an order and the minutes until it arrives",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public OrderTracking orderStatus(@McpToolParam(description = "Id of the order") long orderId) {
        return orderService.getTracking(orderId);
    }

    @McpTool(name = "current-offers", description = "Price rules valid today, as German text",
            annotations = @McpAnnotations(readOnlyHint = true, destructiveHint = false, openWorldHint = false))
    public List<String> currentOffers() {
        return PriceRuleDescriber.describeAll(orderService.getCurrentPriceRules());
    }

    public record ProductHit(String productId, String name, Double price) {
    }
}
