package pizza.delivery;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Standalone benchmark (no Spring): estimates delivery times for many orders and prints how long
 * it took.
 * <p>
 * Run with {@code ./mvnw -q -pl pizza-app compile exec:java} (after {@code ./mvnw install}).
 * Optional arguments: number of orders (default 1000), latency per traffic call in ms (default 200).
 */
public class DeliveryBenchmark {

    public static void main(String[] args) {
        int orderCount = args.length > 0 ? Integer.parseInt(args[0]) : 1000;
        long latencyMillis = args.length > 1 ? Long.parseLong(args[1]) : 200L;

        List<DeliveryRequest> requests = new ArrayList<DeliveryRequest>();
        for (int i = 0; i < orderCount; i++) {
            requests.add(new DeliveryRequest((long) i, String.valueOf(10000 + i * 7), 20));
        }

        DeliveryTimeEstimator estimator = new DeliveryTimeEstimator(new TrafficService(latencyMillis));
        RequestContext.setCorrelationId(UUID.randomUUID().toString());
        try {
            long start = System.nanoTime();
            List<DeliveryEstimate> estimates = estimator.estimateAll(requests);
            long durationMillis = (System.nanoTime() - start) / 1_000_000;

            System.out.println("Estimated " + estimates.size() + " orders with "
                    + DeliveryTimeEstimator.POOL_SIZE + " threads and " + latencyMillis
                    + " ms latency in " + durationMillis + " ms");
        } finally {
            RequestContext.clear();
            estimator.shutdown();
        }
    }
}
