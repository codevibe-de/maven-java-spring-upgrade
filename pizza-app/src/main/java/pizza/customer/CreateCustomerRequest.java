package pizza.customer;

import java.util.Objects;

/**
 * Immutable value object for creating a customer - written the long way (no records in Java 11).
 */
public final class CreateCustomerRequest {

    private final String fullName;
    private final Address address;
    private final String phoneNumber;

    public CreateCustomerRequest(String fullName, Address address, String phoneNumber) {
        this.fullName = fullName;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public Address getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CreateCustomerRequest that = (CreateCustomerRequest) o;
        return Objects.equals(fullName, that.fullName)
                && Objects.equals(address, that.address)
                && Objects.equals(phoneNumber, that.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, address, phoneNumber);
    }

    @Override
    public String toString() {
        return "CreateCustomerRequest{" +
                "fullName='" + fullName + '\'' +
                ", address=" + address +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
