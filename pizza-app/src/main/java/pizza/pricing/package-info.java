/**
 * Price rules (discounts, free delivery) and their calculation. Pure functions without Spring beans,
 * depends on no other module.
 */
@ApplicationModule(allowedDependencies = {})
package pizza.pricing;

import org.springframework.modulith.ApplicationModule;
