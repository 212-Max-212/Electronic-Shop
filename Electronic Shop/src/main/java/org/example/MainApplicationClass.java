package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.example.image.PostgresImageDao;
import org.example.brand.PostgresBrandDao;
import org.example.brand.RestBrandDao;
import org.example.category.PostgresCategoryDao;
import org.example.factory.Factory;
import org.example.orders.address.PostgresAddressDao;
import org.example.orders.order.PostgresOrderDao;
import org.example.orders.order_item.PostgresOrderItemDao;
import org.example.product.PostgresProductDao;
import org.example.rest.HttpRestClient;
import org.example.rest.RestClient;
import org.example.review.PostgresReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.main_page.MainPageController;
import org.example.user.PostgresUserDao;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class MainApplicationClass extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        RestClient restClient = new HttpRestClient("http://localhost:8080");

        springContext = new SpringApplicationBuilder(SpringConfig.class)
                .web(WebApplicationType.NONE)
                .run();

        Factory.INSTANCE.setImageDao(springContext.getBean(PostgresImageDao.class));
        Factory.INSTANCE.setCategoryDao(springContext.getBean(PostgresCategoryDao.class));
        Factory.INSTANCE.setProductDao(springContext.getBean(PostgresProductDao.class));
        Factory.INSTANCE.setBrandDao(new RestBrandDao(restClient));
        Factory.INSTANCE.setUserDao(springContext.getBean(PostgresUserDao.class));
        Factory.INSTANCE.setReviewDao(springContext.getBean(PostgresReviewDao.class));
        Factory.INSTANCE.setOrderDao(springContext.getBean(PostgresOrderDao.class));
        Factory.INSTANCE.setOrderItemDao(springContext.getBean(PostgresOrderItemDao.class));
        Factory.INSTANCE.setAddressDao(springContext.getBean(PostgresAddressDao.class));
    }

    @Override
    public void start(Stage stage) throws Exception {
        var layoutLoader = new FXMLLoader(getClass().getResource("/org/example/ui/app/AppLayout.fxml"));
        Parent root = layoutLoader.load();

        AppLayoutController layoutController = layoutLoader.getController();
        var pageLoader = new FXMLLoader(getClass().getResource("/org/example/ui/main_page/MainPage.fxml"));

        Parent mainPage = pageLoader.load();
        MainPageController mainController = pageLoader.getController();

        // Connect header to global cart overlay.
        mainController.setAppLayoutController(layoutController);
        mainController.setOnCartOpen(layoutController::openCart);

        layoutController.setInitialPage(mainPage);

        Scene scene = new Scene(root);
        layoutController.setupEscapeKey(scene);

        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setTitle("E-Shop");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
