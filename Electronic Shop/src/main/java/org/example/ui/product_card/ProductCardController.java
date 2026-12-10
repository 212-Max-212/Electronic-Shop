package org.example.ui.product_card;

import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lombok.Setter;
import org.example.image.imageDao;
import org.example.product.Product;

import java.io.File;
import java.util.Objects;
import java.util.function.Consumer;

public class ProductCardController {

    @FXML
    private Button addToCartButton;

    @FXML
    private VBox productCard;

    @FXML
    private StackPane productImageContainer;

    @FXML
    private ImageView productImage;

    @FXML
    private Label placeholderLabel;

    @Setter
    private imageDao imageDao;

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

        // Setting product properties
        productName.setText(product.name());
        productModel.setText(product.model());

        // Keep card descriptions short; handle a missing description safely.
        String description = Objects.toString(product.description(), "");
        productDescription.setText(
                description.substring(0, Math.min(description.length(), 25)) + (description.length() > 25 ? "..." : "")
        );

        productPrice.setText(product.price() + " €");
        productStock.setText(product.stock() > 0 ? "In stock: " + product.stock() : "Out of stock");

        addToCartButton.setDisable(!product.active() || product.stock() <= 0);

        if (imageDao != null && product.id() != null) {
            imageDao.findMainByProductId(product.id()).ifPresent(img -> {
                File file = new File(img.path());
                if (!file.exists()) {
                    file = new File("..", img.path());
                }
                System.out.println("Product " + product.id() + " -> " + file.getAbsolutePath() + " | exists: " + file.exists());

                if (file.exists()) {
                    productImage.setImage(new Image(file.toURI().toString()));
                    placeholderLabel.setVisible(false);
                }
            });
        }
    }
}
