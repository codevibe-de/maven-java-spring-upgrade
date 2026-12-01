package pizza.dispatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The delivery service: a separate Spring Boot application next to {@code pizza-app}. It has no
 * servlet container, only a gRPC server on Netty (port 9090).
 */
@SpringBootApplication
public class DeliveryServiceApp {

    public static void main(String[] args) {
        SpringApplication.run(DeliveryServiceApp.class, args);
    }
}
