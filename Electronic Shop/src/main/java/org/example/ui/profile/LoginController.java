package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import lombok.Setter;

import org.example.factory.Factory;
import org.example.ui.header.HeaderController;
import org.example.user.LoginRequest;
import org.example.user.UserResponse;
import org.example.user.UserSession;
import org.example.rest.RestClient;
import org.example.ui.app.AppLayoutController;

import java.util.Locale;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private HeaderController headerController;

    @Setter
    private AppLayoutController appLayoutController;

    @Setter
    private Runnable onAuthenticated;

    private final RestClient restClient = Factory.INSTANCE.getRestClient();
    private final UserSession userSession = Factory.INSTANCE.getUserSession();

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim().toLowerCase(Locale.ROOT);
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Enter email and password.");
            return;
        }

        try {
            UserResponse response = restClient.post("/users/login", new LoginRequest(email, password), UserResponse.class);

            userSession.login(response.toUser());

            if (appLayoutController != null) appLayoutController.goBack();
            if (onAuthenticated != null) onAuthenticated.run();
        } catch (RuntimeException e) {
            showError("Invalid email or password, or server unavailable.");
        }
    }

    public void setData(AppLayoutController appLayoutController) {
        this.appLayoutController = appLayoutController;
        headerController.configure(appLayoutController);
    }

    @FXML
    private void openRegister() {
        appLayoutController.goBack();
        AuthPageNavigator.openRegister(appLayoutController, onAuthenticated);
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}
