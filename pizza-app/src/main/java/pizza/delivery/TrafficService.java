package pizza.delivery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Simulates a slow, blocking call to an external traffic API.
 */
@Service
public class TrafficService {

    private static final Logger LOG = LoggerFactory.getLogger(TrafficService.class);

    private static final String TRAFFIC_API_URL = "https://traffic.example.com/api/v1/delay";

    private final long latencyMillis;

    public TrafficService(@Value("${app.delivery.traffic-latency-ms:200}") long latencyMillis) {
        this.latencyMillis = latencyMillis;
    }

    /**
     * Returns the expected traffic delay in minutes for the given postal code.
     * <p>
     * The remote API requires the correlation id of the original request, which is taken from
     * the {@link RequestContext} of the calling thread.
     *
     * @throws IllegalStateException if the calling thread has no correlation id
     */
    public TrafficInfo getTrafficInfo(String postalCode) {
        String correlationId = RequestContext.getCorrelationId();
        if (correlationId == null) {
            throw new IllegalStateException("No correlation id in RequestContext of thread " + Thread.currentThread().getName());
        }

        String requestBody = "{\n" +
                "  \"postalCode\": \"" + postalCode + "\",\n" +
                "  \"correlationId\": \"" + correlationId + "\"\n" +
                "}";
        LOG.trace("POST {}\n{}", TRAFFIC_API_URL, requestBody);

        try {
            Thread.sleep(latencyMillis); // the "network"
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for traffic API", e);
        }

        // deterministic fake answer: 0..14 minutes delay depending on the postal code
        int delay = postalCode == null ? 0 : Math.abs(postalCode.hashCode() % 15);
        return new TrafficInfo(delay, correlationId);
    }

    /**
     * Answer of the traffic API.
     */
    public static final class TrafficInfo {

        private final int delayMinutes;
        private final String correlationId;

        public TrafficInfo(int delayMinutes, String correlationId) {
            this.delayMinutes = delayMinutes;
            this.correlationId = correlationId;
        }

        public int getDelayMinutes() {
            return delayMinutes;
        }

        public String getCorrelationId() {
            return correlationId;
        }

        @Override
        public String toString() {
            return "TrafficInfo{delayMinutes=" + delayMinutes + ", correlationId='" + correlationId + "'}";
        }
    }
}
