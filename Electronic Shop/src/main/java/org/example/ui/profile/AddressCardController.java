package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import org.example.orders.address.Address;

import java.util.function.Consumer;

public class AddressCardController {

    @FXML
    private Label addressLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button reactivateButton;

    private Address address;

    private Consumer<Address> onEdit;
    private Consumer<Address> onDelete;
    private Consumer<Address> onReactivate;

    public void setData(Address address,
                        Consumer<Address> onEdit,
                        Consumer<Address> onDelete,
                        Consumer<Address> onReactivate
    ) {
        this.address = address;
        this.onEdit = onEdit;
        this.onDelete = onDelete;
        this.onReactivate = onReactivate;

        addressLabel.setText(address.street() + " " + address.houseNumber()
                + "\n" + address.city() + ", "
                + address.postalCode()
                + "\n" + address.countryCode()
        );

        statusLabel.setText(address.active() ? "Active" : "Inactive");

        editButton.setVisible(address.active());
        editButton.setManaged(address.active());

        deleteButton.setVisible(address.active());
        deleteButton.setManaged(address.active());

        reactivateButton.setVisible(!address.active());
        reactivateButton.setManaged(!address.active());
    }

    @FXML
    private void editAddress() {
        if (onEdit != null) onEdit.accept(address);
    }

    @FXML
    private void deleteAddress() {
        if (onDelete != null) onDelete.accept(address);
    }

    @FXML
    private void reactivateAddress() {
        if (onReactivate != null) onReactivate.accept(address);
    }
}
