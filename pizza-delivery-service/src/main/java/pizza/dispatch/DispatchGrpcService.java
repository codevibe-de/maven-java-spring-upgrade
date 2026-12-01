package pizza.dispatch;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.grpc.server.service.GrpcService;
import pizza.dispatch.api.DispatchReply;
import pizza.dispatch.api.DispatchRequest;
import pizza.dispatch.api.DispatchServiceGrpc;

import java.util.List;

/**
 * Implements the {@code DispatchService} from {@code dispatch.proto}: the base class is generated,
 * the bean is registered with the gRPC server automatically.
 */
@GrpcService
public class DispatchGrpcService extends DispatchServiceGrpc.DispatchServiceImplBase {

    private static final Logger LOG = LoggerFactory.getLogger(DispatchGrpcService.class);

    private static final List<String> DRIVERS = List.of("Gino", "Maria", "Luca", "Sofia");

    @Override
    public void assignDriver(DispatchRequest request, StreamObserver<DispatchReply> responseObserver) {
        String correlationId = CorrelationIdServerInterceptor.CORRELATION_ID.get();
        if (request.getPostalCode().isBlank()) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("postal_code is required (order " + request.getOrderId() + ")")
                    .asRuntimeException());
            return;
        }

        // deterministic fake: driver and travel time depend on the postal code
        int hash = Math.abs(request.getPostalCode().hashCode());
        DispatchReply reply = DispatchReply.newBuilder()
                .setOrderId(request.getOrderId())
                .setDriver(DRIVERS.get(hash % DRIVERS.size()))
                .setEtaMinutes(10 + hash % 20)
                .setCorrelationId(correlationId == null ? "" : correlationId)
                .build();
        LOG.info("AssignDriver order={} postalCode={} correlationId={} -> driver={}, eta={} min",
                request.getOrderId(), request.getPostalCode(), correlationId, reply.getDriver(), reply.getEtaMinutes());

        responseObserver.onNext(reply);
        responseObserver.onCompleted();
    }
}
