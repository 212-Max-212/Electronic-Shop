package org.example.ui.product_detail;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.factory.Factory;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.Review;
import org.example.review.ReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.ui.review.ReviewCardController;
import org.example.user.UserDao;

import java.io.IOException;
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
    private Label imagePlaceholder;

    @FXML
    private ImageView productImage;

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
                controller.setData(review, userDao, replies);

                reviewsContainer.getChildren().add(card);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleAddToCart() {
        if (currentProduct != null && appLayoutController != null)
            addToCart(currentProduct);
    }

    private void addToCart(Product product) {
        appLayoutController.addToCart(product);
    }
}
