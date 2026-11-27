package pizza.customer;

/**
 * Immutable value object for creating a customer.
 */
public record CreateCustomerRequest(String fullName, Address address, String phoneNumber) {
}
