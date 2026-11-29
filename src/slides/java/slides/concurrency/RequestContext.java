package slides.concurrency;

/// Request scoped data as a scoped value instead of a `ThreadLocal` (final in Java 25).
///
/// Compare `pizza.delivery.RequestContext` in the guiding application.
public final class RequestContext {

    /// The correlation id of the current request; bound with `ScopedValue.where(...)`.
    public static final ScopedValue<String> CORRELATION_ID = ScopedValue.newInstance();

    private RequestContext() {
    }
}
