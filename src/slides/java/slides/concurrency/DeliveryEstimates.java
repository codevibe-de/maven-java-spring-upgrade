package slides.concurrency;

import java.util.List;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.stream.IntStream;

/// Structured Concurrency with a joiner: many estimates, the first failure cancels the rest.
///
/// Compare `DeliveryTimeEstimator.estimateAll` in the guiding application (branch 220): no futures,
/// no `cancelAll`, no correlation id copied by hand.
///
/// Run: `java --enable-preview -cp target/classes slides.concurrency.DeliveryEstimates`
public class DeliveryEstimates {

    record DeliveryEstimate(String postalCode, int delayMinutes) {
    }

    static List<DeliveryEstimate> estimateAll(List<String> postalCodes) throws InterruptedException {
        try (var scope = StructuredTaskScope.open(Joiner.<DeliveryEstimate>allSuccessfulOrThrow())) {
            for (String postalCode : postalCodes) {
                scope.fork(() -> new DeliveryEstimate(postalCode, TrafficApi.delayMinutes(postalCode)));
            }
            return scope.join()          // Stream<Subtask<DeliveryEstimate>>, in fork order
                    .map(Subtask::get)
                    .toList();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        List<String> postalCodes = IntStream.range(0, 10_000)
                .mapToObj(i -> String.valueOf(10000 + i))
                .toList();

        long start = System.nanoTime();
        List<DeliveryEstimate> estimates = ScopedValue.where(RequestContext.CORRELATION_ID, "req-4711")
                .call(() -> estimateAll(postalCodes));
        System.out.printf("%,d Schätzungen in %d ms%n", estimates.size(), (System.nanoTime() - start) / 1_000_000);

        System.out.println("Ein Aufruf schlägt fehl:");
        try {
            ScopedValue.where(RequestContext.CORRELATION_ID, "req-4712")
                    .call(() -> estimateAll(List.of("65189", "00000", "55116", "60311")));
        } catch (StructuredTaskScope.FailedException e) {
            System.out.println("Fehlgeschlagen: " + e.getCause().getMessage());
        }
    }
}
