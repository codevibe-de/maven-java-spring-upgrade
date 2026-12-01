package pizza.delivery;

import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pizza.dispatch.api.DispatchReply;
import pizza.dispatch.api.DispatchRequest;
import pizza.dispatch.api.DispatchServiceGrpc.DispatchServiceBlockingStub;

/**
 * Asks the separate delivery service (gRPC) for a driver.
 */
@Service
public class DriverDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(DriverDispatcher.class);

    private final DispatchServiceBlockingStub dispatch;

    public DriverDispatcher(DispatchServiceBlockingStub dispatch) {
        this.dispatch = dispatch;
    }

    public DriverAssignment assignDriver(Long orderId, String postalCode) {
        var request = DispatchRequest.newBuilder()
                .setOrderId(orderId)
                .setPostalCode(postalCode == null ? "" : postalCode)
                .build();
        try {
            DispatchReply reply = dispatch.assignDriver(request);
            LOG.info("Order {} dispatched to {}, eta {} min", orderId, reply.getDriver(), reply.getEtaMinutes());
            return new DriverAssignment(reply.getOrderId(), reply.getDriver(), reply.getEtaMinutes(), reply.getCorrelationId());
        } catch (StatusRuntimeException e) {
            // a remote call can fail in ways a method call cannot: UNAVAILABLE, DEADLINE_EXCEEDED, ...
            LOG.warn("Delivery service failed for order {}: {}", orderId, e.getStatus());
            HttpStatus status = switch (e.getStatus().getCode()) {
                case INVALID_ARGUMENT -> HttpStatus.BAD_REQUEST;
                default -> HttpStatus.SERVICE_UNAVAILABLE;
            };
            throw new ResponseStatusException(status, "Delivery service: " + e.getStatus().getCode(), e);
        }
    }
}
