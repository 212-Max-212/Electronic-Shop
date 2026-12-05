package org.example.ui.main_page;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.example.category.PostgresCategoryDao;
import org.example.SpringConfig;
import org.example.factory.Factory;
import org.example.product.PostgresProductDao;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class MainPageApp extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        springContext = new SpringApplicationBuilder(SpringConfig.class)
                .web(WebApplicationType.NONE)
                .run();
        Factory.INSTANCE.setCategoryDao(springContext.getBean(PostgresCategoryDao.class));
        Factory.INSTANCE.setProductDao(springContext.getBean(PostgresProductDao.class));
    }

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

    @Override
    public void stop() {
        if (springContext != null) springContext.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
