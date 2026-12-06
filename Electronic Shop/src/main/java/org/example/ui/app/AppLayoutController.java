package org.example.ui.app;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

import java.util.ArrayDeque;
import java.util.Deque;

public class AppLayoutController {

    @FXML
    private StackPane pageContainer;

    @FXML
    private StackPane cartOverlay;

    private final Deque<Parent> pageHistory = new ArrayDeque<>();

    // Set the first page when the application starts.
    public void setInitialPage(Parent page) {
        pageHistory.clear();
        pageContainer.getChildren().setAll(page);
    }

    // Open a new page and remember the current one.
    public void navigateTo(Parent page) {
        if (page == null || page == pageContainer) throw new IllegalArgumentException("Invalid page");

        Parent currentPage = (Parent) pageContainer.getChildren().getFirst();

        if (currentPage == page) return;

        pageHistory.push(currentPage);
        pageContainer.getChildren().setAll(page);
    }


    // Return to the previous page.
    public void goBack() {
        if (pageHistory.isEmpty()) return;

        Parent previousPage = pageHistory.pop();

        if (previousPage == pageContainer)
            throw new IllegalStateException("pageContainer cannot be stored in page history");

        pageContainer.getChildren().setAll(previousPage);
    }

    // Show the cart overlay.
    public void openCart() {
        cartOverlay.setManaged(true);
        cartOverlay.setVisible(true);
    }

    // Hide the cart overlay.
    @FXML
    private void closeCart() {
        cartOverlay.setVisible(false);
        cartOverlay.setManaged(false);
    }

    // Prevent clicks inside the cart from closing it.
    @FXML
    private void consumeClick(MouseEvent event) {
        event.consume();
    }

    public void setupEscapeKey(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE && cartOverlay.isVisible()) {
                closeCart();
                event.consume();
            }
        });
    }
}
