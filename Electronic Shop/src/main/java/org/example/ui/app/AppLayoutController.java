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
import org.example.orders.OrderService;
import org.example.orders.order.Order;
import org.example.product.Product;
import org.example.ui.cart.CartItemController;
import org.example.ui.checkout.CheckoutController;
import org.example.ui.profile.AuthPageNavigator;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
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
    private Consumer<String> mainPageSearchHandler;

    private Parent mainPage;

    private final Map<Long, CartItem> cartItems = new LinkedHashMap<>();

    private final Deque<Parent> pageHistory = new ArrayDeque<>();

    private static class CartItem {
        private final Product product;
        private int quantity;

        public CartItem(Product product) {
            this.product = product;
            this.quantity = 1;
        }
    }

    // Set the first page when the application starts.
    public void setInitialPage(Parent page) {
        this.mainPage = page;
        pageContainer.getChildren().setAll(page);
    }

    // Open a new page and remember the current one.
    public void navigateTo(Parent page) {
        if (page == null || page == pageContainer)
            throw new IllegalArgumentException("Invalid page");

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

    public void addToCart(Product product) {
        if (product == null || !product.active() || product.stock() <= 0) return;

        CartItem item = cartItems.get(product.id());

        if (item == null) cartItems.put(product.id(), new CartItem(product));
        else if (item.quantity < product.stock()) item.quantity++;

        renderCart();
    }

    private void changeQuantity(Long productId, int change) {
        CartItem item = cartItems.get(productId);
        if (item == null) return;

        int newQuantity = item.quantity + change;

        if (newQuantity <= 0) cartItems.remove(productId);
        else if (newQuantity <= item.product.stock()) item.quantity = newQuantity;

        renderCart();
    }

    private void removeFromCart(Long productId) {
        cartItems.remove(productId);
        renderCart();
    }

    private void renderCart() {
        cartItemsContainer.getChildren().clear();

        boolean isEmpty = cartItems.isEmpty();

        emptyCartLabel.setVisible(isEmpty);
        emptyCartLabel.setManaged(isEmpty);

        cartFooter.setVisible(!isEmpty);
        cartFooter.setManaged(!isEmpty);

        if (isEmpty) {
            cartTotalLabel.setText("Total: 0.00 €");
            return;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, CartItem> entry : cartItems.entrySet()) {
            CartItem item = entry.getValue();
            Product product = item.product;

            BigDecimal price = new BigDecimal(String.valueOf(product.price()));
            total = total.add(price.multiply(BigDecimal.valueOf(item.quantity)));

            try {
                var loader = new FXMLLoader(getClass().getResource("/org/example/ui/cart/CartItem.fxml"));

                Parent row = loader.load();
                CartItemController controller = loader.getController();

                controller.setData(
                        product,
                        null,
                        item.quantity,
                        () -> changeQuantity(product.id(), -1),
                        () -> changeQuantity(product.id(), 1),
                        () -> removeFromCart(product.id())
                );

                cartItemsContainer.getChildren().add(row);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load cart item", e);
            }
        }
        cartTotalLabel.setText("Total: " + String.format("%.2f", total) + " €");
    }

    public void searchFromAnywhere(String query) {
        if (mainPage == null) return;

        pageHistory.clear();
        pageContainer.getChildren().setAll(mainPage);

        if (mainPageSearchHandler != null)
            mainPageSearchHandler.accept(query);
    }

    public void openProfile() {
        AuthPageNavigator.openProfile(this);
    }


    private void openCheckout() {
        try {
            var loader = new FXMLLoader(getClass().getResource("/org/example/ui/checkout/Checkout.fxml"));
            Parent page = loader.load();

            OrderService orderService = new OrderService(
                    Factory.INSTANCE.getProductDao(),
                    Factory.INSTANCE.getAddressDao(),
                    Factory.INSTANCE.getOrderDao(),
                    Factory.INSTANCE.getOrderItemDao(),
                    Factory.INSTANCE.getUserSession()
            );

            CheckoutController controller = loader.getController();

            controller.setData(
                    this,
                    Factory.INSTANCE.getAddressDao(),
                    orderService,
                    Factory.INSTANCE.getUserSession()
            );

            closeCart();
            navigateTo(page);
        } catch (IOException e) {
            throw new RuntimeException("Failed to open checkout page", e);
        }
    }

    @FXML
    private void checkout() {
        if (cartItems.isEmpty()) return;

        if (!Factory.INSTANCE.getUserSession().isLoggedIn()) {
            closeCart();
            openProfile();
            return;
        }

        openCheckout();
    }


    public Order completeCheckout(Long addressId, OrderService orderService) {
        Map<Long, Integer> quantities = new LinkedHashMap<>();

        cartItems.forEach((productId, item) -> quantities.put(productId, item.quantity));
        Order order = orderService.placeOrder(addressId, quantities);

        // Clear cart only after successful order creation.
        cartItems.clear();
        renderCart();
        closeCart();

        return order;
    }

    // Show the cart overlay.
    public void openCart() {
        renderCart();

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
