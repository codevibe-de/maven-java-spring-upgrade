package pizza.dispatch.api;

import io.grpc.Metadata;

/**
 * gRPC metadata (the "headers") that client and server of the {@code DispatchService} agree on.
 */
public final class DispatchHeaders {

    /**
     * Correlation id of the original HTTP request, as {@code X-Correlation-Id} is for REST.
     */
    public static final Metadata.Key<String> CORRELATION_ID =
            Metadata.Key.of("x-correlation-id", Metadata.ASCII_STRING_MARSHALLER);

    private DispatchHeaders() {
    }
}
