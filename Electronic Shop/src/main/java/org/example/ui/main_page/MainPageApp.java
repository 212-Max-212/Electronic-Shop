package org.example.ui.main_page;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainPageApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        var loader = new FXMLLoader(getClass().getResource("MainPage.fxml"));
        Parent rootPane = loader.load();

        var scene = new Scene(rootPane);
        stage.setMinWidth(700);
        stage.setMinHeight(600);
        stage.setTitle("Main Page");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}