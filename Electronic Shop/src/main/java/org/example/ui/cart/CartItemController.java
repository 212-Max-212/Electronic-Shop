package org.example.ui.cart;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.factory.Factory;
import org.example.product.Product;

import java.io.File;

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

        if (image != null) {
            productImage.setImage(image);
        } else {
            loadMainImage(product.id());
        }

        this.onDecrease = onDecrease;
        this.onIncrease = onIncrease;
        this.onRemove = onRemove;
    }

    private void loadMainImage(Long productId) {
        productImage.setImage(null);
        if (productId == null) return;

        Factory.INSTANCE.getImageDao().findMainByProductId(productId).ifPresent(img -> {
            File file = new File(img.path());
            if (!file.exists()) {
                file = new File("..", img.path());
            }
            if (file.exists()) {
                Image fxImage = new Image(file.toURI().toString());
                if (!fxImage.isError()) {
                    productImage.setImage(fxImage);
                }
            }
        });
    }

    @FXML
    private void decreaseQuantity() {
        if (onDecrease != null) onDecrease.run();
    }

    @FXML
    private void increaseQuantity() {
        if (onIncrease != null) onIncrease.run();
    }

    @FXML
    private void removeItem() {
        if (onRemove != null) onRemove.run();
    }
}
