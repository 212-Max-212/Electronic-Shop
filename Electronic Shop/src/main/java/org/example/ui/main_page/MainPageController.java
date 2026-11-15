package org.example.ui.main_page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.example.product.MemoryProductDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.ui.product_card.ProductCardController;
import org.example.ui.product_card.ProductFileLoader;

import java.io.IOException;

public class MainPageController {
    @FXML
    private HBox Header;

    @FXML
    private Button cart;

    @FXML
    private Label categories;

    @FXML
    private VBox categoryList;

    @FXML
    private ComboBox<?> filterComboBox;

    @FXML
    private TilePane productContainerTilePane;

    @FXML
    private Label products;

    @FXML
    private Button profile;

    @FXML
    private Button searchButton;

    @FXML
    private TextField searchField;

    @FXML
    private Label shopName;

    @FXML
    private ComboBox<?> sortComboBox;

    @FXML
    private Region spacer;

    @FXML
    private HBox toolbar;

    private final ProductDao productDao = new MemoryProductDao();

    @FXML
    private void initialize() {
        System.out.println("MainPageController initialized");

        try {
            new ProductFileLoader().load("/products.txt", productDao);

            System.out.println("Products loaded: " + productDao.findAll().size());

            loadProducts();

            System.out.println("Cards added: " + productContainerTilePane.getChildren().size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadProducts() throws IOException {
        for (Product product : productDao.findAllAvailable()) {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/org/example/ui/product_card/ProductCard.fxml"
                    )
            );

            VBox card = loader.load();

            ProductCardController controller = loader.getController();
            controller.setProduct(product);

            productContainerTilePane.getChildren().add(card);
        }
    }
}
