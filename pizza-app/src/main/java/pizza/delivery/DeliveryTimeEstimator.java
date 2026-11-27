package pizza.delivery;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Estimates delivery times for many orders in parallel.
 * <p>
 * Every estimation blocks on the {@link TrafficService}. Each estimation runs in its own virtual
 * thread: a blocked virtual thread releases its carrier thread, so 1,000 orders with 200 ms per
 * call take about 200 ms instead of 10 seconds with a pool of 20 platform threads.
 */
@Component
public class DeliveryTimeEstimator {

    private final TrafficService trafficService;

    public DeliveryTimeEstimator(TrafficService trafficService) {
        this.trafficService = trafficService;
    }

    public DeliveryEstimate estimate(DeliveryRequest request) {
        TrafficService.TrafficInfo trafficInfo = trafficService.getTrafficInfo(request.getPostalCode());
        return new DeliveryEstimate(
                request.getOrderId(),
                request.getPreparationMinutes() + trafficInfo.getDelayMinutes(),
                trafficInfo.getCorrelationId());
    }

    public List<DeliveryEstimate> estimateAll(List<DeliveryRequest> requests) {
        // the virtual threads do not see the caller's ThreadLocal - copy it by hand
        String correlationId = RequestContext.getCorrelationId();

        // one virtual thread per task, never pooled; close() waits for all tasks
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<DeliveryEstimate>> futures = new ArrayList<Future<DeliveryEstimate>>();
            for (DeliveryRequest request : requests) {
                futures.add(executor.submit(() -> {
                    // a fresh thread per task: no stale value to clear afterwards
                    RequestContext.setCorrelationId(correlationId);
                    return estimate(request);
                }));
            }

            List<DeliveryEstimate> estimates = new ArrayList<DeliveryEstimate>();
            for (Future<DeliveryEstimate> future : futures) {
                try {
                    estimates.add(future.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    cancelAll(futures);
                    throw new IllegalStateException("Interrupted while estimating delivery times", e);
                } catch (ExecutionException e) {
                    // one failure: the other tasks keep running unless we cancel them ourselves
                    cancelAll(futures);
                    throw new IllegalStateException("Delivery time estimation failed", e.getCause());
                }
            }
            return estimates;
        }
    }

    private static void cancelAll(List<Future<DeliveryEstimate>> futures) {
        for (Future<DeliveryEstimate> future : futures) {
            future.cancel(true);
        }
    }
}
