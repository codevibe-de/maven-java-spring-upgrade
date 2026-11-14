package pizza.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pizza.customer.Customer;
import pizza.customer.CustomerRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class OrderRepositoryTest {

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void findOrderSummariesByCustomerId() {
        // given
        Customer customer1 = customerRepository.save(
                new Customer("John Doe", null, null)
        );
        Customer customer2 = customerRepository.save(
                new Customer("Jane Smith", null, null)
        );

        Order order1 = orderRepository.save(
                new Order(customer1, 15.50, LocalDateTime.now().plusHours(1))
        );
        Order order2 = orderRepository.save(
                new Order(customer1, 22.00, LocalDateTime.now().plusHours(2))
        );
        orderRepository.save(
                new Order(customer2, 18.75, LocalDateTime.now().plusHours(1))
        );

        // when
        List<OrderRepository.OrderSummary> summaries = orderRepository.findOrderSummariesByCustomerId(customer1.getId());

        // then
        assertThat(summaries).hasSize(2);
        assertThat(summaries)
                .extracting(OrderRepository.OrderSummary::getOrderId)
                .containsExactlyInAnyOrder(order1.getId(), order2.getId());
        assertThat(summaries)
                .extracting(OrderRepository.OrderSummary::getCustomerFullName)
                .containsOnly("John Doe");
    }
}
