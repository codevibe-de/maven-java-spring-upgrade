package pizza.xtras;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import pizza.product.Product;
import pizza.product.ProductService;

@Component
@Profile("default | product | order")
public class HasProductsHealthIndicator implements HealthIndicator {

    private final ProductService productService;

    public HasProductsHealthIndicator(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public Health health() {
        Iterable<Product> allProducts = productService.getAllProducts();
        if (allProducts == null || !allProducts.iterator().hasNext()) {
            return Health.down()
                    .withDetail("error", "No products available")
                    .build();
        }
        Health.Builder builder = Health.up();
        long productCount = allProducts.spliterator().getExactSizeIfKnown();
        if (productCount != -1) {
            builder.withDetail("info", "Got " + productCount + " products available for ordering");
        }
        return builder.build();
    }
}
