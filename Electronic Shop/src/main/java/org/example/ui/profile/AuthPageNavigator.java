package org.example.ui.profile;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import org.example.ui.app.AppLayoutController;

import java.io.IOException;
import java.util.function.Consumer;

public class AuthPageNavigator {

    private AuthPageNavigator() {
    }

    public static void openProfile(AppLayoutController appLayout) {
        try {
            var loader = new FXMLLoader(AuthPageNavigator.class.getResource("Profile.fxml"));
            Parent page = loader.load();

            ProfileController controller = loader.getController();
            controller.setData(appLayout);

            appLayout.navigateTo(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void openLogin(
            AppLayoutController appLayout,
            Runnable onAuthenticated) {

        open(
                appLayout,
                "/org/example/ui/profile/Login.fxml",
                controller -> {
                    LoginController login = (LoginController) controller;
                    login.setData(appLayout);
                    login.setOnAuthenticated(onAuthenticated);
                }
        );
    }

    public static void openRegister(
            AppLayoutController appLayout,
            Runnable onAuthenticated) {

        open(
                appLayout,
                "/org/example/ui/profile/Register.fxml",
                controller -> {
                    RegisterController register = (RegisterController) controller;

                    register.setData(appLayout);
                    register.setOnAuthenticated(onAuthenticated);
                }
        );
    }

    private static void open(AppLayoutController appLayout, String resource, Consumer<Object> configure) {
        try {
            var loader = new FXMLLoader(AuthPageNavigator.class.getResource(resource));
            Parent page = loader.load();

            Object controller = loader.getController();
            configure.accept(controller);

            appLayout.navigateTo(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
