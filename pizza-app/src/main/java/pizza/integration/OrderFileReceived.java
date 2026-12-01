package pizza.integration;

import java.util.Map;

/**
 * Published when an order file was read. The file is deleted afterwards, so the event (stored in
 * the event publication registry) is the only record of the order until it is placed.
 *
 * @param phoneNumber       the phone number of the ordering customer
 * @param productQuantities product ids mapped to the quantities ordered
 */
public record OrderFileReceived(String phoneNumber, Map<String, Integer> productQuantities) {
}
