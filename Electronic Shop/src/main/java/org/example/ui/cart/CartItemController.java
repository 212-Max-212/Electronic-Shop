package org.example.ui.cart;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import org.example.product.Product;

public class CartItemController {

    @FXML
    private ImageView productImage;

    @FXML
    private Label nameLabel;

    @FXML
    private Label priceLabel;

    @FXML
    private Label quantityLabel;

    private Runnable onDecrease;
    private Runnable onIncrease;
    private Runnable onRemove;

    public void setData(Product product, Image image, int quantity, Runnable onDecrease, Runnable onIncrease, Runnable onRemove) {
        nameLabel.setText(product.name());
        priceLabel.setText(product.price() + " €");
        quantityLabel.setText(String.valueOf(quantity));

        productImage.setImage(image);

        this.onDecrease = onDecrease;
        this.onIncrease = onIncrease;
        this.onRemove = onRemove;
    }

    @FXML
    private void decreaseQuantity() {
        if (onDecrease != null) {
            onDecrease.run();
        }
    }

    @FXML
    private void increaseQuantity() {
        if (onIncrease != null) {
            onIncrease.run();
        }
    }

    @FXML
    private void removeItem() {
        if (onRemove != null) {
            onRemove.run();
        }
    }
}
