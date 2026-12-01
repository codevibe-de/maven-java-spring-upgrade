/**
 * Shared code for all modules of the application.
 * <p>
 * For Spring Modulith, {@code pizza.common} is an application module of the pizza application, since
 * it lies below the application's base package. Its types live in sub packages only, which Modulith
 * would treat as internal. As an open module, every public type may be used by every other module.
 */
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package pizza.common;

import org.springframework.modulith.ApplicationModule;
