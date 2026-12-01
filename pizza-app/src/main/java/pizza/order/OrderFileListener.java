package pizza.order;

import org.springframework.context.annotation.Profile;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;
import pizza.integration.OrderFileReceived;

/**
 * Places the orders read from files by the {@code integration} module.
 * <p>
 * {@link ApplicationModuleListener}: asynchronous, after the publishing transaction has committed,
 * in a transaction of its own. If placing the order fails, the event publication stays incomplete
 * in the registry and can be resubmitted.
 */
@Component
@Profile("default | order")
class OrderFileListener {

    private final OrderService orderService;

    OrderFileListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @ApplicationModuleListener
    void on(OrderFileReceived event) {
        orderService.placeOrder(event.phoneNumber(), event.productQuantities());
    }
}
