package org.example.ui.app;

import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.util.ArrayDeque;
import java.util.Deque;

public class PageNavigator {

    private final StackPane container;
    private final Deque<Parent> history = new ArrayDeque<>();
    private Parent mainPage;

    public PageNavigator(StackPane container) {
        this.container = container;
    }

    public void setInitialPage(Parent page) {
        mainPage = page;
        container.getChildren().setAll(page);
    }

    public void navigateTo(Parent page) {
        if (page == null || page == container)
            throw new IllegalArgumentException("Invalid page");

        Parent current = (Parent) container.getChildren().getFirst();
        if (current == page) return;

        history.push(current);
        container.getChildren().setAll(page);
    }

    public void goBack() {
        if (!history.isEmpty())
            container.getChildren().setAll(history.pop());
    }

    public boolean goHome() {
        if (mainPage == null) return false;

        history.clear();
        container.getChildren().setAll(mainPage);
        return true;
    }
}