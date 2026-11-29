package slides.concurrency;

import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;

/// Structured Concurrency: ask two providers, take the first answer, cancel the other.
///
/// Run: `java --enable-preview -cp target/classes slides.concurrency.FastestTrafficApi`
public class FastestTrafficApi {

    static int delayMinutes(String postalCode) throws InterruptedException {
        try (var scope = StructuredTaskScope.open(Joiner.<Integer>anySuccessfulResultOrThrow())) {
            scope.fork(() -> slowProvider(postalCode));
            scope.fork(() -> TrafficApi.delayMinutes(postalCode));
            return scope.join(); // the first successful result
        }
    }

    private static int slowProvider(String postalCode) throws InterruptedException {
        try {
            Thread.sleep(2_000);
        } catch (InterruptedException e) {
            System.out.println("  langsamer Anbieter abgebrochen");
            throw e;
        }
        return 0;
    }

    public static void main(String[] args) throws InterruptedException {
        long start = System.nanoTime();
        int minutes = ScopedValue.where(RequestContext.CORRELATION_ID, "req-4711")
                .call(() -> delayMinutes("65189"));
        System.out.printf("Verzögerung %d min nach %d ms%n", minutes, (System.nanoTime() - start) / 1_000_000);
    }
}
