package org.example.ui.app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lombok.Setter;
import org.example.factory.Factory;
import org.example.orders.order.Order;
import org.example.product.Product;
import org.example.ui.cart.Cart;
import org.example.ui.cart.CartView;
import org.example.ui.checkout.CheckoutClient;
import org.example.ui.checkout.CheckoutController;
import org.example.ui.profile.AuthPageNavigator;

import java.io.IOException;
import java.util.function.Consumer;

public class AppLayoutController {

    @FXML
    private StackPane pageContainer;

    @FXML
    private StackPane cartOverlay;

    @FXML
    private VBox cartItemsContainer;

    @FXML
    private Label cartTotalLabel;

    @FXML
    private Label emptyCartLabel;

    @FXML
    private HBox cartFooter;

    @Setter
    private Runnable productsChangedHandler;

    @Setter
    private Consumer<String> mainPageSearchHandler;

    private final Cart cart = new Cart();
    private final CheckoutClient checkoutClient = new CheckoutClient();

    private PageNavigator navigator;
    private CartView cartView;

    @FXML
    private void initialize() {
        navigator = new PageNavigator(pageContainer);
        cartView = new CartView(cartItemsContainer, cart, this::renderCart);
    }

    // Navigation
    public void setInitialPage(Parent page) {
        navigator.setInitialPage(page);
    }

    public void navigateTo(Parent page) {
        navigator.navigateTo(page);
    }

    public void goBack() {
        navigator.goBack();
    }

    public void searchFromAnywhere(String query) {
        if (navigator.goHome() && mainPageSearchHandler != null)
            mainPageSearchHandler.accept(query);
    }

    public void openProfile() {
        AuthPageNavigator.openProfile(this);
    }

    // Cart
    public void addToCart(Product product) {
        cart.add(product);
        renderCart();
    }

    public void openCart() {
        renderCart();

        cartOverlay.setManaged(true);
        cartOverlay.setVisible(true);
    }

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

    private void renderCart() {
        cartView.render();

        boolean empty = cart.isEmpty();

        emptyCartLabel.setVisible(empty);
        emptyCartLabel.setManaged(empty);

        cartFooter.setVisible(!empty);
        cartFooter.setManaged(!empty);

        cartTotalLabel.setText("Total: " + String.format("%.2f", cart.total()) + " €");
    }

    // Checkout
    @FXML
    private void checkout() {
        if (cart.isEmpty()) return;

        if (!Factory.INSTANCE.getUserSession().isLoggedIn()) {
            closeCart();
            openProfile();
            return;
        }

        openCheckout();
    }

    private void openCheckout() {
        try {
            var loader = new FXMLLoader(getClass().getResource("/org/example/ui/checkout/Checkout.fxml"));
            Parent page = loader.load();

            CheckoutController controller = loader.getController();
            controller.setData(this, Factory.INSTANCE.getAddressDao(), Factory.INSTANCE.getUserSession());

            closeCart();
            navigateTo(page);
        } catch (IOException e) {
            throw new RuntimeException("Failed to open checkout page", e);
        }
    }

    public void notifyProductsChanged() {
        if (productsChangedHandler != null)
            productsChangedHandler.run();
    }

    public Order completeCheckout(Long addressId) {
        Order order = checkoutClient.placeOrder(addressId, cart.quantities());

        // Clear cart only after successful order creation.
        cart.clear();
        renderCart();
        closeCart();

        if (productsChangedHandler != null) productsChangedHandler.run();

        return order;
    }

    // Keyboard
    public void setupEscapeKey(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE && cartOverlay.isVisible()) {
                closeCart();
                event.consume();
            }
        });
    }
}