package org.example.ui.main_page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;

import org.example.category.CategoryDao;
import org.example.factory.Factory;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.Review;
import org.example.review.ReviewDao;
import org.example.ui.header.HeaderController;
import org.example.ui.product_card.ProductFileLoader;
import org.example.ui.product_detail.ProductDetailController;
import org.example.user.User;
import org.example.user.UserDao;
import org.example.category.Category;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainPageController {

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
    private HeaderController headerController;

    @FXML
    private ComboBox<?> sortComboBox;

    @FXML
    private Region spacer;

    @FXML
    private HBox toolbar;

    @FXML
    private ScrollPane productScroll;

    @FXML
    private TilePane productTiles;

    private final ProductDao productDao = Factory.INSTANCE.getProductDao();
    private final ReviewDao reviewDao = Factory.INSTANCE.getReviewDao();
    private final UserDao userDao = Factory.INSTANCE.getUserDao();
    private final CategoryDao categoryDao = Factory.INSTANCE.getCategoryDao();
    private Long selectedRootCategoryId;
    private Long selectedSubcategoryId;
    private String searchQuery = "";

    // Configure the product grid, connect the shared header and load demo data.
    @FXML
    private void initialize() {
        ResponsiveTile.install(productScroll, productTiles);
        loadCategories();
        headerController.setOnSearch(this::searchProducts);
        try {
            loadDemoUsers();

            // Seed products only once because Factory keeps the same DAO instances alive.
            if (productDao.findAll().isEmpty()) {
                new ProductFileLoader().load("/products.txt", productDao);
            }
            for (Product product : productDao.findAll()) {
                if (reviewDao.findByProductId(product.id()).isEmpty())
                    loadDemoReviews(reviewDao, product.id());
            }

            refreshProducts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Convert product data into reusable JavaFX card nodes.
    private List<VBox> createCards(List<Product> products) throws IOException {
        List<VBox> cards = new ArrayList<>();

        for (Product product : products) {
            VBox card = Factory.INSTANCE.createProductCard(product, this::openProductPage, null);
            cards.add(card);
        }

        return cards;
    }

    // Filter the currently available products by their name, model or description.
    private void searchProducts(String query) {
        searchQuery = query == null ? "" : query.trim().toLowerCase();
        refreshProducts();
    }

    // Load the detail page and retain the current root so the Back button can restore it.
    private void openProductPage(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_detail/ProductDetail.fxml"));
            Parent detailPage = loader.load();
            ProductDetailController controller = loader.getController();

            controller.setData(
                    product,
                    productDao,
                    reviewDao,
                    userDao,
                    productTiles.getScene().getRoot()
            );

            productTiles.getScene().setRoot(detailPage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Create sample users required by the demo reviews.
    private void loadDemoUsers() {
        if (!userDao.findAll().isEmpty()) return;

        userDao.create(new User(
                null, "Alex", "Smith", "alex@example.com",
                "password", User.Role.USER, null, true,
                LocalDate.of(2000, 1, 1)
        ));

        userDao.create(new User(
                null, "Daniel", "Brown", "daniel@example.com",
                "password", User.Role.USER, null, true,
                LocalDate.of(2001, 2, 2)
        ));

        userDao.create(new User(
                null, "Martin", "Wilson", "martin@example.com",
                "password", User.Role.USER, null, true,
                LocalDate.of(2002, 3, 3)
        ));

        userDao.create(new User(
                null, "Peter", "Taylor", "peter@example.com",
                "password", User.Role.USER, null, true,
                LocalDate.of(2003, 4, 4)
        ));
    }

    // Add sample top-level reviews and replies for a product during demo initialization.
    public static void loadDemoReviews(ReviewDao dao, Long productId) {
        Review first = dao.create(new Review(
                null,
                productId,
                1L,
                null,
                "Very good product. Works perfectly!",
                5,
                LocalDate.now().minusDays(5)
        ));

        dao.create(new Review(
                null,
                productId,
                2L,
                first.id(),
                "I agree, I have been using it for a month.",
                null,
                LocalDate.now().minusDays(3)
        ));

        dao.create(new Review(
                null,
                productId,
                3L,
                first.id(),
                "Does it work well for gaming?",
                null,
                LocalDate.now().minusDays(2)
        ));

        dao.create(new Review(
                null,
                productId,
                4L,
                null,
                "Good quality, but the price could be lower.",
                4,
                LocalDate.now().minusDays(1)
        ));
    }

    private void refreshProducts() {
        List<Product> filtered = productDao.findAllAvailable();

        // Filter by root category and its subcategories.
        if (selectedRootCategoryId != null) {
            List<Long> categoryIds = new ArrayList<>();

            categoryIds.add(selectedRootCategoryId);

            for (Category subcategory : categoryDao.findByParentId(selectedRootCategoryId)) {
                categoryIds.add(subcategory.id());
            }

            filtered = filtered.stream()
                    .filter(product -> categoryIds.contains(product.categoryId()))
                    .toList();
        }

        // Filter by exact subcategory.
        else if (selectedSubcategoryId != null) {
            filtered = filtered.stream()
                    .filter(product -> java.util.Objects.equals(
                            product.categoryId(), selectedSubcategoryId))
                    .toList();
        }

        // Filter by search query.
        if (!searchQuery.isEmpty()) {
            filtered = filtered.stream()
                    .filter(product ->
                            product.name().toLowerCase().contains(searchQuery)
                                    || product.model().toLowerCase().contains(searchQuery)
                                    || product.description().toLowerCase().contains(searchQuery)
                    ).toList();
        }

        try {
            productTiles.getChildren().setAll(createCards(filtered));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void loadCategories() {
        categoryList.getChildren().clear();

        addAllProductsLabel();

        List<Category> rootCategories = categoryDao.findRootCategories();

        for (Category root : rootCategories) {
            Label rootLabel = new Label(root.name());

            rootLabel.setStyle(
                    "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-cursor: hand;"
            );

            rootLabel.setOnMouseClicked(event ->
                    selectRootCategory(root)
            );

            categoryList.getChildren().add(rootLabel);
        }
    }

    private void showSubcategories(Category selectedRoot) {
        categoryList.getChildren().clear();

        addAllProductsLabel();

        List<Category> rootCategories = categoryDao.findRootCategories();

        for (Category root : rootCategories) {
            Label rootLabel = new Label(root.name());

            rootLabel.setStyle(
                    "-fx-font-weight: bold;" +
                            "-fx-font-size: 14px;" +
                            "-fx-cursor: hand;"
            );

            rootLabel.setOnMouseClicked(event ->
                    selectRootCategory(root)
            );

            categoryList.getChildren().add(rootLabel);

            if (java.util.Objects.equals(root.id(), selectedRoot.id())) {
                List<Category> subcategories =
                        categoryDao.findByParentId(root.id());

                for (Category subcategory : subcategories) {
                    Label subcategoryLabel = new Label(subcategory.name());

                    subcategoryLabel.setPadding(new Insets(0, 0, 0, 15));

                    subcategoryLabel.setStyle(
                            "-fx-font-size: 13px;" +
                                    "-fx-cursor: hand;"
                    );

                    categoryList.getChildren().add(subcategoryLabel);

                    subcategoryLabel.setOnMouseClicked(event ->
                            selectSubcategory(subcategory)
                    );
                }
            }
        }
    }

    private void selectRootCategory(Category root) {
        selectedRootCategoryId = root.id();
        selectedSubcategoryId = null;

        showSubcategories(root);
        refreshProducts();
    }

    private void selectSubcategory(Category subcategory) {
        selectedRootCategoryId = null;
        selectedSubcategoryId = subcategory.id();

        refreshProducts();
    }


    private void showAllProducts() {
        selectedRootCategoryId = null;
        selectedSubcategoryId = null;

        loadCategories();
        refreshProducts();
    }

    private void addAllProductsLabel() {
        Label allProductsLabel = new Label("All products");

        allProductsLabel.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;" +
                        "-fx-cursor: hand;"
        );

        allProductsLabel.setOnMouseClicked(event ->
                showAllProducts()
        );

        categoryList.getChildren().add(allProductsLabel);
    }

}
