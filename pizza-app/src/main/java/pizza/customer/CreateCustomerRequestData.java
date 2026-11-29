package pizza.customer;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

public class CreateCustomerRequestData {

    @NotBlank
    private final String fullName;

    private final Address address;

    private final String phoneNumber;

    @JsonCreator
    public CreateCustomerRequestData(
            @JsonProperty("fullName") String fullName,
            @JsonProperty("address") Address address,
            @JsonProperty("phoneNumber") String phoneNumber
    ) {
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
    public String toString() {
        return "CreateCustomerRequestData{" +
                "fullName='" + fullName + '\'' +
                ", address=" + address +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}
