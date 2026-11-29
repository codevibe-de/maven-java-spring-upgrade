package slides.quiz;

import java.util.ArrayList;
import java.util.List;

/// Quiz "Welche Java-Version ist das?": each snippet uses one feature of its version and nothing newer.
/// The sixth snippet is the compact source file `OrderReport.java` (Java 25).
public class Quiz {

    enum Status { NEW, CONFIRMED, DELIVERED, CANCELLED }

    // 1. Java 10: var
    static int countPizzas(List<Integer> pizzasPerOrder) {
        var total = 0;
        for (var pizzas : pizzasPerOrder) {
            total += pizzas;
        }
        var log = new ArrayList<String>();
        log.add("total " + total);
        return total;
    }

    // 2. Java 14: switch expression with arrows
    static String label(Status status) {
        return switch (status) {
            case NEW, CONFIRMED -> "offen";
            case DELIVERED -> "geliefert";
            case CANCELLED -> "storniert";
        };
    }

    // 3. Java 15: text block
    static String query() {
        return """
                SELECT o FROM Order o
                WHERE o.customer.id = :customerId
                ORDER BY o.createdAt
                """;
    }

    // 4. Java 16: record
    record Order(long id, String customer, int pizzas) {
        Order {
            if (pizzas < 1) {
                throw new IllegalArgumentException("mindestens eine Pizza");
            }
        }
    }

    // 5. Java 21: record pattern with guard in switch
    static String size(Object object) {
        return switch (object) {
            case Order(long id, String customer, int pizzas) when pizzas > 5 -> "Großbestellung von " + customer;
            case Order order -> "Bestellung " + order.id();
            default -> "keine Bestellung";
        };
    }
}
