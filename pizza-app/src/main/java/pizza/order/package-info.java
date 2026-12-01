/**
 * Orders: placing an order (with prices from {@code pricing}), tracking and the order history of a
 * customer.
 */
@ApplicationModule(allowedDependencies = {"common", "customer", "product", "pricing"})
package pizza.order;

import org.springframework.modulith.ApplicationModule;
