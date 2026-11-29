package slides.concurrency;

import java.util.concurrent.Executors;
import java.util.concurrent.StructuredTaskScope;

/// Scoped Values (final in Java 25): bound for a call, visible to everything it calls, then gone.
///
/// Run: `java --enable-preview -cp target/classes slides.concurrency.ScopedCorrelationId`
public class ScopedCorrelationId {

    static final ScopedValue<String> CORRELATION_ID = RequestContext.CORRELATION_ID;

    static void handleRequest() {
        System.out.println("handleRequest: " + CORRELATION_ID.get());
        logDeep();
        // rebinding for a nested call; the outer value is back afterwards
        ScopedValue.where(CORRELATION_ID, "req-4711/retry").run(ScopedCorrelationId::logDeep);
        logDeep();
    }

    static void logDeep() {
        System.out.println("  logDeep: " + CORRELATION_ID.get()); // no parameter, no ThreadLocal.set
    }

    public static void main(String[] args) throws Exception {
        ScopedValue.where(CORRELATION_ID, "req-4711").run(ScopedCorrelationId::handleRequest);

        System.out.println("außerhalb gebunden? " + CORRELATION_ID.isBound());

        ScopedValue.where(CORRELATION_ID, "req-4712").call(() -> {
            // inherited by the subtasks of a StructuredTaskScope ...
            try (var scope = StructuredTaskScope.open()) {
                var subtask = scope.fork(() -> CORRELATION_ID.isBound());
                scope.join();
                System.out.println("StructuredTaskScope.fork sieht den Wert: " + subtask.get());
            }
            // ... but not by a thread from an ExecutorService
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var future = executor.submit(() -> CORRELATION_ID.isBound());
                System.out.println("ExecutorService.submit sieht den Wert: " + future.get());
            }
            return null;
        });
    }
}
