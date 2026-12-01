package pizza.delivery;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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

    /**
     * Minutes from order to the pizza leaving the shop, used when no better value is known.
     */
    public static final int DEFAULT_PREPARATION_MINUTES = 20;

    private final TrafficService trafficService;

    public DeliveryTimeEstimator(TrafficService trafficService) {
        this.trafficService = trafficService;
    }

    public DeliveryEstimate estimate(DeliveryRequest request) {
        TrafficService.TrafficInfo trafficInfo = trafficService.getTrafficInfo(request.postalCode());
        return new DeliveryEstimate(
                request.orderId(),
                request.preparationMinutes() + trafficInfo.delayMinutes(),
                trafficInfo.correlationId());
    }

    /**
     * Estimates the delivery time of a new order to the given postal code.
     * <p>
     * Outside of an HTTP request, e.g. in a tool call of an AI model, no correlation id may be
     * bound: then a new one is bound for this call.
     *
     * @return the estimated minutes until delivery
     */
    public int estimateMinutes(String postalCode) {
        var request = new DeliveryRequest(null, postalCode, DEFAULT_PREPARATION_MINUTES);
        if (RequestContext.getCorrelationId() != null) {
            return estimate(request).minutes();
        }
        return ScopedValue
                .where(RequestContext.CORRELATION_ID, UUID.randomUUID().toString())
                .call(() -> estimate(request))
                .minutes();
    }

    public List<DeliveryEstimate> estimateAll(List<DeliveryRequest> requests) {
        // an ExecutorService does not inherit scoped values - bind the caller's value per task
        String correlationId = RequestContext.getCorrelationId();

        // one virtual thread per task, never pooled; close() waits for all tasks
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = new ArrayList<Future<DeliveryEstimate>>();
            for (DeliveryRequest request : requests) {
                futures.add(executor.submit(() -> ScopedValue
                        .where(RequestContext.CORRELATION_ID, correlationId)
                        .call(() -> estimate(request))));
            }

            var estimates = new ArrayList<DeliveryEstimate>();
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
