package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import lombok.Setter;

import org.example.factory.Factory;
import org.example.ui.header.HeaderController;
import org.example.user.User;
import org.example.user.UserSession;
import org.example.ui.app.AppLayoutController;

import java.util.function.Consumer;

public class ProfileController {

    @FXML
    private VBox guestContainer;

    @FXML
    private VBox profileContainer;

    @FXML
    private Label nameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label birthDateLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Label roleDescription;

    @FXML
    private HeaderController headerController;

    private Consumer<String> onSearch;

    private AppLayoutController appLayoutController;

    private final UserSession userSession = Factory.INSTANCE.getUserSession();

    @FXML
    private void initialize() {
        refresh();
    }

    public void refresh() {
        boolean loggedIn = userSession.isLoggedIn();

        guestContainer.setVisible(!loggedIn);
        guestContainer.setManaged(!loggedIn);

        profileContainer.setVisible(loggedIn);
        profileContainer.setManaged(loggedIn);

        if (!loggedIn) return;

        User user = userSession.getCurrentUser();

        nameLabel.setText(user.firstName() + " " + (user.lastName() == null ? "" : user.lastName()));
        emailLabel.setText("Email: " + user.email());
        phoneLabel.setText("Phone: " + (user.phoneNumber() == null ? "Not provided" : user.phoneNumber()));
        birthDateLabel.setText("Birth date: " + user.birthDate());
        roleLabel.setText("Role: " + user.role());

        switch (user.role()) {
            case CUSTOMER -> roleDescription.setText("You can shop, manage your cart and view your orders.");
            case SELLER -> roleDescription.setText("You can manage your products and orders.");
            case ADMIN -> roleDescription.setText("You have access to administration features.");
        }
    }

    public void setData(AppLayoutController appLayoutController) {
        this.appLayoutController = appLayoutController;

        headerController.setData(appLayoutController);
        refresh();
    }

    @FXML
    private void openLogin() {
        AuthPageNavigator.openLogin(appLayoutController, this::refresh);
    }

    @FXML
    private void openRegister() {
        AuthPageNavigator.openRegister(appLayoutController, this::refresh);
    }

    @FXML
    private void logout() {
        userSession.logout();
        refresh();
    }
}
