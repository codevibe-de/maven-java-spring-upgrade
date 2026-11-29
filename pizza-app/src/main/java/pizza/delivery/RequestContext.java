package pizza.delivery;

/**
 * Holds request scoped data - the correlation id - as a {@link ScopedValue} (Java 25).
 * <p>
 * The value is bound for the duration of one call with {@code ScopedValue.where(CORRELATION_ID, id)}
 * and cannot be changed or forgotten afterwards. Subtasks of a {@code StructuredTaskScope} inherit
 * it, an {@code ExecutorService} does not: {@link DeliveryTimeEstimator} binds it again per task.
 */
public final class RequestContext {

    public static final ScopedValue<String> CORRELATION_ID = ScopedValue.newInstance();

    private RequestContext() {
    }

    /**
     * @return the correlation id bound for the current call, or {@code null} if none is bound
     */
    public static String getCorrelationId() {
        return CORRELATION_ID.isBound() ? CORRELATION_ID.get() : null;
    }
}
