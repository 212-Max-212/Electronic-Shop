
package org.example.ui.header;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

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

    private Runnable onBack;
    private Runnable onCart;
    private Runnable onProfile;
    private Consumer<String> onSearch;

    @FXML
    private void initialize() {
        backButton.setOnAction(event -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        searchButton.setOnAction(event -> handleSearch());

        searchField.setOnAction(event -> handleSearch());

        cartButton.setOnAction(event -> {
            if (onCart != null) {
                onCart.run();
            }
        });

        profileButton.setOnAction(event -> {
            if (onProfile != null) {
                onProfile.run();
            }
        });
    }

    private void handleSearch() {
        if (onSearch != null) {
            onSearch.accept(searchField.getText().trim());
        }
    }

    public void setOnBack(Runnable action) {
        this.onBack = action;

        boolean enabled = action != null;
        backButton.setVisible(enabled);
        backButton.setManaged(enabled);
    }

    public void setOnSearch(Consumer<String> action) {
        this.onSearch = action;
    }

    public void setOnCart(Runnable action) {
        this.onCart = action;
    }

    public void setOnProfile(Runnable action) {
        this.onProfile = action;
    }

    public void setShopName(String name) {
        shopName.setText(name);
    }

    public void setSearchVisible(boolean visible) {
        searchContainer.setVisible(visible);
        searchContainer.setManaged(visible);
    }

    public void setCartVisible(boolean visible) {
        cartButton.setVisible(visible);
        cartButton.setManaged(visible);
    }

    public void setProfileVisible(boolean visible) {
        profileButton.setVisible(visible);
        profileButton.setManaged(visible);
    }
}

