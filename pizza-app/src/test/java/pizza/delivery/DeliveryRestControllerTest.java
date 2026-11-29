package pizza.delivery;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import pizza.customer.Address;
import pizza.customer.Customer;
import pizza.customer.CustomerRepository;
import pizza.order.Order;
import pizza.order.OrderRepository;
import pizza.web.CorrelationIdFilter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

@SpringBootTest(properties = "app.delivery.traffic-latency-ms=1")
@AutoConfigureMockMvc
class DeliveryRestControllerTest {

    @Autowired
    MockMvcTester mockMvc;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void getEstimates_carryCorrelationIdOfRequest() throws Exception {
        // given
        Customer customer = customerRepository.save(
                new Customer("Dee Livery", new Address("Domstr. 1", "97070", "Würzburg"), "0931-1"));
        orderRepository.save(new Order(customer, 12.0, null));

        // when / then
        assertThat(this.mockMvc.get().uri(DeliveryRestController.ESTIMATES_ENDPOINT)
                .header(CorrelationIdFilter.HEADER, "corr-42")
                .with(httpBasic("admin", "pwd")))
                .hasStatusOk()
                .hasHeader(CorrelationIdFilter.HEADER, "corr-42")
                .bodyJson().extractingPath("$[*].correlationId").asArray()
                .isNotEmpty()
                .containsOnly("corr-42");
    }
}
