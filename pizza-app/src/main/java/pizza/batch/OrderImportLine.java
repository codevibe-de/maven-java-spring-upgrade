package pizza.batch;

/**
 * One line of an order import file: {@code phoneNumber;productId;quantity}, one order per line.
 */
public record OrderImportLine(String phoneNumber, String productId, int quantity) {
}
