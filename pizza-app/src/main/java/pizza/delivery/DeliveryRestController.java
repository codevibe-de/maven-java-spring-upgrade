package pizza.delivery;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
    public static final String DISPATCH_ENDPOINT = "/delivery/{orderId}/dispatch";

    private static final int PREPARATION_MINUTES = 20;

    private final OrderService orderService;
    private final DeliveryTimeEstimator deliveryTimeEstimator;
    private final DriverDispatcher driverDispatcher;

    public DeliveryRestController(OrderService orderService, DeliveryTimeEstimator deliveryTimeEstimator,
                                  DriverDispatcher driverDispatcher) {
        this.orderService = orderService;
        this.deliveryTimeEstimator = deliveryTimeEstimator;
        this.driverDispatcher = driverDispatcher;
    }

    /**
     * Estimates the delivery time of every order.
     */
    @GetMapping(ESTIMATES_ENDPOINT)
    public List<DeliveryEstimate> getEstimates() {
        var requests = new ArrayList<DeliveryRequest>();
        for (Order order : orderService.getOrders()) {
            requests.add(new DeliveryRequest(order.getId(), postalCodeOf(order), PREPARATION_MINUTES));
        }
        return deliveryTimeEstimator.estimateAll(requests);
    }

    /**
     * Assigns a driver to the order - a gRPC call to pizza-delivery-service.
     */
    @PostMapping(DISPATCH_ENDPOINT)
    public DriverAssignment dispatch(@PathVariable Long orderId) {
        Order order = orderService.getOrder(orderId);
        return driverDispatcher.assignDriver(order.getId(), postalCodeOf(order));
    }

    private static String postalCodeOf(Order order) {
        Address address = order.getCustomer() == null ? null : order.getCustomer().getAddress();
        return address == null ? null : address.getPostalCode();
    }
}
