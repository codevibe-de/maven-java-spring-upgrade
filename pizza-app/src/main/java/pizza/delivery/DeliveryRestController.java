package pizza.delivery;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pizza.customer.Address;
import pizza.order.Order;
import pizza.order.OrderService;

import java.util.ArrayList;
import java.util.List;

@RestController
@Profile("default | order")
public class DeliveryRestController {

    public static final String ESTIMATES_ENDPOINT = "/delivery/estimates";

    private static final int PREPARATION_MINUTES = DeliveryTimeEstimator.DEFAULT_PREPARATION_MINUTES;

    private final OrderService orderService;
    private final DeliveryTimeEstimator deliveryTimeEstimator;

    public DeliveryRestController(OrderService orderService, DeliveryTimeEstimator deliveryTimeEstimator) {
        this.orderService = orderService;
        this.deliveryTimeEstimator = deliveryTimeEstimator;
    }

    /**
     * Estimates the delivery time of every order.
     */
    @GetMapping(ESTIMATES_ENDPOINT)
    public List<DeliveryEstimate> getEstimates() {
        var requests = new ArrayList<DeliveryRequest>();
        for (Order order : orderService.getOrders()) {
            Address address = order.getCustomer() == null ? null : order.getCustomer().getAddress();
            String postalCode = address == null ? null : address.getPostalCode();
            requests.add(new DeliveryRequest(order.getId(), postalCode, PREPARATION_MINUTES));
        }
        return deliveryTimeEstimator.estimateAll(requests);
    }
}
