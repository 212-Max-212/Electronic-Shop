package org.example.ui.product_detail;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import org.example.factory.Factory;
import org.example.product.Product;
import org.example.review.Review;
import org.example.review.ReviewDao;
import org.example.ui.review.ReviewCardController;
import org.example.user.User;
import org.example.user.UserDao;
import org.example.user.UserSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class ProductReviewsManager {

    private final VBox reviewsContainer;
    private final Label noReviewsLabel;
    private final VBox reviewForm;
    private final TextArea reviewInput;
    private final ComboBox<Integer> reviewRating;

    private final ReviewDao reviewDao;
    private final UserDao userDao;
    private final Consumer<String> messageHandler;

    private Product currentProduct;

    public ProductReviewsManager(
            VBox reviewsContainer,
            Label noReviewsLabel,
            VBox reviewForm,
            TextArea reviewInput,
            ComboBox<Integer> reviewRating,
            ReviewDao reviewDao,
            UserDao userDao,
            Consumer<String> messageHandler
    ) {
        this.reviewsContainer = reviewsContainer;
        this.noReviewsLabel = noReviewsLabel;
        this.reviewForm = reviewForm;
        this.reviewInput = reviewInput;
        this.reviewRating = reviewRating;
        this.reviewDao = reviewDao;
        this.userDao = userDao;
        this.messageHandler = messageHandler;

        reviewRating.getItems().setAll(1, 2, 3, 4, 5);
    }

    public void load(Product product) {
        currentProduct = product;
        reviewsContainer.getChildren().clear();

        List<Review> reviews = reviewDao.findByProductId(product.id());

        List<Review> mainReviews = reviews.stream()
                .filter(review -> review.parentId() == null)
                .toList();

        boolean isEmpty = mainReviews.isEmpty();

        noReviewsLabel.setVisible(isEmpty);
        noReviewsLabel.setManaged(isEmpty);

        for (Review review : mainReviews) {
            List<Review> replies = reviews.stream()
                    .filter(r -> Objects.equals(r.parentId(), review.id()))
                    .toList();

            try {
                var loader = new FXMLLoader(
                        getClass().getResource("/org/example/ui/product_detail/ReviewCard.fxml")
                );

                VBox card = loader.load();

                ReviewCardController controller = loader.getController();
                controller.setData(review, userDao, replies, text -> createReply(review, text));

                reviewsContainer.getChildren().add(card);
            } catch (IOException e) {
                throw new RuntimeException("Error with loading reviews", e);
            }
        }
    }

    public void showForm() {
        User user = getCurrentUser();

        if (user == null || !user.active()) {
            messageHandler.accept("You must be logged in to write a review.");
            return;
        }

        reviewForm.setVisible(true);
        reviewForm.setManaged(true);
        reviewInput.requestFocus();
    }

    public void cancelForm() {
        reviewInput.clear();
        reviewRating.setValue(null);
        reviewForm.setVisible(false);
        reviewForm.setManaged(false);
    }

    public void submitForm() {
        String text = reviewInput.getText().trim();
        Integer rating = reviewRating.getValue();

        if (text.isEmpty()) {
            messageHandler.accept("Please enter your review.");
            return;
        }

        if (rating == null || rating < 1 || rating > 5) {
            messageHandler.accept("Please select a rating from 1 to 5.");
            return;
        }

        if (createReview(text, rating)) {
            cancelForm();
        }
    }

    private boolean createReview(String text, Integer rating) {
        User user = getCurrentUser();

        if (user == null || !user.active()) {
            messageHandler.accept("You must be logged in to write a review.");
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
            load(currentProduct);

            return true;
        } catch (RuntimeException e) {
            messageHandler.accept("Could not save your review.");
            return false;
        }
    }

    private boolean createReply(Review parentReview, String text) {
        User user = getCurrentUser();

        if (user == null || !user.active()) {
            messageHandler.accept("You must be logged in to reply.");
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
            load(currentProduct);

            return true;
        } catch (RuntimeException e) {
            messageHandler.accept("Could not save your reply.");
            return false;
        }
    }

    private User getCurrentUser() {
        UserSession session = Factory.INSTANCE.getUserSession();
        return session.getCurrentUser();
    }
}