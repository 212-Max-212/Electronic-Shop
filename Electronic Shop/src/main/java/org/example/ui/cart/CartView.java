package org.example.ui.cart;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class CartView {

    private final VBox container;
    private final Cart cart;
    private final Runnable onChange;

    public CartView(VBox container, Cart cart, Runnable onChange) {
        this.container = container;
        this.cart = cart;
        this.onChange = onChange;
    }

    public void render() {
        container.getChildren().clear();
        cart.lines().forEach(line -> container.getChildren().add(createRow(line)));
    }

    private Parent createRow(Cart.Line line) {
        try {
            var loader = new FXMLLoader(getClass().getResource("/org/example/ui/cart/CartItem.fxml"));
            Parent row = loader.load();
            CartItemController controller = loader.getController();
            Long id = line.product().id();

            controller.setData(
                    line.product(),
                    null,
                    line.quantity(),
                    () -> {
                        cart.changeQuantity(id, -1);
                        onChange.run();
                    },
                    () -> {
                        cart.changeQuantity(id, 1);
                        onChange.run();
                    },
                    () -> {
                        cart.remove(id);
                        onChange.run();
                    }
            );
            return row;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load cart item", e);
        }
    }
}