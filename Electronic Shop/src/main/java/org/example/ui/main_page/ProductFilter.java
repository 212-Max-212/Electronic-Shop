package org.example.ui.main_page;

import lombok.Setter;
import org.example.product.Product;

import java.math.BigDecimal;
import java.util.*;

public class ProductFilter {

    private final Set<Long> categoryIds = new HashSet<>();   // порожньо = всі
    private final Set<Long> brandIds = new HashSet<>();

    private String query = "";

    @Setter
    private String sort;

    @Setter
    private boolean inStockOnly;

    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    public void setCategoryIds(Set<Long> ids) {
        categoryIds.clear();
        categoryIds.addAll(ids);
    }

    public void toggleBrand(Long id, boolean selected) {
        if (selected) brandIds.add(id);
        else brandIds.remove(id);
    }

    public void setQuery(String query) {
        this.query = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }

    public void setPriceRange(BigDecimal min, BigDecimal max) {
        minPrice = min;
        maxPrice = max;
    }

    public List<Product> apply(List<Product> products) {
        var stream = products.stream()
                .filter(p -> categoryIds.isEmpty() || categoryIds.contains(p.categoryId()))
                .filter(p -> brandIds.isEmpty() || brandIds.contains(p.brandId()))
                .filter(p -> !inStockOnly || p.stock() > 0)
                .filter(p -> minPrice == null || p.price() != null && p.price().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.price() != null && p.price().compareTo(maxPrice) <= 0)
                .filter(this::matchesQuery);

        Comparator<Product> comparator = comparator();
        return comparator == null ? stream.toList() : stream.sorted(comparator).toList();
    }

    private boolean matchesQuery(Product p) {
        return query.isEmpty()
                || contains(p.name())
                || contains(p.model())
                || contains(p.description());
    }

    private boolean contains(String value) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private Comparator<Product> comparator() {
        if (sort == null) return null;

        return switch (sort) {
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
    }
}