package org.example.ui.header;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import lombok.Setter;

import org.example.ui.app.AppLayoutController;

import java.util.function.Consumer;

public class HeaderController {

    @FXML
    private Button backButton;

    @FXML
    private Label shopName;

    @FXML
    private HBox searchContainer;

    @FXML
    private TextField searchField;

    @FXML
    private Button searchButton;

    @FXML
    private Button cartButton;

    @FXML
    private Button profileButton;

    // Actions provided by the parent controller.
    @Setter
    private Runnable onCartOpen;

    @Setter
    private Runnable onProfileOpen;

    @Setter
    private Consumer<String> onSearch;

    private Runnable onBack;

    @FXML
    private void initialize() {
        // Navigation actions.
        backButton.setOnAction(event -> {
            if (onBack != null) onBack.run();
        });

        cartButton.setOnAction(event -> {
            if (onCartOpen != null) onCartOpen.run();
        });

        profileButton.setOnAction(event -> {
            if (onProfileOpen != null) onProfileOpen.run();
        });

        // Search can be triggered by clicking the button or pressing Enter.
        searchButton.setOnAction(event -> handleSearch());
        searchField.setOnAction(event -> handleSearch());
    }

    private void handleSearch() {
        if (onSearch == null) return;

        String query = searchField.getText().trim();
        onSearch.accept(query);
    }

    public void setOnBack(Runnable action) {
        this.onBack = action;

        boolean enabled = action != null;

        // Hide the button and remove its layout space when navigation is unavailable.
        backButton.setVisible(enabled);
        backButton.setManaged(enabled);
    }

    public void configure(AppLayoutController controller) {
        setOnBack(controller::goBack);
        setOnCartOpen(controller::openCart);
        setOnProfileOpen(controller::openProfile);
        setOnSearch(controller::searchFromAnywhere);
    }
}
