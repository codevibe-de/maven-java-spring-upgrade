package pizza.delivery;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryTimeEstimatorTest {

    private DeliveryTimeEstimator estimator;

    @BeforeEach
    void setUp() {
        estimator = new DeliveryTimeEstimator(new TrafficService(5));
    }

    @AfterEach
    void tearDown() {
        estimator.shutdown();
        RequestContext.clear();
    }

    @Test
    void estimateAll_copiesCorrelationIdToWorkerThreads() {
        // given
        RequestContext.setCorrelationId("test-123");
        List<DeliveryRequest> requests = new ArrayList<DeliveryRequest>();
        for (int i = 0; i < 50; i++) {
            requests.add(new DeliveryRequest((long) i, "9707" + (i % 10), 20));
        }

        // when
        List<DeliveryEstimate> estimates = estimator.estimateAll(requests);

        // then
        assertThat(estimates).hasSize(50);
        for (int i = 0; i < estimates.size(); i++) {
            DeliveryEstimate estimate = estimates.get(i);
            assertThat(estimate.getOrderId()).isEqualTo((long) i);
            assertThat(estimate.getCorrelationId()).isEqualTo("test-123");
            assertThat(estimate.getMinutes()).isBetween(20, 34);
        }
    }

    @Test
    void estimate_isDeterministic() {
        RequestContext.setCorrelationId("abc");

        DeliveryEstimate first = estimator.estimate(new DeliveryRequest(1L, "97070", 20));
        DeliveryEstimate second = estimator.estimate(new DeliveryRequest(1L, "97070", 20));

        assertThat(first).isEqualTo(second);
    }

    /**
     * Shows the problem the manual copying in {@link DeliveryTimeEstimator} solves: a pooled
     * thread does not see the ThreadLocal of the submitting thread.
     */
    @Test
    void plainExecutor_losesCorrelationId() throws Exception {
        RequestContext.setCorrelationId("lost");
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<String> seenByWorker = executor.submit(RequestContext::getCorrelationId);
            assertThat(seenByWorker.get()).isNull();
        } finally {
            executor.shutdown();
        }
    }

    @Test
    void trafficService_requiresCorrelationId() {
        assertThatThrownBy(() -> new TrafficService(0).getTrafficInfo("97070"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No correlation id");
    }
}
