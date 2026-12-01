package org.example.ui.review;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ReplyCardController {

    @FXML
    private Label username;

    @FXML
    private Label replyText;

    @FXML
    private Label publishedAt;

    // Populate the labels of a single reply card.
    public void setData(String username, String text, LocalDate publishedAt) {
        this.username.setText(username);
        this.replyText.setText(text);
        this.publishedAt.setText(
                publishedAt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        );
    }
}
