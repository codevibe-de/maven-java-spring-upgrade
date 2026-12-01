package pizza.delivery;

import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ForwardingClientCall;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import org.springframework.grpc.client.GlobalClientInterceptor;
import org.springframework.stereotype.Component;
import pizza.dispatch.api.DispatchHeaders;

/**
 * Sends the correlation id of the current request as gRPC metadata with every outgoing call.
 */
@Component
@GlobalClientInterceptor
public class CorrelationIdClientInterceptor implements ClientInterceptor {

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
            MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {
        // read on the calling thread, where the ScopedValue is bound
        String correlationId = RequestContext.getCorrelationId();
        return new ForwardingClientCall.SimpleForwardingClientCall<>(next.newCall(method, callOptions)) {
            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {
                if (correlationId != null) {
                    headers.put(DispatchHeaders.CORRELATION_ID, correlationId);
                }
                super.start(responseListener, headers);
            }
        };
    }
}
