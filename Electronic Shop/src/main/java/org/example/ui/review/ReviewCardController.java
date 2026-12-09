package org.example.ui.review;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import org.example.review.Review;
import org.example.user.User;
import org.example.user.UserDao;

import java.io.IOException;
import java.util.function.Predicate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReviewCardController {

    @FXML
    private Label username;

    @FXML
    private Label rating;

    @FXML
    private Label reviewText;

    @FXML
    private Button replyButton;

    @FXML
    private Label publishedAt;

    @FXML
    private Button showRepliesButton;

    @FXML
    private VBox replyForm;

    @FXML
    private TextArea replyInput;

    private Predicate<String> onReply;

    @FXML
    private VBox repliesContainer;

    // Fill the review card and create its reply cards from the corresponding FXML layout.
    public void setData(Review review, UserDao userDao, List<Review> replies, Predicate<String> onReply) {
        this.onReply = onReply;

        User user = userDao.findById(review.userId());

        username.setText(user.firstName() + " " + user.lastName());
        rating.setText(review.rating() == null ? "" : "★".repeat(review.rating()));
        reviewText.setText(review.text());

        publishedAt.setText(review.publishedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));

        for (Review reply : replies) {
            var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_detail/ReplyCard.fxml"));
            try {
                VBox replyCard = loader.load();

                ReplyCardController controller = loader.getController();
                User replyUser = userDao.findById(reply.userId());

                controller.setData(
                        replyUser.firstName() + " " + replyUser.lastName(),
                        reply.text(),
                        reply.publishedAt()
                );

                repliesContainer.getChildren().add(replyCard);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        if (!replies.isEmpty()) {
            showRepliesButton.setText("Look at " + replies.size() + " replies");
            showRepliesButton.setVisible(true);
            showRepliesButton.setManaged(true);

            showRepliesButton.setOnAction(event -> {
                boolean show = !repliesContainer.isVisible();

                repliesContainer.setVisible(show);
                repliesContainer.setManaged(show);

                showRepliesButton.setText(show ? "Hide answers" : "Look at " + replies.size() + " replies");
            });
        }
    }

    @FXML
    private void handleShowReplyForm() {
        replyForm.setVisible(true);
        replyForm.setManaged(true);
        replyInput.requestFocus();
    }

    @FXML
    private void handleCancelReply() {
        replyInput.clear();
        replyForm.setVisible(false);
        replyForm.setManaged(false);
    }

    @FXML
    private void handleSendReply() {
        String text = replyInput.getText().trim();

        if (text.isEmpty()) {
            return;
        }

        if (onReply != null && onReply.test(text)) {
            replyInput.clear();
            replyForm.setVisible(false);
            replyForm.setManaged(false);
        }
    }
}
