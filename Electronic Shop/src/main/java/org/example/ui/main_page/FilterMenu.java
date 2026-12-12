package org.example.ui.main_page;

import javafx.scene.control.*;
import org.example.brand.Brand;

import java.math.BigDecimal;
import java.util.List;

public class FilterMenu {

    private final TextField minPrice = new TextField();
    private final TextField maxPrice = new TextField();

    public MenuButton create(List<Brand> brands, ProductFilter filter, Runnable onChange) {
        minPrice.setPromptText("Min price");
        maxPrice.setPromptText("Max price");
        minPrice.setPrefWidth(120);
        maxPrice.setPrefWidth(120);

        Runnable priceChanged = () -> {
            filter.setPriceRange(parse(minPrice.getText()), parse(maxPrice.getText()));
            onChange.run();
        };
        minPrice.textProperty().addListener((obs, old, value) -> priceChanged.run());
        maxPrice.textProperty().addListener((obs, old, value) -> priceChanged.run());

        CheckMenuItem inStock = new CheckMenuItem("In stock");
        inStock.setOnAction(e -> {
            filter.setInStockOnly(inStock.isSelected());
            onChange.run();
        });

        Menu brandMenu = new Menu("Brand");
        for (Brand brand : brands) {
            CheckMenuItem item = new CheckMenuItem(brand.name());
            item.setOnAction(e -> {
                filter.toggleBrand(brand.id(), item.isSelected());
                onChange.run();
            });
            brandMenu.getItems().add(item);
        }

        MenuButton button = new MenuButton("Filter by");
        button.getItems().addAll(
                new CustomMenuItem(minPrice, false),
                new CustomMenuItem(maxPrice, false),
                new SeparatorMenuItem(),
                inStock,
                brandMenu
        );
        return button;
    }

    private BigDecimal parse(String text) {
        if (text == null || text.isBlank()) return null;

        try {
            return new BigDecimal(text.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}