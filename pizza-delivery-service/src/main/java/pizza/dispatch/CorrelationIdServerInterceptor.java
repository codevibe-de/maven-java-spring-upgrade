package pizza.dispatch;

import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import org.springframework.grpc.server.GlobalServerInterceptor;
import org.springframework.stereotype.Component;
import pizza.dispatch.api.DispatchHeaders;

/**
 * Reads the correlation id from the call's metadata and makes it available to the service
 * implementation as {@link #CORRELATION_ID} for the duration of the call.
 * <p>
 * A gRPC call is a sequence of listener callbacks (message, half close, ...), not one method call,
 * so a {@code ScopedValue} cannot span it; gRPC's own {@link Context} does.
 */
@Component
@GlobalServerInterceptor
public class CorrelationIdServerInterceptor implements ServerInterceptor {

    public static final Context.Key<String> CORRELATION_ID = Context.key("correlation-id");

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
        Context context = Context.current().withValue(CORRELATION_ID, headers.get(DispatchHeaders.CORRELATION_ID));
        return Contexts.interceptCall(context, call, headers, next);
    }
}
