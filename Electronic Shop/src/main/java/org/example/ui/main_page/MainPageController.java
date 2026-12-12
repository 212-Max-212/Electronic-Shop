package org.example.ui.main_page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import org.example.brand.Brand;
import org.example.brand.BrandDao;
import org.example.category.CategoryDao;
import org.example.category.Category;
import org.example.factory.Factory;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.ReviewDao;
import org.example.ui.app.AppLayoutController;
import org.example.ui.header.HeaderController;
import org.example.ui.product_detail.ProductDetailController;
import org.example.user.UserDao;

import java.util.Set;
import java.util.HashSet;
import java.util.Locale;
import java.math.BigDecimal;
import java.util.Comparator;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    private final MenuButton filterMenuButton = new MenuButton("Filter by");
    private final CheckMenuItem inStockCheckItem = new CheckMenuItem("In stock");

    private final Set<Long> selectedBrandIds = new HashSet<>();

    private final TextField minPriceField = new TextField();
    private final TextField maxPriceField = new TextField();

    private Long selectedRootCategoryId;
    private Long selectedSubcategoryId;

    private String searchQuery = "";

    private static final int PAGE_SIZE = 24;

    private int currentPage = 0;
    private int totalPages = 0;

    private List<Product> allProducts = new ArrayList<>();
    private boolean productsLoaded = false;

    private AppLayoutController appLayoutController;

    @FXML
    private void initialize() {
        ResponsiveTile.install(productScroll, productTiles);
        loadCategories();
        setupSortComboBox();
        setupFilterMenu();

        refreshProducts();
    }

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

    private void updatePagination() {
        pageInfoLabel.setText(totalPages == 0 ? "Page 0 of 0" : "Page " + (currentPage + 1) + " of " + totalPages);

        previousPageButton.setDisable(currentPage == 0);
        nextPageButton.setDisable(currentPage + 1 >= totalPages);
    }

    private List<VBox> createCards(List<Product> products) throws IOException {
        List<VBox> cards = new ArrayList<>();

        for (Product product : products) {
            VBox card = Factory.INSTANCE.createProductCard(product, this::openProductPage, this::addToCart);
            cards.add(card);
        }
        return cards;
    }

    private void searchProducts(String query) {
        searchQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        refreshFromFirstPage();
    }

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
        try {
            // Load all products only once.
            if (!productsLoaded) {
                allProducts = productDao
                        .findAll(Integer.MAX_VALUE, 0)
                        .stream()
                        .filter(Product::active)
                        .toList();

                productsLoaded = true;
            }

            // Apply filters and sorting locally.
            List<Product> filtered = filterProducts(allProducts);

            // Calculate total pages.
            totalPages = (int) Math.ceil((double) filtered.size() / PAGE_SIZE);

            if (totalPages == 0) currentPage = 0;
            else if (currentPage >= totalPages) currentPage = totalPages - 1;


            // Get products for the current page.
            int fromIndex = currentPage * PAGE_SIZE;
            int toIndex = Math.min(fromIndex + PAGE_SIZE, filtered.size());

            List<Product> pageProducts = fromIndex < filtered.size() ? filtered.subList(fromIndex, toIndex) : List.of();

            // Display products.
            productTiles.getChildren().setAll(createCards(pageProducts));

            boolean isEmpty = pageProducts.isEmpty();

            emptyProductsMessage.setVisible(isEmpty);
            emptyProductsMessage.setManaged(isEmpty);

            updatePagination();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshFromFirstPage() {
        currentPage = 0;
        refreshProducts();
    }

    // Call after adding, editing or deleting a product.
    public void invalidateProductsCache() {
        productsLoaded = false;
        allProducts.clear();
        currentPage = 0;
    }

    private List<Product> filterProducts(List<Product> products) {
        List<Product> filtered = new ArrayList<>(products);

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

        } else if (selectedSubcategoryId != null) {
            // Filter by exact subcategory.
            filtered = filtered
                    .stream()
                    .filter(product -> Objects.equals(product.categoryId(), selectedSubcategoryId))
                    .toList();
        }

        // Filter by search query.
        if (!searchQuery.isEmpty()) {
            filtered = filtered
                    .stream()
                    .filter(product ->
                            containsIgnoreCase(product.name(), searchQuery)
                                    || containsIgnoreCase(product.model(), searchQuery)
                                    || containsIgnoreCase(product.description(), searchQuery))
                    .toList();
        }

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

        // Filter by stock.
        if (inStockCheckItem.isSelected()) {
            filtered = filtered
                    .stream()
                    .filter(product -> product.stock() > 0)
                    .toList();
        }

        // Filter by selected brands.
        if (!selectedBrandIds.isEmpty()) {
            filtered = filtered
                    .stream()
                    .filter(product -> product.brandId() != null && selectedBrandIds.contains(product.brandId()))
                    .toList();
        }

        // Sorting.
        String selectedSort = sortComboBox.getValue();

        if (selectedSort != null) {
            Comparator<Product> comparator = switch (selectedSort) {
                case "Price: Low to High" ->
                        Comparator.comparing(Product::price, Comparator.nullsLast(Comparator.naturalOrder()));
                case "Price: High to Low" ->
                        Comparator.comparing(Product::price, Comparator.nullsLast(Comparator.reverseOrder()));
                case "Date: Newest first" ->
                        Comparator.comparing(Product::createdAt, Comparator.nullsLast(Comparator.reverseOrder()));
                case "Date: Oldest first" ->
                        Comparator.comparing(Product::createdAt, Comparator.nullsLast(Comparator.naturalOrder()));
                default -> null;
            };

            if (comparator != null) {
                filtered = filtered
                        .stream()
                        .sorted(comparator)
                        .toList();
            }
        }
        return filtered;
    }

    private boolean containsIgnoreCase(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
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
        sortComboBox.getItems().addAll(
                "Price: Low to High",
                "Price: High to Low",
                "Date: Newest first",
                "Date: Oldest first"
        );

        sortComboBox.setOnAction(event -> refreshFromFirstPage());
    }

    private void selectRootCategory(Category root) {
        selectedRootCategoryId = root.id();
        selectedSubcategoryId = null;

        showSubcategories(root);
        refreshFromFirstPage();
    }

    private void selectSubcategory(Category subcategory) {
        selectedRootCategoryId = null;
        selectedSubcategoryId = subcategory.id();

        refreshFromFirstPage();
    }

    private void showAllProducts() {
        selectedRootCategoryId = null;
        selectedSubcategoryId = null;

        loadCategories();
        refreshFromFirstPage();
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

    private void setupFilterMenu() {
        minPriceField.setPromptText("Min price");
        maxPriceField.setPromptText("Max price");

        minPriceField.setPrefWidth(120);
        maxPriceField.setPrefWidth(120);

        CustomMenuItem minPriceItem = new CustomMenuItem(minPriceField);
        minPriceItem.setHideOnClick(false);

        CustomMenuItem maxPriceItem = new CustomMenuItem(maxPriceField);
        maxPriceItem.setHideOnClick(false);

        inStockCheckItem.setOnAction(e -> refreshFromFirstPage());

        Menu brandMenu = new Menu("Brand");

        for (Brand brand : brandDao.findAll()) {
            CheckMenuItem brandItem = new CheckMenuItem(brand.name());

            brandItem.setOnAction(e -> {
                if (brandItem.isSelected()) selectedBrandIds.add(brand.id());
                else selectedBrandIds.remove(brand.id());

                refreshFromFirstPage();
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

        minPriceField
                .textProperty()
                .addListener((obs, oldVal, newVal) -> refreshFromFirstPage());

        maxPriceField
                .textProperty()
                .addListener((obs, oldVal, newVal) -> refreshFromFirstPage());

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
