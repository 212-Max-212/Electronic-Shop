package org.example.ui.checkout;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import org.example.orders.address.Address;
import org.example.orders.address.AddressDao;
import org.example.orders.order.Order;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.user.User;
import org.example.user.UserSession;

import java.util.List;
import java.util.Locale;

public class CheckoutController {

    @FXML
    private ComboBox<Address> addressComboBox;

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

    @FXML
    private Label messageLabel;

    @FXML
    private HeaderController headerController;

    private AppLayoutController appLayoutController;
    private AddressDao addressDao;
    private UserSession userSession;


    @FXML
    private void handleAddAddress() {
        messageLabel.setText("");
        User user = userSession.getCurrentUser();

        if (user == null) {
            messageLabel.setText("Please log in first.");
            return;
        }

        String street = streetField.getText().trim();
        String houseNumber = houseNumberField.getText().trim();
        String city = cityField.getText().trim();
        String postalCode = postalCodeField.getText().trim();
        String countryCode = countryCodeField.getText().trim().toUpperCase(Locale.ROOT);

        if (street.isEmpty()
                || houseNumber.isEmpty()
                || city.isEmpty()
                || postalCode.isEmpty()
                || countryCode.isEmpty()) {
            messageLabel.setText("Please fill in all address fields.");
            return;
        }

        if (!countryCode.matches("[A-Z]{2}")) {
            messageLabel.setText("Country code must contain two letters.");
            return;
        }

        try {
            Address address = addressDao.create(new Address(
                    null,
                    user.id(),
                    street,
                    houseNumber,
                    city,
                    postalCode,
                    countryCode,
                    true
            ));

            addressComboBox.getItems().add(address);
            addressComboBox.getSelectionModel().select(address);

            clearAddressFields();
            messageLabel.setText("Address saved successfully.");
        } catch (RuntimeException e) {
            messageLabel.setText("Could not save address: " + e.getMessage());
        }
    }

    @FXML
    private void handleCheckout() {
        messageLabel.setText("");
        Address selectedAddress = addressComboBox.getSelectionModel().getSelectedItem();

        if (selectedAddress == null) {
            messageLabel.setText("Please select a delivery address.");
            return;
        }

        try {
            Order order = appLayoutController.completeCheckout(selectedAddress.id());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Order completed");
            alert.setHeaderText("Your order has been placed!");
            alert.setContentText("Order number: " + order.id() + "\nTotal: " + order.totalPrice() + " €");
            alert.showAndWait();

            appLayoutController.goBack();
        } catch (RuntimeException e) {
            messageLabel.setText("Could not place order: " + e.getMessage());
        }
    }

    public void setData(
            AppLayoutController appLayoutController,
            AddressDao addressDao,
            UserSession userSession
    ) {
        this.appLayoutController = appLayoutController;
        this.addressDao = addressDao;
        this.userSession = userSession;

        headerController.configure(appLayoutController);

        configureAddressComboBox();
        loadAddresses();
    }

    private void configureAddressComboBox() {
        addressComboBox.setConverter(new StringConverter<>() {

            @Override
            public String toString(Address address) {
                if (address == null) return "";

                return address.street() + " "
                        + address.houseNumber() + ", "
                        + address.city() + ", "
                        + address.postalCode() + ", "
                        + address.countryCode();
            }

            @Override
            public Address fromString(String string) {
                return null;
            }
        });
    }

    private void loadAddresses() {
        User user = userSession.getCurrentUser();

        if (user == null) {
            messageLabel.setText("Please log in before placing an order.");
            return;
        }

        try {
            List<Address> addresses = addressDao.findActiveByUserId(user.id());
            addressComboBox.getItems().setAll(addresses);

            if (addresses.isEmpty()) {
                messageLabel.setText("You don't have any saved addresses. Add one first.");
                return;
            }

            addressComboBox.getSelectionModel().selectFirst();
        } catch (RuntimeException e) {
            messageLabel.setText("Could not load addresses: " + e.getMessage());
        }
    }

    private void clearAddressFields() {
        streetField.clear();
        houseNumberField.clear();
        cityField.clear();
        postalCodeField.clear();
        countryCodeField.clear();
    }
}
