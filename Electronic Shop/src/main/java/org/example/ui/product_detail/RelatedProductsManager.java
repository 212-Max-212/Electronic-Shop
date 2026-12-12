package org.example.ui.product_detail;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.factory.Factory;
import org.example.product.Product;
import org.example.product.ProductDao;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class RelatedProductsManager {

    private final HBox relatedProductsContainer;
    private final Label noRelatedProductsLabel;
    private final ProductDao productDao;
    private final Consumer<Product> openProduct;
    private final Consumer<Product> addToCart;

    public RelatedProductsManager(
            HBox relatedProductsContainer,
            Label noRelatedProductsLabel,
            ProductDao productDao,
            Consumer<Product> openProduct,
            Consumer<Product> addToCart
    ) {
        this.relatedProductsContainer = relatedProductsContainer;
        this.noRelatedProductsLabel = noRelatedProductsLabel;
        this.productDao = productDao;
        this.openProduct = openProduct;
        this.addToCart = addToCart;
    }

    public void load(Product product) {
        relatedProductsContainer.getChildren().clear();

        List<Product> relatedProducts = product.categoryId() == null
                ? List.of()
                : productDao.findByCategory(product.categoryId())
                .stream()
                .filter(p -> !Objects.equals(p.id(), product.id()))
                .filter(Product::active)
                .filter(p -> p.stock() > 0)
                .toList();

        boolean isEmpty = relatedProducts.isEmpty();

        noRelatedProductsLabel.setVisible(isEmpty);
        noRelatedProductsLabel.setManaged(isEmpty);

        for (Product relatedProduct : relatedProducts) {
            try {
                VBox card = Factory.INSTANCE.createProductCard(
                        relatedProduct,
                        openProduct,
                        addToCart
                );

                relatedProductsContainer.getChildren().add(card);
            } catch (IOException e) {
                throw new RuntimeException("Error with loading related products", e);
            }
        }
    }
}