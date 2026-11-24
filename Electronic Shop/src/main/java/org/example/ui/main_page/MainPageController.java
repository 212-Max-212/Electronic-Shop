package org.example.ui.main_page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.example.product.MemoryProductDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.ui.product_card.ProductCardController;
import org.example.ui.product_card.ProductFileLoader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

    @FXML private ScrollPane productScroll;

    @FXML private TilePane productTiles;

    private final ProductDao productDao = new MemoryProductDao();

    @FXML
    private void initialize() {
        ResponsiveTile.install(productScroll, productTiles);
        try {
            new ProductFileLoader().load("/products.txt", productDao);
            productTiles.getChildren().setAll(createCards());
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private List<VBox> createCards() throws IOException {
        List<VBox> cards = new ArrayList<>();
        for (Product product : productDao.findAllAvailable()) {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/ui/product_card/ProductCard.fxml"));
            VBox card = loader.load();

            ProductCardController controller = loader.getController();
            controller.setProduct(product);

            cards.add(card);
        }
        return cards;
    }
}
