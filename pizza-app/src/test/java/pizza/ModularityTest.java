package pizza;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Architecture test: every top level package below {@code pizza} is an application module.
 * Fails if a module uses another module's internals, depends on a module it does not declare in
 * {@code allowedDependencies}, or if modules depend on each other in a cycle.
 */
class ModularityTest {

    static final ApplicationModules MODULES = ApplicationModules.of(PizzaApp.class);

    @Test
    void verifiesModularStructure() {
        MODULES.forEach(System.out::println);
        MODULES.verify();
    }

    /**
     * Writes PlantUML diagrams (C4 style) and a Module Canvas per module to
     * {@code target/spring-modulith-docs}.
     */
    @Test
    void writesDocumentation() {
        new Documenter(MODULES).writeDocumentation();
    }
}
