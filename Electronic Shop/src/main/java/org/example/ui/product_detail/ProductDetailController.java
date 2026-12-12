package org.example.ui.product_detail;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.MainApplicationClass;
import org.example.factory.Factory;
import org.example.image.Image;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.Review;
import org.example.review.ReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.ui.review.ReviewCardController;
import org.example.user.User;
import org.example.user.UserDao;
import org.example.user.UserSession;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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

    private final List<javafx.scene.image.Image> productImages = new ArrayList<>();
    @FXML
    private StackPane imageContainer;

    @FXML
    private void initialize() {
        productImage.fitWidthProperty().bind(imageContainer.widthProperty().subtract(40));
        productImage.fitHeightProperty().bind(imageContainer.heightProperty().subtract(40));

        imageContainer.prefHeightProperty().bind(imageContainer.widthProperty().multiply(0.9));
    }

    private final List<Image> productImages = new ArrayList<>();
    private int currentImageIndex = 0;

    private ProductDao productDao;
    private ReviewDao reviewDao;
    private UserDao userDao;

    private Product currentProduct;

    private AppLayoutController appLayoutController;

    // Receive the selected product, shared DAOs and the page to return to.
    public void setData(Product product, ProductDao productDao, ReviewDao reviewDao, UserDao userDao, AppLayoutController appLayoutController) {
        this.productDao = Objects.requireNonNull(productDao);
        this.reviewDao = Objects.requireNonNull(reviewDao);
        this.userDao = Objects.requireNonNull(userDao);

        reviewRating.getItems().setAll(1, 2, 3, 4, 5);
        this.appLayoutController = Objects.requireNonNull(appLayoutController);

        headerController.configure(appLayoutController);

        showProduct(product);
    }

    // Refresh all product details and dependent sections when a product is selected.
    private void showProduct(Product product) {
        Objects.requireNonNull(product);

        this.currentProduct = product;

        productName.setText(product.name());
        productModel.setText(product.model());
        productPrice.setText(product.price() + " €");

        productStock.setText(product.stock() > 0 ? "In stock: " + product.stock() : "Out of stock");

        productDescription.setText(product.description());

        productSpecs.setText(product.specs() == null || product.specs().isBlank()
                ? "No specifications available" : product.specs().replace(";", "\n")
        );

        addToCartButton.setDisable(!product.active() || product.stock() <= 0);
        loadReviews(product);
        loadImages(product);
        loadRelatedProducts(product);
    }

    // Display other available products from the same category.
    private void loadRelatedProducts(Product product) {
        relatedProductsContainer.getChildren().clear();

        List<Product> relatedProducts = productDao
                .findByCategory(product.categoryId())
                .stream()
                .filter(p -> !Objects.equals(p.id(), product.id()))
                .filter(Product::active)
                .filter(p -> p.stock() > 0)
                .toList();

        boolean isEmpty = relatedProducts.isEmpty();

        noRelatedProductsLabel.setVisible(isEmpty);
        noRelatedProductsLabel.setManaged(isEmpty);

        for (Product relatedProduct : relatedProducts) {
            try {
                VBox card = Factory.INSTANCE.createProductCard(relatedProduct, this::showProduct, this::addToCart);
                relatedProductsContainer.getChildren().add(card);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Build review cards and attach each top-level review's direct replies.
    private void loadReviews(Product product) {
        reviewsContainer.getChildren().clear();

        List<Review> reviews = reviewDao.findByProductId(product.id());

        List<Review> mainReviews = reviews
                .stream()
                .filter(review -> review.parentId() == null)
                .toList();

        boolean isEmpty = mainReviews.isEmpty();

        noReviewsLabel.setVisible(isEmpty);
        noReviewsLabel.setManaged(isEmpty);

        for (Review review : mainReviews) {
            List<Review> replies = reviews
                    .stream()
                    .filter(r -> Objects.equals(r.parentId(), review.id()))
                    .toList();

            try {
                var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_detail/ReviewCard.fxml"));
                VBox card = loader.load();

                ReviewCardController controller = loader.getController();
                controller.setData(review, userDao, replies, text -> createReply(review, text));

                reviewsContainer.getChildren().add(card);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleShowReviewForm() {
        UserSession session = Factory.INSTANCE.getUserSession();
        User user = session.getCurrentUser();

        if (user == null || !user.active()) {
            showMessage("You must be logged in to write a review.");
            return;
        }

        reviewForm.setVisible(true);
        reviewForm.setManaged(true);

        reviewInput.requestFocus();
    }

    @FXML
    private void handleCancelReview() {
        reviewInput.clear();
        reviewRating.setValue(null);

        reviewForm.setVisible(false);
        reviewForm.setManaged(false);
    }

    @FXML
    private void handleSubmitReview() {
        String text = reviewInput.getText().trim();
        Integer rating = reviewRating.getValue();

        if (text.isEmpty()) {
            showMessage("Please enter your review.");
            return;
        }

        if (rating == null || rating < 1 || rating > 5) {
            showMessage("Please select a rating from 1 to 5.");
            return;
        }

        if (createReview(text, rating)) {
            reviewInput.clear();
            reviewRating.setValue(null);

            reviewForm.setVisible(false);
            reviewForm.setManaged(false);
        }
    }

    private boolean createReview(String text, Integer rating) {
        UserSession session = Factory.INSTANCE.getUserSession();
        User user = session.getCurrentUser();

        if (user == null || !user.active()) {
            showMessage("You must be logged in to write a review.");
            return false;
        }

        try {
            Review review = new Review(
                    null,
                    currentProduct.id(),
                    user.id(),
                    null,
                    text,
                    rating,
                    LocalDate.now()
            );

            reviewDao.create(review);
            loadReviews(currentProduct);

            return true;
        } catch (RuntimeException e) {
            showMessage("Could not save your review.");
            return false;
        }
    }

    private boolean createReply(Review parentReview, String text) {
        UserSession session = Factory.INSTANCE.getUserSession();
        User user = session.getCurrentUser();

        if (user == null || !user.active()) {
            showMessage("You must be logged in to reply.");
            return false;
        }

        try {
            Review reply = new Review(
                    null,
                    parentReview.productId(),
                    user.id(),
                    parentReview.id(),
                    text,
                    null,
                    LocalDate.now()
            );

            reviewDao.create(reply);
            loadReviews(currentProduct);

            return true;
        } catch (RuntimeException e) {
            showMessage("Could not save your reply.");
            return false;
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reviews");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddToCart() {
        if (currentProduct != null && appLayoutController != null)
            addToCart(currentProduct);
    }

    private void addToCart(Product product) {
        appLayoutController.addToCart(product);
    }


    private void loadImages(Product product) {
        productImages.clear();
        currentImageIndex = 0;
        productImage.setImage(null);

        List<Image> images = Factory.INSTANCE.getImageDao().findByProductId(product.id());

        for (Image img : images) {
            String imageUrl = MainApplicationClass.serverAddress
                    + "/products/" + product.id() + "/images/" + img.sortOrder() + "/file";

            var fxImage = new javafx.scene.image.Image(imageUrl, true);

            productImages.add(fxImage);

            fxImage.errorProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue) {
                    productImages.remove(fxImage);

                    if (currentImageIndex >= productImages.size())
                        currentImageIndex = Math.max(0, productImages.size() - 1);

                    updateImageView();
                }
            });
        }

        updateImageView();
    }

    private void updateImageView() {
        if (productImages.isEmpty()) {
            productImage.setImage(null);
            imagePlaceholder.setVisible(true);
            prevImageButton.setVisible(false);
            nextImageButton.setVisible(false);
            return;
        }

        productImage.setImage(productImages.get(currentImageIndex));
        imagePlaceholder.setVisible(false);

        boolean hasMultiple = productImages.size() > 1;
        prevImageButton.setVisible(hasMultiple);
        nextImageButton.setVisible(hasMultiple);
    }

    @FXML
    private void handlePrevImage() {
        if (productImages.isEmpty()) return;
        currentImageIndex = (currentImageIndex - 1 + productImages.size()) % productImages.size();
        updateImageView();
    }

    @FXML
    private void handleNextImage() {
        if (productImages.isEmpty()) return;
        currentImageIndex = (currentImageIndex + 1) % productImages.size();
        updateImageView();
    }
}
