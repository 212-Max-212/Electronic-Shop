package org.example.ui.header;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import lombok.Setter;
import org.example.ui.app.AppLayoutController;
import org.example.ui.profile.AuthPageNavigator;

import java.util.function.Consumer;

public class HeaderController {

    @FXML
    private Button backButton;

    @FXML
    private TextField searchField;

    @FXML
    private Button searchButton;

    @FXML
    private Button cartButton;

    @FXML
    private Button profileButton;

    @Setter
    private Runnable onCartOpen;

    @Setter
    private Runnable onProfile;

    @Setter
    private Consumer<String> onSearch;

    private Runnable onBack;

    @FXML
    private void initialize() {
        backButton.setOnAction(event -> {
            if (onBack != null)
                onBack.run();
        });

        searchButton.setOnAction(event -> handleSearch());
        searchField.setOnAction(event -> handleSearch());

        cartButton.setOnAction(event -> {
            if (onCartOpen != null)
                onCartOpen.run();
        });

        profileButton.setOnAction(event -> {
            if (onProfile != null)
                onProfile.run();
        });
    }

    private void handleSearch() {
        if (onSearch != null) onSearch.accept(searchField.getText().trim());
    }

    public void setOnBack(Runnable action) {
        this.onBack = action;

        boolean enabled = action != null;

        backButton.setVisible(enabled);
        backButton.setManaged(enabled);
    }

    public void setData(AppLayoutController appLayoutController) {
        setOnBack(appLayoutController::goBack);
        setOnCartOpen(appLayoutController::openCart);
        setOnProfile(appLayoutController::openProfile);
        setOnSearch(appLayoutController::searchFromAnywhere);
    }
}

