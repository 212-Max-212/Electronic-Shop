package org.example.product;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductDao productDao;

    public ProductController(ProductDao productDao) {
        this.productDao = productDao;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody Product product) {
        if (product == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product cannot be null");

        try {
            return productDao.create(product);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Product findById(@PathVariable Long id) {
        try {
            return productDao.findById(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/by-name")
    public Product findByName(@RequestParam String name) {
        if (name == null || name.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product name cannot be empty");

        try {
            return productDao.findByName(name.trim());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/category/{categoryId}")
    public List<Product> findByCategory(@PathVariable Long categoryId) {
        return productDao.findByCategory(categoryId);
    }

    @GetMapping("/brand/{brandId}")
    public List<Product> findByBrand(@PathVariable Long brandId) {
        return productDao.findByBrand(brandId);
    }

    @GetMapping("/available")
    public List<Product> findAllAvailable() {
        return productDao.findAllAvailable();
    }

    @GetMapping("/price-range")
    public List<Product> findInPriceRange(@RequestParam BigDecimal lowerPrice, @RequestParam BigDecimal upperPrice) {
        if (lowerPrice == null || upperPrice == null
                || lowerPrice.compareTo(BigDecimal.ZERO) < 0
                || upperPrice.compareTo(BigDecimal.ZERO) < 0
                || lowerPrice.compareTo(upperPrice) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid price range");
        }

        try {
            return productDao.findInPriceRange(lowerPrice, upperPrice);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping
    public List<Product> findAll(@RequestParam(defaultValue = "24") int limit, @RequestParam(defaultValue = "0") int offset) {
        try {
            return productDao.findAll(limit, offset);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/count")
    public long countAll() {
        return productDao.countAll();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Long id, @RequestBody Product product) {
        if (product == null || !id.equals(product.id()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product ID does not match request path");

        try {
            productDao.update(product);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        try {
            productDao.deactivate(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PatchMapping("/{id}/reactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reactivate(@PathVariable Long id) {
        try {
            productDao.reactivate(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
