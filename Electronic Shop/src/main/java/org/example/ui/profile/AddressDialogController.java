package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

import org.example.orders.address.Address;

import java.util.Locale;

public class AddressDialogController {

    @FXML
    private TextField streetField;

    @FXML
    private TextField houseNumberField;

    @FXML
    private TextField cityField;

    @FXML
    private TextField postalCodeField;

    @FXML
    private TextField countryCodeField;

    private Address existingAddress;

    public void setData(Address address) {
        this.existingAddress = address;

        if (address == null) return;

        streetField.setText(address.street());
        houseNumberField.setText(address.houseNumber());
        cityField.setText(address.city());
        postalCodeField.setText(address.postalCode());
        countryCodeField.setText(address.countryCode());
    }

    public boolean isValid() {
        String countryCode = getCountryCode();

        return !streetField.getText().trim().isEmpty()
                && !houseNumberField.getText().trim().isEmpty()
                && !cityField.getText().trim().isEmpty()
                && !postalCodeField.getText().trim().isEmpty()
                && countryCode.matches("[A-Z]{2}");
    }

    public Address buildAddress(Long userId) {
        String street = streetField.getText().trim();
        String houseNumber = houseNumberField.getText().trim();
        String city = cityField.getText().trim();
        String postalCode = postalCodeField.getText().trim();
        String countryCode = getCountryCode();

        if (existingAddress == null) {
            return new Address(
                    null,
                    userId,
                    street,
                    houseNumber,
                    city,
                    postalCode,
                    countryCode,
                    true
            );
        }

        return existingAddress
                .withStreet(street)
                .withHouseNumber(houseNumber)
                .withCity(city)
                .withPostalCode(postalCode)
                .withCountryCode(countryCode);
    }

    private String getCountryCode() {
        return countryCodeField
                .getText()
                .trim()
                .toUpperCase(Locale.ROOT);
    }
}
