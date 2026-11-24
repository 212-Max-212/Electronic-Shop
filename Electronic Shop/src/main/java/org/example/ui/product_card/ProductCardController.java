package org.example.ui.product_card;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.example.product.Product;

import java.util.Objects;
import java.util.function.Consumer;

public class ProductCardController {

    @FXML
    private Button addToCartButton;

    @FXML
    private VBox productCard;

    @FXML
    private Label productDescription;

    @FXML
    private ImageView productImage;

    @FXML
    private Label productModel;

    @FXML
    private Label productName;

    @FXML
    private Label productPrice;

    @FXML
    private Label productStock;

    private Product product;
    private Consumer<Product> onAddToCart;

    @FXML
    private void initialize() {
        addToCartButton.setOnAction(event -> {
            if (product != null && onAddToCart != null) {
                onAddToCart.accept(product);
            }
        });
    }

    public void setProduct(Product product) {
        this.product = Objects.requireNonNull(product);

        productName.setText(product.name());
        productModel.setText(product.model());
        productDescription.setText(product.description().substring(0,
                Math.min(product.description().length(),25)
        ) + "...");
        productPrice.setText(product.price() + " €");

        productStock.setText(product.stock() > 0 ? "In stock: " + product.stock() : "Out of stock");

        addToCartButton.setDisable(!product.active() || product.stock() <= 0);
    }

    public void setOnAddToCart(Consumer<Product> onAddToCart) {
        this.onAddToCart = onAddToCart;
    }
}
