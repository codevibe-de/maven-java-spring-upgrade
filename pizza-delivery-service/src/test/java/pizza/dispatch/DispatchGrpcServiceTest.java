package pizza.dispatch;

import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.MetadataUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.grpc.test.autoconfigure.AutoConfigureTestGrpcTransport;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.grpc.client.ImportGrpcClients;
import pizza.dispatch.api.DispatchHeaders;
import pizza.dispatch.api.DispatchReply;
import pizza.dispatch.api.DispatchRequest;
import pizza.dispatch.api.DispatchServiceGrpc.DispatchServiceBlockingStub;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Calls the service through an in-process channel: the whole server stack (interceptors,
 * serialization, status codes) runs, but no network port is opened.
 */
@SpringBootTest
@AutoConfigureTestGrpcTransport
@ImportGrpcClients(types = DispatchServiceBlockingStub.class)
class DispatchGrpcServiceTest {

    @Autowired
    DispatchServiceBlockingStub dispatch;

    @Test
    void assignDriver_echoesCorrelationIdFromMetadata() {
        // given
        var headers = new Metadata();
        headers.put(DispatchHeaders.CORRELATION_ID, "corr-42");
        var request = DispatchRequest.newBuilder().setOrderId(7).setPostalCode("97070").build();

        // when
        DispatchReply reply = dispatch
                .withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers))
                .assignDriver(request);

        // then
        assertThat(reply.getOrderId()).isEqualTo(7);
        assertThat(reply.getDriver()).isNotBlank();
        assertThat(reply.getEtaMinutes()).isBetween(10, 29);
        assertThat(reply.getCorrelationId()).isEqualTo("corr-42");
    }

    @Test
    void assignDriver_withoutPostalCode_isInvalidArgument() {
        var request = DispatchRequest.newBuilder().setOrderId(8).build();

        assertThatExceptionOfType(StatusRuntimeException.class)
                .isThrownBy(() -> dispatch.assignDriver(request))
                .satisfies(ex -> assertThat(ex.getStatus().getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT));
    }
}
