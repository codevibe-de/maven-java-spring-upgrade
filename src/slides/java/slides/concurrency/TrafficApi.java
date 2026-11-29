package slides.concurrency;

/// Stand-in for the slow, blocking traffic API of the guiding application.
final class TrafficApi {

    private TrafficApi() {
    }

    /// Blocks for 200 ms and returns the traffic delay in minutes.
    ///
    /// Reads the correlation id from the scoped value: no parameter, no copying by hand.
    /// The postal code `00000` simulates a call that fails at once.
    static int delayMinutes(String postalCode) throws InterruptedException {
        String correlationId = RequestContext.CORRELATION_ID.get(); // NoSuchElementException if unbound
        if (postalCode.equals("00000")) {
            throw new IllegalStateException("traffic API failed for " + postalCode); // fails at once
        }
        try {
            Thread.sleep(200); // the "network"
        } catch (InterruptedException e) {
            System.out.printf("  Verkehr %s abgebrochen (%s)%n", postalCode, correlationId);
            throw e;
        }
        return Math.abs(postalCode.hashCode() % 15);
    }
}
