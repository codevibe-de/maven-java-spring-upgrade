package pizza.order;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pizza.customer.Customer;

import java.util.List;
import java.util.Objects;

@Profile("default | order")
public interface OrderRepository extends JpaRepository<Order, Long> {

    Iterable<Order> findAllByCustomer(Customer customer);

    List<Order> findByCustomerOrderByIdAsc(Customer customer);

    @Query("""
            SELECT new pizza.order.OrderRepository$OrderSummary(o.id, c.fullName)
            FROM Order o
            JOIN o.customer c
            WHERE c.id = :customerId
            """)
    List<OrderSummary> findOrderSummariesByCustomerId(Long customerId);


    // --- data classes ---

    final class OrderSummary {

        private final Long orderId;
        private final String customerFullName;

        public OrderSummary(Long orderId, String customerFullName) {
            this.orderId = orderId;
            this.customerFullName = customerFullName;
        }

        public Long getOrderId() {
            return orderId;
        }

        public String getCustomerFullName() {
            return customerFullName;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            OrderSummary that = (OrderSummary) o;
            return Objects.equals(orderId, that.orderId)
                    && Objects.equals(customerFullName, that.customerFullName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(orderId, customerFullName);
        }

        @Override
        public String toString() {
            return "OrderSummary{" +
                    "orderId=" + orderId +
                    ", customerFullName='" + customerFullName + '\'' +
                    '}';
        }
    }


}
