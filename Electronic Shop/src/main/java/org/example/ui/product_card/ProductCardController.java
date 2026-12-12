package org.example.ui.product_card;

import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import lombok.Setter;
import org.example.MainApplicationClass;
import org.example.image.ImageDao;
import org.example.product.Product;

import java.util.Objects;
import java.util.function.Consumer;

public class ProductCardController {

    @FXML
    private Button addToCartButton;

    @FXML
    private StackPane productImageContainer;

    @FXML
    private ImageView productImage;

    @FXML
    private Label placeholderLabel;

    @Setter
    private ImageDao imageDao;

    @FXML
    private Label productDescription;

    @FXML
    private Label productModel;

    @FXML
    private Label productName;

    @FXML
    private Label productPrice;

    @FXML
    private Label productStock;

    @Setter
    private Consumer<Product> onAddToCart;

    @Setter
    private Consumer<Product> onOpenProduct;

    private Product product;

    // Connect UI actions to callbacks supplied by the code that creates this card.
    @FXML
    private void initialize() {
        addToCartButton.setOnAction(event -> {
            if (product != null && onAddToCart != null)
                onAddToCart.accept(product);
        });

        productImageContainer.setCursor(Cursor.HAND);

        productImageContainer.setOnMouseClicked(event -> {
            if (product != null && onOpenProduct != null)
                onOpenProduct.accept(product);
        });
    }

    public void setProduct(Product product) {
        this.product = Objects.requireNonNull(product);

        productName.setText(product.name());
        productModel.setText(product.model());

        String description = Objects.toString(product.description(), "");
        productDescription.setText(
                description.substring(0, Math.min(description.length(), 25)) + (description.length() > 25 ? "..." : "")
        );

        productPrice.setText(product.price() + " €");
        productStock.setText(product.stock() > 0 ? "In stock: " + product.stock() : "Out of stock");

        addToCartButton.setDisable(!product.active() || product.stock() <= 0);

        // Reset image and show placeholder.
        productImage.setImage(null);
        showPlaceholder(true);

        if (imageDao == null || product.id() == null) return;

        imageDao.findMainByProductId(product.id()).ifPresent(img -> {
            String imageUrl = MainApplicationClass.serverAddress
                    + "/products/" + product.id() + "/images/" + img.sortOrder() + "/file";

            Image image = new Image(imageUrl, true);
            productImage.setImage(image);

            image.progressProperty().addListener((obs, oldValue, progress) -> {
                if (progress.doubleValue() >= 1.0 && !image.isError())
                    showPlaceholder(false);
            });

            image.errorProperty().addListener((obs, oldValue, hasError) -> {
                if (hasError)
                    showPlaceholder(true);
            });

            // Handle an image that finished loading before listeners were attached.
            if (image.getProgress() >= 1.0 && !image.isError())
                showPlaceholder(false);
            if (image.isError())
                showPlaceholder(true);
        });
    }

    private void showPlaceholder(boolean visible) {
        placeholderLabel.setVisible(visible);
        placeholderLabel.setManaged(visible);
    }
}
