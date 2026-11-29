package slides.concurrency;

import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;

/// Structured Concurrency (preview in Java 25): two blocking calls in parallel.
///
/// Run: `java --enable-preview -cp target/classes slides.concurrency.DeliveryTime`
public class DeliveryTime {

    static int deliveryMinutes(String orderId, String postalCode) throws InterruptedException {
        try (var scope = StructuredTaskScope.open()) {
            Subtask<Integer> preparation = scope.fork(() -> KitchenApi.preparationMinutes(orderId));
            Subtask<Integer> traffic = scope.fork(() -> TrafficApi.delayMinutes(postalCode));

            scope.join(); // waits for both; if one fails, cancels the other and throws

            return preparation.get() + traffic.get();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int minutes = ScopedValue.where(RequestContext.CORRELATION_ID, "req-4711")
                .call(() -> deliveryMinutes("order-1", "65189"));
        System.out.println("Lieferzeit: " + minutes + " min");

        try {
            ScopedValue.where(RequestContext.CORRELATION_ID, "req-4712")
                    .call(() -> deliveryMinutes("order-2", "00000"));
        } catch (StructuredTaskScope.FailedException e) {
            System.out.println("Fehlgeschlagen: " + e.getCause().getMessage());
        }
    }
}
