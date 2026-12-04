package org.example.factory;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;

import org.example.category.Category;
import org.example.product.MemoryProductDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.MemoryReviewDao;
import org.example.review.ReviewDao;
import org.example.user.MemoryUserDao;
import org.example.user.UserDao;
import org.example.ui.product_card.ProductCardController;

import java.io.IOException;
import java.util.function.Consumer;

import org.example.category.CategoryDao;
import org.example.category.PostgresCategoryDao;
import org.example.category.MemoryCategoryDao;

public enum Factory {
    INSTANCE;

    // DAOs
    private ProductDao productDao;
    private ReviewDao reviewDao;
    private UserDao userDao;
    private CategoryDao categoryDao;

    public ProductDao getProductDao() {
        if (productDao == null) productDao = new MemoryProductDao();
        return productDao;
    }

    public ReviewDao getReviewDao() {
        if (reviewDao == null) reviewDao = new MemoryReviewDao();
        return reviewDao;
    }

    public UserDao getUserDao() {
        if (userDao == null) userDao = new MemoryUserDao();
        return userDao;
    }

    // Products
    public VBox createProductCard(Product product, Consumer<Product> onOpenProduct, Consumer<Product> onAddToCart) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_card/ProductCard.fxml"));
        VBox card = loader.load();
        ProductCardController controller = loader.getController();

        controller.setProduct(product);
        controller.setOnOpenProduct(onOpenProduct);
        controller.setOnAddToCart(onAddToCart);

        return card;
    }

    // Categories
    public CategoryDao getCategoryDao() {
        if (categoryDao == null) {
            PostgresCategoryDao postgresDao = new PostgresCategoryDao();
            MemoryCategoryDao memoryDao = new MemoryCategoryDao();

            for (Category category : postgresDao.findAll()) {
                memoryDao.load(category);
            }

            categoryDao = memoryDao;
        }

        return categoryDao;
    }
}