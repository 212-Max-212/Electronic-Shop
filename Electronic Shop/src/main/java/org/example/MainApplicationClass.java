package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.brand.RestBrandDao;
import org.example.category.RestCategoryDao;
import org.example.factory.Factory;
import org.example.image.RestImageDao;
import org.example.orders.address.RestAddressDao;
import org.example.orders.order.RestOrderDao;
import org.example.orders.order_item.RestOrderItemDao;
import org.example.product.RestProductDao;
import org.example.rest.HttpRestClient;
import org.example.rest.RestClient;
import org.example.review.RestReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.main_page.MainPageController;
import org.example.user.RestUserDao;

public class MainApplicationClass extends Application {

    public static String serverAddress = "http://localhost:8080";

    @Override
    public void init() {
        RestClient restClient = new HttpRestClient(serverAddress);

        Factory.INSTANCE.setRestClient(restClient);

        Factory.INSTANCE.setBrandDao(new RestBrandDao(restClient));
        Factory.INSTANCE.setCategoryDao(new RestCategoryDao(restClient));
        Factory.INSTANCE.setImageDao(new RestImageDao(restClient));
        Factory.INSTANCE.setAddressDao(new RestAddressDao(restClient));
        Factory.INSTANCE.setOrderDao(new RestOrderDao(restClient));
        Factory.INSTANCE.setOrderItemDao(new RestOrderItemDao(restClient));
        Factory.INSTANCE.setProductDao(new RestProductDao(restClient));
        Factory.INSTANCE.setReviewDao(new RestReviewDao(restClient));
        Factory.INSTANCE.setUserDao(new RestUserDao(restClient));
    }

    @Override
    public void start(Stage stage) {
        try {
            showMainWindow(stage);
        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("E-Shop");
            alert.setHeaderText("Could not start the application");
            alert.setContentText("Check that the server is running at " + serverAddress);
            alert.showAndWait();

            Platform.exit();
        }
    }

    public void showMainWindow(Stage stage) throws Exception {
        var layoutLoader = new FXMLLoader(getClass().getResource("/org/example/ui/app/AppLayout.fxml"));
        Parent root = layoutLoader.load();

        AppLayoutController layoutController = layoutLoader.getController();
        var pageLoader = new FXMLLoader(getClass().getResource("/org/example/ui/main_page/MainPage.fxml"));

        Parent mainPage = pageLoader.load();
        MainPageController mainController = pageLoader.getController();

        // Connect header to global cart overlay.
        mainController.setAppLayoutController(layoutController);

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
