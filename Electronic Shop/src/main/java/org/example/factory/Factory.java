package org.example.factory;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;
import lombok.Getter;
import lombok.Setter;
import org.example.brand.BrandDao;
import org.example.category.CategoryDao;
import org.example.image.ImageDao;
import org.example.orders.address.AddressDao;
import org.example.orders.order.OrderDao;
import org.example.orders.order_item.OrderItemDao;
import org.example.product.Product;
import org.example.product.ProductDao;
import org.example.rest.RestClient;
import org.example.review.ReviewDao;
import org.example.ui.product_card.ProductCardController;
import org.example.user.UserDao;
import org.example.user.UserSession;

import java.io.IOException;
import java.util.function.Consumer;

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
    private ImageDao imageDao;

    @Setter
    private RestClient restClient;


    private static <T> T require(T value, String name) {
        if (value == null)
            throw new IllegalStateException(name + " has not been initialized");
        return value;
    }

    public ProductDao getProductDao() {
        return require(productDao, "ProductDao");
    }

    public ReviewDao getReviewDao() {
        return require(reviewDao, "ReviewDao");
    }

    public UserDao getUserDao() {
        return require(userDao, "UserDao");
    }

    public BrandDao getBrandDao() {
        return require(brandDao, "BrandDao");
    }

    public CategoryDao getCategoryDao() {
        return require(categoryDao, "CategoryDao");
    }

    public AddressDao getAddressDao() {
        return require(addressDao, "AddressDao");
    }

    public OrderDao getOrderDao() {
        return require(orderDao, "OrderDao");
    }

    public OrderItemDao getOrderItemDao() {
        return require(orderItemDao, "OrderItemDao");
    }

    public ImageDao getImageDao() {
        return require(imageDao, "ImageDao");
    }

    public RestClient getRestClient() {
        return require(restClient, "RestClient");
    }

    // Products
    public VBox createProductCard(Product product, Consumer<Product> onOpenProduct, Consumer<Product> onAddToCart) throws IOException {
        var loader = new FXMLLoader(getClass().getResource("/org/example/ui/product_card/ProductCard.fxml"));
        VBox card = loader.load();
        ProductCardController controller = loader.getController();

        controller.setImageDao(getImageDao());
        controller.setOnOpenProduct(onOpenProduct);
        controller.setOnAddToCart(onAddToCart);
        controller.setProduct(product);

        return card;
    }
}