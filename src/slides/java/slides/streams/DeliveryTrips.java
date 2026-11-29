package slides.streams;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;

/// Stream Gatherers (final in Java 24): intermediate operations of your own.
///
/// Run: `java -cp target/classes slides.streams.DeliveryTrips`
public class DeliveryTrips {

    /// Packs orders (number of pizzas each) into trips of at most `capacity` pizzas, in order.
    static Gatherer<Integer, ?, List<Integer>> trips(int capacity) {
        class Trip {
            final List<Integer> orders = new ArrayList<>();
            int pizzas;
        }
        return Gatherer.ofSequential(
                Trip::new,                                          // state per stream
                Gatherer.Integrator.ofGreedy((trip, order, downstream) -> {
                    if (trip.pizzas + order > capacity && !trip.orders.isEmpty()) {
                        downstream.push(List.copyOf(trip.orders));  // trip is full: emit it
                        trip.orders.clear();
                        trip.pizzas = 0;
                    }
                    trip.orders.add(order);
                    trip.pizzas += order;
                    return true;
                }),
                (trip, downstream) -> {                             // finisher: the last trip
                    if (!trip.orders.isEmpty()) {
                        downstream.push(List.copyOf(trip.orders));
                    }
                });
    }

    public static void main(String[] args) {
        List<Integer> pizzasPerOrder = List.of(2, 1, 4, 3, 1, 2, 5);

        System.out.println(pizzasPerOrder.stream().gather(Gatherers.windowFixed(3)).toList());
        // [[2, 1, 4], [3, 1, 2], [5]]
        System.out.println(pizzasPerOrder.stream().gather(Gatherers.windowSliding(2)).toList());
        // [[2, 1], [1, 4], [4, 3], [3, 1], [1, 2], [2, 5]]
        System.out.println(pizzasPerOrder.stream().gather(Gatherers.scan(() -> 0, Integer::sum)).toList());
        // [2, 3, 7, 10, 11, 13, 18]
        System.out.println(pizzasPerOrder.stream().gather(trips(6)).toList());
        // [[2, 1], [4], [3, 1, 2], [5]]
    }
}
