package pizza.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pizza.common.aop.LogExecutionTime;
import pizza.customer.Customer;
import pizza.customer.CustomerService;
import pizza.pricing.FixedAmountDiscount;
import pizza.pricing.FreeDelivery;
import pizza.pricing.PercentageDiscount;
import pizza.pricing.PriceCalculator;
import pizza.pricing.PriceRule;
import pizza.pricing.PriceRuleDescriber;
import pizza.product.ProductService;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Profile("default | order")
public class OrderService {

    //
    // fields
    //

    private static final Logger LOG = LoggerFactory.getLogger(OrderService.class);

    @Value("${app.order.delivery-time-in-minutes:30}")
    private Integer deliveryTimeInMinutes;

    @Value("${app.order.discount-days:''}")
    private List<String> discountDays;

    @Value("${app.order.discount-rate:0.0}")
    private double discountRate;

    @Value("${app.order.delivery-fee:0.00}")
    private BigDecimal deliveryFee;

    // negative value: no free delivery at all
    @Value("${app.order.free-delivery-from:-1}")
    private BigDecimal freeDeliveryFrom;

    @Value("${app.order.loyalty-discount:0.00}")
    private BigDecimal loyaltyDiscount;

    @Value("${app.order.loyalty-min-orders:10}")
    private int loyaltyMinOrders;

    //
    // injected beans
    //

    private final CustomerService customerService;

    private final ProductService productService;

    private final OrderRepository orderRepository;

    //
    // constructors and setup
    //

    public OrderService(CustomerService customerService, ProductService productService, OrderRepository orderRepository) {
        this.customerService = customerService;
        this.productService = productService;
        this.orderRepository = orderRepository;
    }

    @PostConstruct
    public void dumpConfiguration() {
        LOG.debug("""
                Using configuration:
                - deliveryTimeInMinutes={}
                - discountDays={}
                - discountRate={}
                - deliveryFee={}
                - freeDeliveryFrom={}
                - loyaltyDiscount={} (from {} orders)
                """,
                deliveryTimeInMinutes, discountDays, discountRate, deliveryFee, freeDeliveryFrom,
                loyaltyDiscount, loyaltyMinOrders);
    }

    //
    // business logic
    //

    /**
     * Places an order for a Customer identified by his/her phone number.
     * <p>
     * The kind and number of products ordered are given in the <code>productQuantities</code> map.
     *
     * @param phoneNumber       required argument, the phone number to identify the Customer with
     * @param productQuantities required argument, a mapping of product-ids to their desired
     *                          quantities
     * @return the {@link Order} entity which contains the total price and estimated time of
     * delivery
     */
    @Transactional(propagation = Propagation.REQUIRED)
    @LogExecutionTime
    public Order placeOrder(String phoneNumber, Map<String, Integer> productQuantities) {
        // make sure customer exists -- throws exception if it doesn't
        Customer customer = this.customerService.getCustomerByPhoneNumber(phoneNumber);

        // increase
        this.customerService.increaseOrderCount(customer.getId());

        // calculate total price of the goods
        Double goodsTotal = this.productService.getTotalPrice(productQuantities);

        // apply today's price rules (discounts, free delivery) and add the delivery fee
        List<PriceRule> priceRules = getCurrentPriceRules();
        if (this.loyaltyDiscount.signum() > 0 && customer.getOrderCount() >= this.loyaltyMinOrders) {
            priceRules.add(new FixedAmountDiscount(this.loyaltyDiscount));
        }
        BigDecimal total = PriceCalculator.calculateTotal(BigDecimal.valueOf(goodsTotal), this.deliveryFee, priceRules);
        LOG.debug("Price of order: goods {}, delivery fee {}, rules {} -> total {}",
                goodsTotal, this.deliveryFee, PriceRuleDescriber.describeAll(priceRules), total);

        // create order
        Order order = new Order(
                customer,
                total.doubleValue(),
                LocalDateTime.now().plusMinutes(this.deliveryTimeInMinutes));

        // persist and return it
        return orderRepository.save(order);
    }

    /**
     * Calculates what an order would cost right now, without placing it: goods, today's price rules
     * and the delivery fee. A loyalty discount is not included, it depends on the customer.
     *
     * @param productQuantities a mapping of product-ids to their desired quantities
     * @return the total in EUR
     */
    public BigDecimal quoteOrder(Map<String, Integer> productQuantities) {
        Double goodsTotal = this.productService.getTotalPrice(productQuantities);
        return PriceCalculator.calculateTotal(BigDecimal.valueOf(goodsTotal), this.deliveryFee, getCurrentPriceRules());
    }

    /**
     * The price rules valid right now for every customer, in the order they are applied.
     */
    public List<PriceRule> getCurrentPriceRules() {
        var rules = new ArrayList<PriceRule>();
        double todaysDiscountRate = getTodaysDiscountRate();
        if (todaysDiscountRate > 0.0) {
            rules.add(new PercentageDiscount(BigDecimal.valueOf(todaysDiscountRate)));
        }
        if (this.freeDeliveryFrom.signum() >= 0) {
            rules.add(new FreeDelivery(this.freeDeliveryFrom));
        }
        return rules;
    }

    private double getTodaysDiscountRate() {
        String nameOfDayOfWeek = LocalDate.now().getDayOfWeek().name();
        if (this.discountDays.contains(nameOfDayOfWeek)) {
            return this.discountRate;
        } else {
            return 0.0d;
        }
    }

    public Iterable<Order> getOrders() {
        return orderRepository.findAll();
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("For id: " + id));
    }

    public Iterable<Order> getOrdersForCustomer(long customerId) {
        Customer customer = customerService.getCustomer(customerId);
        return orderRepository.findAllByCustomer(customer);
    }

    public Order getLatestOrderForCustomer(long customerId) {
        Customer customer = customerService.getCustomer(customerId);
        List<Order> orders = orderRepository.findByCustomerOrderByIdAsc(customer);
        if (orders.isEmpty()) {
            throw new OrderNotFoundException("No orders for customer id: " + customerId);
        }
        return orders.getLast();
    }

    public OrderTracking getTracking(Long orderId) {
        return OrderTracking.of(getOrder(orderId));
    }
}
