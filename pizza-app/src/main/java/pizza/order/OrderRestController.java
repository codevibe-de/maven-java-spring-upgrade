package pizza.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pizza.customer.CustomerRestController;
import pizza.pricing.PriceRuleDescriber;

import java.util.List;

@RestController
@Profile("default | order")
public class OrderRestController {

    //
    // --- constants ---
    //

    public static final String ROOT = "/orders";
    public static final String GREETING_ENDPOINT = ROOT + "/greeting";
    public static final String OFFERS_ENDPOINT = ROOT + "/offers";
    public static final String PLACE_ORDER_ENDPOINT = ROOT;
    public static final String GET_MANY_ENDPOINT = ROOT;
    public static final String TRACKING_ENDPOINT = ROOT + "/{id}/tracking";
    public static final String GET_MANY_FOR_CUSTOMER_ENDPOINT = CustomerRestController.GET_ONE_ENDPOINT + ROOT;
    public static final String GET_LATEST_FOR_CUSTOMER_ENDPOINT = GET_MANY_FOR_CUSTOMER_ENDPOINT + "/latest";

    //
    // --- injected beans ---
    //

    private final OrderService orderService;
    private final String greeting;

    //
    // --- constructors and setup ---
    //

    public OrderRestController(OrderService orderService, @Value("${app.order.greeting:Hello!}") String greeting) {
        this.orderService = orderService;
        this.greeting = greeting;
    }

    //
    // --- REST endpoints ---
    //

    @GetMapping(GREETING_ENDPOINT)
    public String sayHello() {
        return this.greeting;
    }

    @Operation(summary = "Today's offers", description = "Describes the price rules that are applied to orders right now.")
    @GetMapping(OFFERS_ENDPOINT)
    public List<String> getOffers() {
        return PriceRuleDescriber.describeAll(this.orderService.getCurrentPriceRules());
    }


    @Operation(summary = "Place an order", description = "Places an order by providing your phone number and a set of item quantities. " +
            "This is a map of product-ids to the number of products you want.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "The order has been placed successfully"),
            @ApiResponse(responseCode = "404", description = "Either a required Customer or Product entity could not be found - check details")
    })
    @PostMapping(PLACE_ORDER_ENDPOINT)
    @ResponseStatus(HttpStatus.CREATED)
    public Order placeOrder(
            @RequestBody OrderRequest orderRequest,
            @AuthenticationPrincipal UserDetails currentUser
    ) {
        return this.orderService.placeOrder(
                currentUser.getUsername(),
                orderRequest.itemQuantities);
    }


    @GetMapping(GET_MANY_ENDPOINT)
    public Iterable<Order> getOrders() {
        return this.orderService.getOrders();
    }

    @GetMapping(TRACKING_ENDPOINT)
    public OrderTracking getTracking(@PathVariable("id") long orderId) {
        return this.orderService.getTracking(orderId);
    }

    @GetMapping(GET_MANY_FOR_CUSTOMER_ENDPOINT)
    public Iterable<Order> getOrdersForCustomer(@PathVariable("id") long customerId) {
        return this.orderService.getOrdersForCustomer(customerId);
    }

    @GetMapping(GET_LATEST_FOR_CUSTOMER_ENDPOINT)
    public Order getLatestOrderForCustomer(@PathVariable("id") long customerId) {
        return this.orderService.getLatestOrderForCustomer(customerId);
    }
}
