package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import lombok.Setter;

import org.example.factory.Factory;
import org.example.ui.header.HeaderController;
import org.example.user.PasswordUtil;
import org.example.user.User;
import org.example.user.UserDao;
import org.example.user.UserSession;
import org.example.ui.app.AppLayoutController;

import java.time.LocalDate;
import java.util.Locale;
import java.util.NoSuchElementException;

import static javafx.collections.FXCollections.observableArrayList;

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
    private ChoiceBox<User.Role> roleChoiceBox;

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

    private final UserDao userDao = Factory.INSTANCE.getUserDao();
    private final UserSession userSession = Factory.INSTANCE.getUserSession();

    @FXML
    private void initialize() {
        roleChoiceBox.setItems(observableArrayList(User.Role.CUSTOMER, User.Role.SELLER));
        roleChoiceBox.setValue(User.Role.CUSTOMER);
    }

    @FXML
    private void handleRegister() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase(Locale.ROOT);
        String phone = phoneField.getText().trim();

        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        LocalDate birthDate = birthDatePicker.getValue();
        User.Role role = roleChoiceBox.getValue();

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

        if (role == null) {
            showError("Select an account type.");
            return;
        }

        try {
            userDao.findByEmail(email);
            showError("An account with this email already exists.");
            return;

        } catch (NoSuchElementException ignored) {
            // Email is available.
        }

        User newUser = new User(
                null,
                firstName,
                lastName.isEmpty() ? null : lastName,
                email,
                PasswordUtil.hash(password),
                role,
                phone.isEmpty() ? null : phone,
                true,
                birthDate
        );

        User createdUser = userDao.create(newUser);

        userSession.login(createdUser);

        if (appLayoutController != null) appLayoutController.goBack();
        if (onAuthenticated != null) onAuthenticated.run();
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
