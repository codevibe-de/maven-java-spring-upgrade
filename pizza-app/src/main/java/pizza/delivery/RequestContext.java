package pizza.delivery;

/**
 * Holds request scoped data - the correlation id - for the current thread.
 * <p>
 * A plain {@link ThreadLocal}: whoever hands work to another thread must copy the value over
 * and clean it up again, see {@link DeliveryTimeEstimator}.
 */
public final class RequestContext {

    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<String>();

    private RequestContext() {
    }

    public static String getCorrelationId() {
        return CORRELATION_ID.get();
    }

    public static void setCorrelationId(String correlationId) {
        CORRELATION_ID.set(correlationId);
    }

    public static void clear() {
        CORRELATION_ID.remove();
    }
}
