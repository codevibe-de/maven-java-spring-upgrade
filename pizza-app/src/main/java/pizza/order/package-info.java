/**
 * Orders: placing an order (with prices from {@code pricing}), tracking and the order history of a
 * customer. Also places the orders that {@code integration} reads from files, by listening to its
 * events.
 */
@ApplicationModule(allowedDependencies = {"common", "customer", "product", "pricing", "integration"})
package pizza.order;

import org.springframework.modulith.ApplicationModule;
