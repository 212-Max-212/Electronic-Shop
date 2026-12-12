package org.example.ui.product_detail;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import org.example.MainApplicationClass;
import org.example.factory.Factory;
import org.example.image.Image;
import org.example.product.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductImageGallery {

    private final ImageView productImage;
    private final Label imagePlaceholder;
    private final Button prevImageButton;
    private final Button nextImageButton;

    private final List<javafx.scene.image.Image> productImages = new ArrayList<>();
    private int currentImageIndex;

    public ProductImageGallery(
            ImageView productImage,
            Label imagePlaceholder,
            Button prevImageButton,
            Button nextImageButton
    ) {
        this.productImage = productImage;
        this.imagePlaceholder = imagePlaceholder;
        this.prevImageButton = prevImageButton;
        this.nextImageButton = nextImageButton;
    }

    public void load(Product product) {
        productImages.clear();
        currentImageIndex = 0;
        productImage.setImage(null);

        List<Image> images = Factory.INSTANCE.getImageDao().findByProductId(product.id());

        for (Image img : images) {
            String imageUrl = MainApplicationClass.serverAddress
                    + "/products/" + product.id() + "/images/" + img.sortOrder() + "/file";

            var fxImage = new javafx.scene.image.Image(imageUrl, true);

            productImages.add(fxImage);

            fxImage.errorProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue) {
                    productImages.remove(fxImage);

                    if (currentImageIndex >= productImages.size()) {
                        currentImageIndex = Math.max(0, productImages.size() - 1);
                    }

                    update();
                }
            });
        }

        update();
    }

    public void showPrevious() {
        if (productImages.isEmpty()) {
            return;
        }

        currentImageIndex = (currentImageIndex - 1 + productImages.size()) % productImages.size();
        update();
    }

    public void showNext() {
        if (productImages.isEmpty()) {
            return;
        }

        currentImageIndex = (currentImageIndex + 1) % productImages.size();
        update();
    }

    private void update() {
        if (productImages.isEmpty()) {
            productImage.setImage(null);
            imagePlaceholder.setVisible(true);
            prevImageButton.setVisible(false);
            nextImageButton.setVisible(false);
            return;
        }

        productImage.setImage(productImages.get(currentImageIndex));
        imagePlaceholder.setVisible(false);

        boolean hasMultiple = productImages.size() > 1;
        prevImageButton.setVisible(hasMultiple);
        nextImageButton.setVisible(hasMultiple);
    }
}