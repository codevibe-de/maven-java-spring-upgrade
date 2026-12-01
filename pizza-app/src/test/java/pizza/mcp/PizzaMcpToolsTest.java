package pizza.mcp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pizza.order.Order;
import pizza.order.OrderService;
import pizza.order.OrderStatus;
import pizza.order.OrderTracking;
import pizza.product.Product;
import pizza.product.ProductService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PizzaMcpToolsTest {

    @Mock
    ProductService productService;

    @Mock
    OrderService orderService;

    @InjectMocks
    PizzaMcpTools tools;

    @Test
    void searchProducts_byNameOrId_ignoringCase() {
        when(productService.getAllProducts()).thenReturn(List.of(
                new Product("S-01", "Thunfisch Salat", 6.90),
                new Product("P-10", "Pizza Margarita", 5.50)));

        assertThat(tools.searchProducts("SALAT")).extracting(PizzaMcpTools.ProductHit::productId).containsExactly("S-01");
        assertThat(tools.searchProducts("p-1")).extracting(PizzaMcpTools.ProductHit::productId).containsExactly("P-10");
        assertThat(tools.searchProducts(null)).hasSize(2);
    }

    @Test
    void orderStatus() {
        var order = new Order(7L, null, 12.0, null);
        order.setStatus(OrderStatus.BAKING);
        when(orderService.getTracking(7L)).thenReturn(OrderTracking.of(order));

        assertThat(tools.orderStatus(7L))
                .isEqualTo(new OrderTracking(7L, OrderStatus.BAKING, "Pizza im Ofen", 27));
    }
}
