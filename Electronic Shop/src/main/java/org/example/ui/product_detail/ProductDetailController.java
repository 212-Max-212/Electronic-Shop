package org.example.ui.product_detail;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.ReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.user.UserDao;

import java.util.Objects;

public class ProductDetailController {

    @FXML
    private Button addToCartButton;

    @FXML
    private HeaderController headerController;

    @FXML
    private Label productName;

    @FXML
    private Label productModel;

    @FXML
    private Label productPrice;

    @FXML
    private Label productStock;

    @FXML
    private Label productDescription;

    @FXML
    private Label productSpecs;

    @FXML
    private VBox reviewsContainer;

    @FXML
    private HBox relatedProductsContainer;

    @FXML
    private Label noRelatedProductsLabel;

    @FXML
    private Label noReviewsLabel;

    @FXML
    private VBox reviewForm;

    @FXML
    private TextArea reviewInput;

    @FXML
    private ComboBox<Integer> reviewRating;

    @FXML
    private Label imagePlaceholder;

    @FXML
    private ImageView productImage;

    @FXML
    private Button prevImageButton;

    @FXML
    private Button nextImageButton;

    @FXML
    private StackPane imageContainer;

    private Product currentProduct;
    private AppLayoutController appLayoutController;

    private ProductImageGallery imageGallery;
    private ProductReviewsManager reviewsManager;
    private RelatedProductsManager relatedProductsManager;

    @FXML
    private void initialize() {
        productImage.fitWidthProperty().bind(imageContainer.widthProperty().subtract(40));
        productImage.fitHeightProperty().bind(imageContainer.heightProperty().subtract(40));
        imageContainer.prefHeightProperty().bind(imageContainer.widthProperty().multiply(0.9));
    }

    @FXML
    private void handleShowReviewForm() {
        reviewsManager.showForm();
    }

    @FXML
    private void handleCancelReview() {
        reviewsManager.cancelForm();
    }

    @FXML
    private void handleSubmitReview() {
        reviewsManager.submitForm();
    }

    @FXML
    private void handleAddToCart() {
        if (currentProduct != null && appLayoutController != null) {
            addToCart(currentProduct);
        }
    }

    @FXML
    private void handlePrevImage() {
        imageGallery.showPrevious();
    }

    @FXML
    private void handleNextImage() {
        imageGallery.showNext();
    }

    public void setData(
            Product product,
            ProductDao productDao,
            ReviewDao reviewDao,
            UserDao userDao,
            AppLayoutController appLayoutController
    ) {
        Objects.requireNonNull(productDao);
        Objects.requireNonNull(reviewDao);
        Objects.requireNonNull(userDao);

        this.appLayoutController = Objects.requireNonNull(appLayoutController);

        imageGallery = new ProductImageGallery(
                productImage,
                imagePlaceholder,
                prevImageButton,
                nextImageButton
        );

        reviewsManager = new ProductReviewsManager(
                reviewsContainer,
                noReviewsLabel,
                reviewForm,
                reviewInput,
                reviewRating,
                reviewDao,
                userDao,
                this::showMessage
        );

        relatedProductsManager = new RelatedProductsManager(
                relatedProductsContainer,
                noRelatedProductsLabel,
                productDao,
                this::showProduct,
                this::addToCart
        );

        headerController.configure(appLayoutController);

        showProduct(product);
    }

    private void showProduct(Product product) {
        Objects.requireNonNull(product);

        currentProduct = product;
        reviewsManager.cancelForm();

        productName.setText(product.name());
        productModel.setText(product.model());
        productPrice.setText(product.price() + " €");
        productStock.setText(product.stock() > 0 ? "In stock: " + product.stock() : "Out of stock");
        productDescription.setText(product.description());

        ProductSpecsRenderer.render(productSpecs, product.specs());

        addToCartButton.setDisable(!product.active() || product.stock() <= 0);

        reviewsManager.load(product);
        imageGallery.load(product);
        relatedProductsManager.load(product);
    }

    private void addToCart(Product product) {
        appLayoutController.addToCart(product);
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reviews");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}