package pizza.delivery;

import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.ImportGrpcClients;
import pizza.dispatch.api.DispatchServiceGrpc.DispatchServiceBlockingStub;

/**
 * Registers a blocking stub of the delivery service as a bean. "delivery" is a logical channel
 * name, the real address is set with {@code spring.grpc.client.channel.delivery.target}.
 */
@Configuration
@ImportGrpcClients(target = "delivery", types = DispatchServiceBlockingStub.class)
public class DispatchClientConfig {
}
