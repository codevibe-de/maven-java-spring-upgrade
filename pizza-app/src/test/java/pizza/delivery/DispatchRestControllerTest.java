package pizza.delivery;

import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.ServerInterceptor;
import io.grpc.ServerInterceptors;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import pizza.customer.Address;
import pizza.customer.Customer;
import pizza.customer.CustomerRepository;
import pizza.dispatch.api.DispatchHeaders;
import pizza.dispatch.api.DispatchReply;
import pizza.dispatch.api.DispatchRequest;
import pizza.dispatch.api.DispatchServiceGrpc;
import pizza.order.Order;
import pizza.order.OrderRepository;
import pizza.web.CorrelationIdFilter;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

/**
 * Runs pizza-app against a fake delivery service on a random local port: the Spring-configured
 * Netty channel, the global client interceptor and the deadline from the properties all take part.
 * <p>
 * An in-process server would be faster, but in Spring Boot 4.2 the in-process channel factory does
 * not resolve a logical channel name ("delivery") to an {@code in-process:} target.
 */
@SpringBootTest(properties = "spring.grpc.client.channel.delivery.default.deadline=300ms")
@AutoConfigureMockMvc
class DispatchRestControllerTest {

    static final String SLOW_POSTAL_CODE = "00000";

    static final AtomicReference<String> receivedCorrelationId = new AtomicReference<>();
    static Server server;

    @Autowired
    MockMvcTester mockMvc;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    OrderRepository orderRepository;

    @DynamicPropertySource
    static void startFakeDeliveryService(DynamicPropertyRegistry registry) throws IOException {
        Context.Key<String> correlationId = Context.key("correlation-id");
        ServerInterceptor readHeader = new ServerInterceptor() {
            @Override
            public <ReqT, RespT> io.grpc.ServerCall.Listener<ReqT> interceptCall(
                    io.grpc.ServerCall<ReqT, RespT> call, io.grpc.Metadata headers,
                    io.grpc.ServerCallHandler<ReqT, RespT> next) {
                Context context = Context.current().withValue(correlationId, headers.get(DispatchHeaders.CORRELATION_ID));
                return Contexts.interceptCall(context, call, headers, next);
            }
        };
        var fake = new DispatchServiceGrpc.DispatchServiceImplBase() {
            @Override
            public void assignDriver(DispatchRequest request, StreamObserver<DispatchReply> responseObserver) {
                receivedCorrelationId.set(correlationId.get());
                if (SLOW_POSTAL_CODE.equals(request.getPostalCode())) {
                    sleep(1_000);
                }
                responseObserver.onNext(DispatchReply.newBuilder()
                        .setOrderId(request.getOrderId())
                        .setDriver("Test Driver")
                        .setEtaMinutes(15)
                        .setCorrelationId(correlationId.get())
                        .build());
                responseObserver.onCompleted();
            }
        };
        server = Grpc.newServerBuilderForPort(0, InsecureServerCredentials.create())
                .addService(ServerInterceptors.intercept(fake, readHeader))
                .build()
                .start();
        registry.add("spring.grpc.client.channel.delivery.target", () -> "static://localhost:" + server.getPort());
    }

    @AfterAll
    static void stopFakeDeliveryService() {
        server.shutdownNow();
    }

    @Test
    void dispatch_sendsCorrelationIdAsMetadata() {
        // given
        Order order = saveOrderFor("97070");

        // when / then
        assertThat(mockMvc.post().uri(DeliveryRestController.DISPATCH_ENDPOINT, order.getId())
                .header(CorrelationIdFilter.HEADER, "corr-77")
                .with(httpBasic("admin", "pwd")))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.driver", driver -> assertThat(driver).isEqualTo("Test Driver"))
                .hasPathSatisfying("$.correlationId", id -> assertThat(id).isEqualTo("corr-77"));
        assertThat(receivedCorrelationId.get()).isEqualTo("corr-77");
    }

    @Test
    void dispatch_whenDeliveryServiceTooSlow_isServiceUnavailable() {
        Order order = saveOrderFor(SLOW_POSTAL_CODE);

        assertThat(mockMvc.post().uri(DeliveryRestController.DISPATCH_ENDPOINT, order.getId())
                .with(httpBasic("admin", "pwd")))
                .hasStatus(HttpStatus.SERVICE_UNAVAILABLE);
    }

    private Order saveOrderFor(String postalCode) {
        Customer customer = customerRepository.save(
                new Customer("Dee Spatch", new Address("Domstr. 1", postalCode, "Würzburg"), "0931-" + postalCode));
        return orderRepository.save(new Order(customer, 12.0, null));
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
