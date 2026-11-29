package slides.concurrency;

/// Stand-in for a second blocking call: how long the kitchen needs.
final class KitchenApi {

    private KitchenApi() {
    }

    static int preparationMinutes(String orderId) throws InterruptedException {
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            System.out.println("  Küche " + orderId + " abgebrochen");
            throw e;
        }
        return 12 + Math.abs(orderId.hashCode() % 8);
    }
}
