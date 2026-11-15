package org.example.ui;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import org.example.product.Product;
import org.example.product.ProductDao;

public class SearchController {

    @FXML
    private TableColumn<?, ?> productNameCol;

    @FXML
    private TableColumn<?, ?> productPriceCol;

    @FXML
    private TableColumn<?, ?> productStockCol;

    @FXML
    private Button searchButton;

    @FXML
    private TextField searchTextField;

    private final ProductDao productDao = DaoFactory.FACTORY.getProductDao();
    private final ObservableList<Product> items = FXCollections.observableArrayList();


    @FXML
    void searchButtonOnAction(ActionEvent event) {

    }

    @FXML
    void searchTextFieldOnAction(ActionEvent event) {

    }

}