package pizza.delivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Estimates delivery times for many orders in parallel.
 * <p>
 * Every estimation blocks on the {@link TrafficService}, so a fixed pool of platform threads is
 * used. With 20 threads and 200 ms per call, 1,000 orders take about 10 seconds.
 */
@Component
public class DeliveryTimeEstimator {

    public static final int POOL_SIZE = 20;

    private static final Logger LOG = LoggerFactory.getLogger(DeliveryTimeEstimator.class);

    private final TrafficService trafficService;
    private final ExecutorService executor;

    public DeliveryTimeEstimator(TrafficService trafficService) {
        this.trafficService = trafficService;
        this.executor = Executors.newFixedThreadPool(POOL_SIZE);
    }

    public DeliveryEstimate estimate(DeliveryRequest request) {
        TrafficService.TrafficInfo trafficInfo = trafficService.getTrafficInfo(request.getPostalCode());
        return new DeliveryEstimate(
                request.getOrderId(),
                request.getPreparationMinutes() + trafficInfo.getDelayMinutes(),
                trafficInfo.getCorrelationId());
    }

    public List<DeliveryEstimate> estimateAll(List<DeliveryRequest> requests) {
        // the worker threads do not see the caller's ThreadLocal - copy it by hand
        final String correlationId = RequestContext.getCorrelationId();

        List<Future<DeliveryEstimate>> futures = new ArrayList<Future<DeliveryEstimate>>();
        for (final DeliveryRequest request : requests) {
            futures.add(executor.submit(new Callable<DeliveryEstimate>() {
                @Override
                public DeliveryEstimate call() {
                    RequestContext.setCorrelationId(correlationId);
                    try {
                        return estimate(request);
                    } finally {
                        // pooled threads are reused - never leave a stale value behind
                        RequestContext.clear();
                    }
                }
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

    private static void cancelAll(List<Future<DeliveryEstimate>> futures) {
        for (Future<DeliveryEstimate> future : futures) {
            future.cancel(true);
        }
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        LOG.debug("Delivery estimator thread pool shut down");
    }
}
