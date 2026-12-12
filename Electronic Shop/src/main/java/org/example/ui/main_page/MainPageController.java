package org.example.ui.main_page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.example.brand.BrandDao;
import org.example.category.CategoryDao;
import org.example.factory.Factory;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.ReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.ui.product_detail.ProductDetailController;
import org.example.user.UserDao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainPageController {

    @FXML
    private VBox categoryList;

    @FXML
    private ComboBox<?> filterComboBox;

    @FXML
    private HeaderController headerController;

    @FXML
    private ComboBox<String> sortComboBox;

    @FXML
    private VBox emptyProductsMessage;

    @FXML
    private HBox toolbar;

    @FXML
    private Label rootCategoryTemplate;

    @FXML
    private Label subcategoryTemplate;

    @FXML
    private ScrollPane productScroll;

    @FXML
    private Button previousPageButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private Label pageInfoLabel;

    @FXML
    private TilePane productTiles;

    private final BrandDao brandDao = Factory.INSTANCE.getBrandDao();
    private final ProductDao productDao = Factory.INSTANCE.getProductDao();
    private final ReviewDao reviewDao = Factory.INSTANCE.getReviewDao();
    private final UserDao userDao = Factory.INSTANCE.getUserDao();
    private final CategoryDao categoryDao = Factory.INSTANCE.getCategoryDao();

    private final ProductFilter filter = new ProductFilter();

    private static final int PAGE_SIZE = 24;
    private static final int LOAD_BATCH_SIZE = 100;

    private int currentPage = 0;
    private int totalPages = 0;

    private List<Product> allProducts = new ArrayList<>();
    private boolean productsLoaded = false;

    private AppLayoutController appLayoutController;

    @FXML
    private void initialize() {
        ResponsiveTile.install(productScroll, productTiles);

        setupCategories();
        setupSortComboBox();
        setupFilterMenu();

        refreshProducts();
    }

    // Pagination
    @FXML
    private void previousPage() {
        if (currentPage > 0) {
            currentPage--;
            refreshProducts();
        }
    }

    @FXML
    private void nextPage() {
        if (currentPage + 1 < totalPages) {
            currentPage++;
            refreshProducts();
        }
    }

    public void setAppLayoutController(AppLayoutController appLayoutController) {
        this.appLayoutController = appLayoutController;

        headerController.configure(appLayoutController);
        headerController.setOnBack(null);

        appLayoutController.setMainPageSearchHandler(this::searchProducts);
        appLayoutController.setProductsChangedHandler(this::reloadProducts);
    }

    // Setup
    private void setupCategories() {
        new CategorySidebar(categoryList, rootCategoryTemplate, subcategoryTemplate, categoryDao, ids -> {
            filter.setCategoryIds(ids);
            refreshFromFirstPage();
        }).show();
    }

    private void setupSortComboBox() {
        sortComboBox.getItems().addAll(
                "Price: Low to High",
                "Price: High to Low",
                "Date: Newest first",
                "Date: Oldest first"
        );

        sortComboBox.setOnAction(event -> {
            filter.setSort(sortComboBox.getValue());
            refreshFromFirstPage();
        });
    }

    private void setupFilterMenu() {
        MenuButton filterButton = new FilterMenu()
                .create(brandDao.findAll(), filter, this::refreshFromFirstPage);

        int index = toolbar.getChildren().indexOf(filterComboBox);

        if (index != -1) toolbar.getChildren().set(index, filterButton);
        else toolbar.getChildren().add(filterButton);
    }

    // Products
    private void loadProducts() {
        if (productsLoaded) return;

        List<Product> loaded = new ArrayList<>();
        List<Product> batch;
        int offset = 0;

        do {
            batch = productDao.findAll(LOAD_BATCH_SIZE, offset);
            loaded.addAll(batch);
            offset += LOAD_BATCH_SIZE;
        } while (batch.size() == LOAD_BATCH_SIZE);

        allProducts = loaded.stream().filter(Product::active).toList();
        productsLoaded = true;
    }

    private void refreshProducts() {
        loadProducts();

        List<Product> filtered = filter.apply(allProducts);

        totalPages = (int) Math.ceil((double) filtered.size() / PAGE_SIZE);
        currentPage = Math.max(0, Math.min(currentPage, totalPages - 1));

        int fromIndex = currentPage * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, filtered.size());

        showProducts(filtered.subList(fromIndex, toIndex));
        updatePagination();
    }

    private void showProducts(List<Product> products) {
        List<VBox> cards = new ArrayList<>();

        try {
            for (Product product : products) {
                cards.add(Factory.INSTANCE.createProductCard(product, this::openProductPage, this::addToCart));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error creating product cards", e);
        }

        productTiles.getChildren().setAll(cards);

        boolean isEmpty = products.isEmpty();
        emptyProductsMessage.setVisible(isEmpty);
        emptyProductsMessage.setManaged(isEmpty);
    }

    private void refreshFromFirstPage() {
        currentPage = 0;
        refreshProducts();
    }

    private void reloadProducts() {
        productsLoaded = false;
        refreshProducts();
    }

    private void searchProducts(String query) {
        filter.setQuery(query);
        refreshFromFirstPage();
    }

    private void updatePagination() {
        pageInfoLabel.setText(totalPages == 0 ? "Page 0 of 0" : "Page " + (currentPage + 1) + " of " + totalPages);

        previousPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable(currentPage + 1 >= totalPages);
    }

    // Actions
    private void openProductPage(Product product) {
        try {
            var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_detail/ProductDetail.fxml"));
            Parent detailPage = loader.load();

            ProductDetailController controller = loader.getController();
            controller.setData(product, productDao, reviewDao, userDao, appLayoutController);

            appLayoutController.navigateTo(detailPage);
        } catch (IOException e) {
            throw new RuntimeException("Error opening product page", e);
        }
    }

    private void addToCart(Product product) {
        appLayoutController.addToCart(product);
    }
}
