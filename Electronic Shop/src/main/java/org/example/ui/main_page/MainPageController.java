package org.example.ui.main_page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import org.example.brand.Brand;
import org.example.brand.BrandDao;
import org.example.category.CategoryDao;
import org.example.factory.Factory;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.Review;
import org.example.review.ReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.ui.product_detail.ProductDetailController;
import org.example.user.PasswordUtil;
import org.example.user.User;
import org.example.user.UserDao;
import org.example.category.Category;

import java.util.Set;
import java.util.HashSet;
import java.math.BigDecimal;
import java.util.Comparator;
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
    private ComboBox<String> sortComboBox;

    @FXML
    private Region spacer;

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
    private TilePane productTiles;

    private final BrandDao brandDao = Factory.INSTANCE.getBrandDao();
    private final ProductDao productDao = Factory.INSTANCE.getProductDao();
    private final ReviewDao reviewDao = Factory.INSTANCE.getReviewDao();
    private final UserDao userDao = Factory.INSTANCE.getUserDao();
    private final CategoryDao categoryDao = Factory.INSTANCE.getCategoryDao();

    private final MenuButton filterMenuButton = new MenuButton("Filter by");
    private final CheckMenuItem inStockCheckItem = new CheckMenuItem("In stock");

    private final Set<Long> selectedBrandIds = new HashSet<>();

    private final TextField minPriceField = new TextField();
    private final TextField maxPriceField = new TextField();

    private Long selectedRootCategoryId;
    private Long selectedSubcategoryId;

    private String searchQuery = "";

    private AppLayoutController appLayoutController;

    // Configure the product grid, connect the shared header and load demo data.
    @FXML
    private void initialize() {
        ResponsiveTile.install(productScroll, productTiles);
        loadCategories();
        setupSortComboBox();
        setupFilterMenu();

        try {
            loadDemoUsers();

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
            VBox card = Factory.INSTANCE.createProductCard(product, this::openProductPage, this::addToCart);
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
            var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_detail/ProductDetail.fxml"));
            Parent detailPage = loader.load();
            ProductDetailController controller = loader.getController();

            controller.setData(
                    product,
                    productDao,
                    reviewDao,
                    userDao,
                    appLayoutController
            );

            appLayoutController.navigateTo(detailPage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void refreshProducts() {
        List<Product> filtered = productDao
                .findAll()
                .stream()
                .filter(Product::active)
                .toList();

        // Filter by root category and its subcategories.
        if (selectedRootCategoryId != null) {
            List<Long> categoryIds = new ArrayList<>();
            categoryIds.add(selectedRootCategoryId);

            for (Category subcategory : categoryDao.findByParentId(selectedRootCategoryId)) {
                categoryIds.add(subcategory.id());
            }

            filtered = filtered
                    .stream()
                    .filter(product -> categoryIds.contains(product.categoryId()))
                    .toList();
        }

        // Filter by exact subcategory.
        else if (selectedSubcategoryId != null) {
            filtered = filtered
                    .stream()
                    .filter(product -> java.util.Objects.equals(product.categoryId(), selectedSubcategoryId))
                    .toList();
        }

        // Filter by search query.
        if (!searchQuery.isEmpty()) {
            filtered = filtered
                    .stream()
                    .filter(product ->
                            product.name().toLowerCase().contains(searchQuery)
                                    || product.model().toLowerCase().contains(searchQuery)
                                    || product.description().toLowerCase().contains(searchQuery)
                    ).toList();
        }

        String selectedSort = sortComboBox.getValue();

        BigDecimal minPrice = parsePrice(minPriceField.getText());
        BigDecimal maxPrice = parsePrice(maxPriceField.getText());

        if (minPrice != null) {
            filtered = filtered
                    .stream()
                    .filter(product -> product.price() != null && product.price().compareTo(minPrice) >= 0)
                    .toList();
        }

        if (maxPrice != null) {
            filtered = filtered
                    .stream()
                    .filter(product -> product.price() != null && product.price().compareTo(maxPrice) <= 0)
                    .toList();
        }


        if (inStockCheckItem.isSelected()) {
            filtered = filtered
                    .stream()
                    .filter(product -> product.stock() > 0)
                    .toList();
        }


        if (!selectedBrandIds.isEmpty()) {
            filtered = filtered
                    .stream()
                    .filter(product -> product.brandId() != null && selectedBrandIds.contains(product.brandId()))
                    .toList();
        }

        if (selectedSort != null) {
            Comparator<Product> comparator = switch (selectedSort) {
                case "Price: Low to High" -> Comparator.comparing(Product::price);
                case "Price: High to Low" -> Comparator.comparing(Product::price).reversed();
                case "Date: Newest first" -> Comparator.comparing(Product::createdAt).reversed();
                case "Date: Oldest first" -> Comparator.comparing(Product::createdAt);
                default -> null;
            };

            if (comparator != null) {
                filtered = filtered
                        .stream()
                        .sorted(comparator)
                        .toList();
            }
        }
        try {
            List<VBox> cards = createCards(filtered);

            productTiles.getChildren().setAll(cards);

            boolean isEmpty = cards.isEmpty();

            emptyProductsMessage.setVisible(isEmpty);
            emptyProductsMessage.setManaged(isEmpty);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadCategories() {
        categoryList.getChildren().clear();
        addAllProductsLabel();

        List<Category> rootCategories = categoryDao.findRootCategories();

        for (Category root : rootCategories) {
            Label rootLabel = createRootCategoryLabel(root.name());
            rootLabel.setOnMouseClicked(event -> selectRootCategory(root));

            categoryList.getChildren().add(rootLabel);
        }
    }

    private void showSubcategories(Category selectedRoot) {
        categoryList.getChildren().clear();
        addAllProductsLabel();
        List<Category> rootCategories = categoryDao.findRootCategories();

        for (Category root : rootCategories) {
            Label rootLabel = createRootCategoryLabel(root.name());
            rootLabel.setOnMouseClicked(event -> selectRootCategory(root));

            categoryList.getChildren().add(rootLabel);

            if (root.id().equals(selectedRoot.id())) {
                List<Category> subcategories = categoryDao.findByParentId(root.id());

                for (Category subcategory : subcategories) {
                    Label subcategoryLabel = createSubcategoryLabel(subcategory.name());
                    subcategoryLabel.setOnMouseClicked(event -> selectSubcategory(subcategory));

                    categoryList.getChildren().add(subcategoryLabel);
                }
            }
        }
    }

    private BigDecimal parsePrice(String text) {
        if (text == null || text.trim().isEmpty()) return null;

        try {
            return new BigDecimal(text.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void setupSortComboBox() {
        sortComboBox.getItems()
                .addAll(
                        "Price: Low to High",
                        "Price: High to Low",
                        "Date: Newest first",
                        "Date: Oldest first"
                );
        sortComboBox.setOnAction(event -> refreshProducts());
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

    private Label createRootCategoryLabel(String name) {
        Label label = new Label(name);

        label.setFont(rootCategoryTemplate.getFont());
        label.setCursor(rootCategoryTemplate.getCursor());

        return label;
    }

    private Label createSubcategoryLabel(String name) {
        Label label = new Label(name);

        label.setFont(subcategoryTemplate.getFont());
        label.setPadding(subcategoryTemplate.getPadding());
        label.setCursor(subcategoryTemplate.getCursor());

        return label;
    }

    private void addAllProductsLabel() {
        Label allProductsLabel = createRootCategoryLabel("All products");
        allProductsLabel.setOnMouseClicked(event -> showAllProducts());

        categoryList.getChildren().add(allProductsLabel);
    }

    private void addToCart(Product product) {
        appLayoutController.addToCart(product);
    }

    public void setOnCartOpen(Runnable action) {
        headerController.setOnCartOpen(action);
    }

    // Create sample users required by the demo reviews.
    private void loadDemoUsers() {
        if (!userDao.findAll().isEmpty()) return;

        String passwordHash = PasswordUtil.hash("password");

        userDao.create(new User(
                null, "Alex", "Smith", "alex@example.com",
                passwordHash, User.Role.USER, null, true,
                LocalDate.of(2000, 1, 1)
        ));

        userDao.create(new User(
                null, "Daniel", "Brown", "daniel@example.com",
                passwordHash, User.Role.USER, null, true,
                LocalDate.of(2001, 2, 2)
        ));

        userDao.create(new User(
                null, "Martin", "Wilson", "martin@example.com",
                passwordHash, User.Role.USER, null, true,
                LocalDate.of(2002, 3, 3)
        ));

        userDao.create(new User(
                null, "Peter", "Taylor", "peter@example.com",
                passwordHash, User.Role.USER, null, true,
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

    private void setupFilterMenu() {
        minPriceField.setPromptText("Min price");
        maxPriceField.setPromptText("Max price");
        minPriceField.setPrefWidth(120);
        maxPriceField.setPrefWidth(120);


        CustomMenuItem minPriceItem = new CustomMenuItem(minPriceField);
        minPriceItem.setHideOnClick(false);

        CustomMenuItem maxPriceItem = new CustomMenuItem(maxPriceField);
        maxPriceItem.setHideOnClick(false);


        inStockCheckItem.setOnAction(e -> refreshProducts());


        Menu brandMenu = new Menu("Brand");
        for (Brand brand : brandDao.findAll()) {
            CheckMenuItem brandItem = new CheckMenuItem(brand.name());
            brandItem.setOnAction(e -> {
                if (brandItem.isSelected()) selectedBrandIds.add(brand.id());
                else selectedBrandIds.remove(brand.id());
                refreshProducts();
            });
            brandMenu.getItems().add(brandItem);
        }

        filterMenuButton.getItems().addAll(
                minPriceItem,
                maxPriceItem,
                new SeparatorMenuItem(),
                inStockCheckItem,
                brandMenu
        );


        minPriceField.textProperty().addListener((obs, oldVal, newVal) -> refreshProducts());
        maxPriceField.textProperty().addListener((obs, oldVal, newVal) -> refreshProducts());


        int index = toolbar.getChildren().indexOf(filterComboBox);

        if (index != -1) toolbar.getChildren().set(index, filterMenuButton);
        else toolbar.getChildren().add(filterMenuButton);
    }

    public void setAppLayoutController(AppLayoutController appLayoutController) {
        this.appLayoutController = appLayoutController;

        headerController.configure(appLayoutController);
        headerController.setOnBack(null);

        appLayoutController.setMainPageSearchHandler(this::searchProducts);
    }
}
