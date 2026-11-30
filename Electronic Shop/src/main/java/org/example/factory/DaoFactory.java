package org.example.factory;

import org.example.product.MemoryProductDao;
import org.example.product.ProductDao;

public enum DaoFactory {
    FACTORY;

    private ProductDao productDao;

    public ProductDao getProductDao() {
        if (productDao != null) return productDao;
        return new MemoryProductDao();
    }
}
