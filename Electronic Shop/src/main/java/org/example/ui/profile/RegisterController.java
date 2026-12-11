package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import lombok.Setter;

import org.example.factory.Factory;
import org.example.ui.header.HeaderController;
import org.example.user.RegisterRequest;
import org.example.user.UserResponse;
import org.example.user.UserSession;
import org.example.rest.RestClient;
import org.example.ui.app.AppLayoutController;

import java.time.LocalDate;
import java.util.Locale;

public class RegisterController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private DatePicker birthDatePicker;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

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
    private void handleRegister() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase(Locale.ROOT);
        String phone = phoneField.getText().trim();

        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        LocalDate birthDate = birthDatePicker.getValue();

        if (firstName.isEmpty() || email.isEmpty() || password.isEmpty() || birthDate == null) {
            showError("Fill in all required fields.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showError("Enter a valid email address.");
            return;
        }

        if (password.length() < 8) {
            showError("Password must contain at least 8 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        if (birthDate.isAfter(LocalDate.now())) {
            showError("Birth date cannot be in the future.");
            return;
        }

        RegisterRequest request = new RegisterRequest(
                firstName,
                lastName.isEmpty() ? null : lastName,
                email,
                password,
                phone.isEmpty() ? null : phone,
                birthDate
        );

        try {
            UserResponse response = restClient.post("/users/register", request, UserResponse.class);
            userSession.login(response.toUser());

            if (appLayoutController != null) appLayoutController.goBack();
            if (onAuthenticated != null) onAuthenticated.run();
        } catch (RuntimeException e) {
            showError("Unable to register. Check your email or server connection.");
        }
    }

    public void setData(AppLayoutController appLayoutController) {
        this.appLayoutController = appLayoutController;
        headerController.configure(appLayoutController);
    }

    @FXML
    private void openLogin() {
        appLayoutController.goBack();
        AuthPageNavigator.openLogin(appLayoutController, onAuthenticated);
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}
