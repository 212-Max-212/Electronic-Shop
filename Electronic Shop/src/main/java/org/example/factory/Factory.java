package org.example.factory;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;

import lombok.Getter;
import lombok.Setter;
import org.example.image.imageDao;
import org.example.brand.BrandDao;
import org.example.orders.address.AddressDao;
import org.example.orders.order.OrderDao;
import org.example.orders.order_item.OrderItemDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.rest.RestClient;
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

    @Setter
    private AddressDao addressDao;

    @Getter
    private final UserSession userSession = new UserSession();

    @Setter
    private UserDao userDao;

    @Setter
    private ReviewDao reviewDao;

    @Setter
    private OrderDao orderDao;

    @Setter
    private OrderItemDao orderItemDao;

    @Setter
    private imageDao imageDao;

    @Setter
    private RestClient restClient;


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
        if (addressDao == null)
            throw new IllegalStateException("AddressDao has not been initialized");

        return addressDao;
    }

    public OrderDao getOrderDao() {
        if (orderDao == null)
            throw new IllegalStateException("OrderDao has not been initialized");

        return orderDao;
    }

    public OrderItemDao getOrderItemDao() {
        if (orderItemDao == null)
            throw new IllegalStateException("OrderItemDao has not been initialized");

        return orderItemDao;
    }

    public imageDao getImageDao() {
        if (imageDao == null)
            throw new IllegalStateException("ImageDao has not been initialized");
        return imageDao;
    }

    public RestClient getRestClient() {
        if (restClient == null) {
            throw new IllegalStateException("RestClient is not initialized");
        }
        return restClient;
    }

    // Products
    public VBox createProductCard(Product product, Consumer<Product> onOpenProduct, Consumer<Product> onAddToCart) throws IOException {
        var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_card/ProductCard.fxml"));
        VBox card = loader.load();
        ProductCardController controller = loader.getController();

        controller.setImageDao(getImageDao());
        controller.setProduct(product);
        controller.setOnOpenProduct(onOpenProduct);
        controller.setOnAddToCart(onAddToCart);

        return card;
    }
}