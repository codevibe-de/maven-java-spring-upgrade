package pizza.delivery;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pizza.customer.Address;
import pizza.customer.Customer;
import pizza.customer.CustomerRepository;
import pizza.order.Order;
import pizza.order.OrderRepository;
import pizza.web.CorrelationIdFilter;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.delivery.traffic-latency-ms=1")
@AutoConfigureMockMvc
class DeliveryRestControllerTest {

    @Autowired
    MockMvc mockMvc;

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
        this.mockMvc
                .perform(get(DeliveryRestController.ESTIMATES_ENDPOINT)
                        .header(CorrelationIdFilter.HEADER, "corr-42")
                        .with(httpBasic("admin", "pwd")))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.HEADER, "corr-42"))
                .andExpect(jsonPath("$", Matchers.not(Matchers.empty())))
                .andExpect(jsonPath("$[*].correlationId", Matchers.everyItem(Matchers.is("corr-42"))));
    }
}
