package pizza.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.events.EventPublication;
import org.springframework.modulith.events.core.EventPublicationRegistry;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.ApplicationModuleTest.BootstrapMode;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.TestPropertySource;
import pizza.customer.Customer;
import pizza.customer.CustomerRepository;
import pizza.integration.OrderFileReceived;
import pizza.product.Product;
import pizza.product.ProductRepository;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bootstraps the order module with the modules it depends on directly (customer, product, pricing,
 * integration, common), but not web, security, delivery etc.
 */
@ApplicationModuleTest(mode = BootstrapMode.DIRECT_DEPENDENCIES)
@TestPropertySource(properties = "app.integration.enabled=false") // no polling of ./data
class OrderFileListenerTest {

    @Autowired
    CustomerRepository customers;

    @Autowired
    ProductRepository products;

    @Autowired
    OrderRepository orders;

    @Autowired
    EventPublicationRegistry registry;

    @Test
    void placesOrderFromFile(Scenario scenario) {
        Customer customer = customers.save(new Customer("File Order", null, "+49 555 0815"));
        products.save(new Product("F-01", "Pizza aus der Datei", 8.50));

        scenario.publish(new OrderFileReceived("+49 555 0815", Map.of("F-01", 2)))
                .andWaitForStateChange(() -> orders.findByCustomerOrderByIdAsc(customer))
                .andVerify(placed -> assertThat(placed).hasSize(1));
    }

    @Test
    void keepsPublicationIfOrderFails(Scenario scenario) {
        var event = new OrderFileReceived("+49 000 unknown", Map.of("F-01", 1));

        scenario.publish(event)
                .andWaitForStateChange(() -> registry.findIncompletePublications().stream()
                        .filter(publication -> publication.getStatus() == EventPublication.Status.FAILED)
                        .toList())
                .andVerify(failed -> assertThat(failed)
                        .singleElement()
                        .satisfies(publication -> assertThat(publication.getEvent()).isEqualTo(event)));
    }
}
