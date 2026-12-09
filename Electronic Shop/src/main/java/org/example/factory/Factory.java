package org.example.factory;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;

import lombok.Getter;
import lombok.Setter;
import org.example.brand.BrandDao;
import org.example.orders.address.AddressDao;
import org.example.orders.address.MemoryAddressDao;
import org.example.orders.order.MemoryOrderDao;
import org.example.orders.order.OrderDao;
import org.example.orders.order_item.MemoryOrderItemDao;
import org.example.orders.order_item.OrderItemDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.review.ReviewDao;
import org.example.user.UserDao;
import org.example.ui.product_card.ProductCardController;

import java.io.IOException;
import java.util.function.Consumer;

import org.example.category.CategoryDao;
import org.example.user.UserSession;

public enum Factory {
    INSTANCE;

    // DAOs
    @Setter
    private ProductDao productDao;

    @Setter
    private BrandDao brandDao;

    @Setter
    private CategoryDao categoryDao;

    private AddressDao addressDao;

    @Getter
    private final UserSession userSession = new UserSession();

    @Setter
    private UserDao userDao;

    @Setter
    private ReviewDao reviewDao;

    private OrderDao orderDao;

    private OrderItemDao orderItemDao;


    public ProductDao getProductDao() {
        if (productDao == null)
            throw new IllegalStateException("ProductDao has not been initialized");
        return productDao;
    }

    public ReviewDao getReviewDao() {
        if (reviewDao == null)
            throw new IllegalStateException("ReviewDao has not been initialized");
        return reviewDao;
    }

    public UserDao getUserDao() {
        if (userDao == null)
            throw new IllegalStateException("UserDao has not been initialized");
        return userDao;
    }

    public BrandDao getBrandDao() {
        if (brandDao == null)
            throw new IllegalStateException("BrandDao has not been initialized");
        return brandDao;
    }

    // Categories
    public CategoryDao getCategoryDao() {
        if (categoryDao == null)
            throw new IllegalStateException("CategoryDao has not been initialized");

        return categoryDao;
    }

    public AddressDao getAddressDao() {
        if (addressDao == null) addressDao = new MemoryAddressDao();

        return addressDao;
    }

    public OrderDao getOrderDao() {
        if (orderDao == null) orderDao = new MemoryOrderDao();

        return orderDao;
    }

    public OrderItemDao getOrderItemDao() {
        if (orderItemDao == null) orderItemDao = new MemoryOrderItemDao();

        return orderItemDao;
    }

    // Products
    public VBox createProductCard(Product product, Consumer<Product> onOpenProduct, Consumer<Product> onAddToCart) throws IOException {
        var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_card/ProductCard.fxml"));
        VBox card = loader.load();
        ProductCardController controller = loader.getController();

        controller.setProduct(product);
        controller.setOnOpenProduct(onOpenProduct);
        controller.setOnAddToCart(onAddToCart);

        return card;
    }
}