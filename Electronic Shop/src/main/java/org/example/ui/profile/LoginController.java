package org.example.ui.profile;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import lombok.Setter;

import org.example.factory.Factory;
import org.example.ui.header.HeaderController;
import org.example.user.User;
import org.example.user.UserDao;
import org.example.user.UserSession;
import org.example.user.PasswordUtil;
import org.example.ui.app.AppLayoutController;

import java.util.NoSuchElementException;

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

    private final UserDao userDao = Factory.INSTANCE.getUserDao();
    private final UserSession userSession = Factory.INSTANCE.getUserSession();

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim().toLowerCase();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Enter email and password.");
            return;
        }

        try {
            User user = userDao.findByEmail(email);

            if (!user.active()) {
                showError("This account is deactivated.");
                return;
            }

            if (!PasswordUtil.verify(password, user.passwordHash())) {
                showError("Invalid email or password.");
                return;
            }

            userSession.login(user);

            if (appLayoutController != null) appLayoutController.goBack();
            if (onAuthenticated != null) onAuthenticated.run();
        } catch (NoSuchElementException e) {
            showError("Invalid email or password.");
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
