package pizza;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Architecture test: every top level package below {@code pizza} is an application module.
 * Fails if a module uses another module's internals or if modules depend on each other in a cycle.
 */
class ModularityTest {

    static final ApplicationModules MODULES = ApplicationModules.of(PizzaApp.class);

    @Test
    void verifiesModularStructure() {
        MODULES.forEach(System.out::println);
        MODULES.verify();
    }
}
