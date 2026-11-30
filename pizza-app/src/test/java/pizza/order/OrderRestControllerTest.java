package pizza.order;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import pizza.customer.Address;
import pizza.customer.Customer;
import pizza.customer.CustomerRepository;
import pizza.customer.CustomerService;
import pizza.product.Product;
import pizza.product.ProductRepository;
import pizza.product.ProductService;
import pizza.security.WebSecurityConfig;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderRestController.class)
@Import({OrderService.class, CustomerService.class, ProductService.class, WebSecurityConfig.class})
@AutoConfigureDataJpa
@TestPropertySource(properties = {
        "app.order.discount-days=MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY",
        "app.order.discount-rate=10.0"
})
class OrderRestControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    OrderRepository orderRepository;

    @BeforeEach
    void setupTestData() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        productRepository.save(new Product("p1", "Product One", 1.00));
        customerRepository.deleteAll();
        customerRepository.save(
                new Customer(
                        "Toni Test",
                        new Address(null, "99988", null),
                        "040-112233"));
    }

    @Test
    void placeOrder_withHandWrittenJson() throws Exception {
        // given
        String json = "{\n" +
                "  \"itemQuantities\": {\n" +
                "    \"p1\": 3\n" +
                "  }\n" +
                "}";

        // when
        ResultActions resultActions = this.mockMvc.perform(post(OrderRestController.PLACE_ORDER_ENDPOINT)
                .with(httpBasic("040-112233", "99988"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        );

        // then -- 3 x 1.00 minus 10 %
        resultActions
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice", Matchers.is(2.7)))
                .andExpect(jsonPath("$.status", Matchers.is("NEW")));
    }


    @Test
    void getLatestOrderForCustomer() throws Exception {
        // given
        Customer customer = customerRepository.findAll().iterator().next();
        orderRepository.save(new Order(customer, 0.9, null));
        orderRepository.save(new Order(customer, 2.7, null));

        // when
        ResultActions resultActions = this.mockMvc.perform(
                MockMvcRequestBuilders.get(OrderRestController.GET_LATEST_FOR_CUSTOMER_ENDPOINT, customer.getId())
                        .with(httpBasic("040-112233", "99988"))
        );

        // then
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice", Matchers.is(2.7)));
    }


    @Test
    void getLatestOrderForCustomer_noOrders() throws Exception {
        // given
        Customer customer = customerRepository.findAll().iterator().next();

        // when
        ResultActions resultActions = this.mockMvc.perform(
                MockMvcRequestBuilders.get(OrderRestController.GET_LATEST_FOR_CUSTOMER_ENDPOINT, customer.getId())
                        .with(httpBasic("040-112233", "99988"))
        );

        // then
        resultActions
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type", Matchers.is("OrderNotFoundException")));
    }


    @Test
    void getTracking() throws Exception {
        // given
        Customer customer = customerRepository.findAll().iterator().next();
        Order order = new Order(customer, 9.9, null);
        order.setStatus(OrderStatus.BAKING);
        order = orderRepository.save(order);

        // when
        ResultActions resultActions = this.mockMvc.perform(
                MockMvcRequestBuilders.get(OrderRestController.TRACKING_ENDPOINT, order.getId())
                        .with(httpBasic("admin", "pwd"))
        );

        // then
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", Matchers.is("BAKING")))
                .andExpect(jsonPath("$.statusText", Matchers.is("Pizza im Ofen")))
                .andExpect(jsonPath("$.remainingMinutes", Matchers.is(27)));
    }


    private String toJson(Object object) throws JsonProcessingException {
        return this.objectMapper.writeValueAsString(object);
    }

}