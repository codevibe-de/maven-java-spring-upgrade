package slides.java25;

import java.util.List;

/// Flexible constructor bodies (final in Java 25): statements before `super(...)`.
///
/// Run: `java -cp target/classes slides.java25.FlexibleConstructorBodies`
public class FlexibleConstructorBodies {

    static class Pizza {
        Pizza(String name) {
            System.out.println("Pizza " + name + ": " + describe()); // calls the subclass too early
        }

        String describe() {
            return "Standard";
        }
    }

    static class CustomPizza extends Pizza {
        private final List<String> toppings;

        CustomPizza(String name, List<String> toppings) {
            if (toppings.size() > 5) {                    // check arguments before super(...)
                throw new IllegalArgumentException("höchstens 5 Beläge: " + toppings);
            }
            this.toppings = List.copyOf(toppings);       // set fields before super(...)
            super(name);
        }

        @Override
        String describe() {
            return "mit " + toppings;                     // before Java 25: toppings was still null here
        }
    }

    public static void main(String[] args) {
        new CustomPizza("Spezial", List.of("Salami", "Oliven"));
    }
}
