package pizza.customer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    ObjectMapper objectMapper;

    private final String customerFullName = "Bill Gates";
    private final Address customerAddress = new Address("1415 L Street, Suite 200", "95814", "Sacramento, CA");
    private final String customerPhoneNumber = "+1 222 3333333";

    /**
     * Validates a customer GET response using JSONAssert
     */
    @Test
    void getCustomer_variant1() throws Exception {
        // given
        Customer customer = new Customer(customerFullName, customerAddress, customerPhoneNumber);
        customer = customerRepository.save(customer);

        // when
        ResultActions resultActions = this.mockMvc
                .perform(get(CustomerRestController.GET_ONE_ENDPOINT, customer.getId())
                        .with(httpBasic("admin", "pwd")))
                .andExpect(status().isOk());
        String actualJson = resultActions.andReturn().getResponse().getContentAsString();

        // then
        resultActions.andExpect(status().isOk());
        String expectedJson = toJson(customer);
        JSONAssert.assertEquals(expectedJson, actualJson, false);
    }

    /**
     * Validates a customer GET response using JsonPath
     */
    @Test
    @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
    void getCustomer_variant2() throws Exception {
        // given
        Customer customer = new Customer(customerFullName, customerAddress, customerPhoneNumber);
        customer = customerRepository.save(customer);

        // when
        ResultActions resultActions = this.mockMvc
                .perform(get(CustomerRestController.GET_ONE_ENDPOINT, customer.getId()));

        // then
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", Matchers.is(customerFullName)))
                .andExpect(jsonPath("$.address.city", Matchers.is(customerAddress.getCity())));
    }

    @Test
    void createCustomer() throws Exception {
        // when
        ResultActions resultActions = this.mockMvc
                .perform(post(CustomerRestController.CREATE_ENDPOINT)
                        .with(httpBasic("admin", "pwd"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Test Case\"}")
                );

        // then - assert response
        resultActions
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderCount", Matchers.is(0)))
                .andExpect(jsonPath("$.id").isNumber());

        // then - assert persistence
        String responseJson = resultActions.andReturn().getResponse().getContentAsString();
        Integer customerId = JsonPath.read(responseJson, "$.id");
        Customer customer = this.customerRepository.findById(customerId.longValue()).orElse(null);
        Assertions.assertNotNull(customer);
        Assertions.assertEquals("Test Case", customer.getFullName());
    }


    private String toJson(Object object) throws JsonProcessingException {
        return this.objectMapper.writeValueAsString(object);
    }

}