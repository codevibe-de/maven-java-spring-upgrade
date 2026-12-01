package pizza.delivery;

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

    @Test
    void estimateAll_bindsCorrelationIdInWorkerThreads() {
        // given
        List<DeliveryRequest> requests = new ArrayList<DeliveryRequest>();
        for (int i = 0; i < 50; i++) {
            requests.add(new DeliveryRequest((long) i, "9707" + (i % 10), 20));
        }

        // when
        List<DeliveryEstimate> estimates = ScopedValue.where(RequestContext.CORRELATION_ID, "test-123")
                .call(() -> estimator.estimateAll(requests));

        // then
        assertThat(estimates).hasSize(50);
        for (int i = 0; i < estimates.size(); i++) {
            DeliveryEstimate estimate = estimates.get(i);
            assertThat(estimate.orderId()).isEqualTo((long) i);
            assertThat(estimate.correlationId()).isEqualTo("test-123");
            assertThat(estimate.minutes()).isBetween(20, 34);
        }
    }

    @Test
    void estimate_isDeterministic() {
        var request = new DeliveryRequest(1L, "97070", 20);
        var abc = ScopedValue.where(RequestContext.CORRELATION_ID, "abc");

        DeliveryEstimate first = abc.call(() -> estimator.estimate(request));
        DeliveryEstimate second = abc.call(() -> estimator.estimate(request));

        assertThat(first).isEqualTo(second);
    }

    @Test
    void estimateMinutes_worksWithAndWithoutBoundCorrelationId() {
        // a tool call of an AI model may run outside of an HTTP request: nothing is bound
        int unbound = estimator.estimateMinutes("97070");
        int bound = ScopedValue.where(RequestContext.CORRELATION_ID, "abc")
                .call(() -> estimator.estimateMinutes("97070"));

        assertThat(unbound).isEqualTo(bound).isBetween(20, 34);
    }

    /**
     * Shows why {@link DeliveryTimeEstimator} binds the value again per task: a thread of an
     * ExecutorService, pooled or virtual, does not inherit the scoped value of the submitting call.
     */
    @Test
    void plainExecutor_losesCorrelationId() throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<String> seenByWorker = ScopedValue.where(RequestContext.CORRELATION_ID, "lost")
                    .call(() -> executor.submit(RequestContext::getCorrelationId));
            assertThat(seenByWorker.get()).isNull();
        }
    }

    @Test
    void trafficService_requiresCorrelationId() {
        assertThatThrownBy(() -> new TrafficService(0).getTrafficInfo("97070"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No correlation id");
    }
}
