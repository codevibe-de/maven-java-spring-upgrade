package pizza.product;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pizza.importer.ProductRequestData;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@Profile("default | product | order")
public class ProductRestController {

    //
    // --- constants ---
    //

    public static final String ROOT = "/products";
    public static final String GET_ONE_ENDPOINT = ROOT + "/{id}";
    public static final String GET_MANY_ENDPOINT = ROOT;
    public static final String UPLOAD_CSV_ENDPOINT = ROOT;

    //
    // --- injected beans ---
    //

    private final ProductService productService;

    //
    // --- constructors and setup ---
    //

    public ProductRestController(ProductService productService) {
        this.productService = productService;
    }

    //
    // --- REST endpoints ---
    //

    @GetMapping(GET_ONE_ENDPOINT)
    public Product getProduct(@PathVariable("id") String productId) {
        return this.productService.getProduct(productId);
    }

    @GetMapping(GET_MANY_ENDPOINT)
    public Iterable<Product> getProducts() {
        return this.productService.getAllProducts();
    }

    @PutMapping(value = UPLOAD_CSV_ENDPOINT, consumes = "text/csv")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadProducts(@RequestBody List<ProductRequestData> productDataList) {
        // we could also use a Converter and ConversionService here if this conversion is required
        // in other code places
        List<Product> products = productDataList.stream()
                .map(d -> new Product(d.getProductId(), d.getName(), d.getPrice()))
                .collect(Collectors.toList());
        this.productService.replaceAllProducts(products);
    }
}
