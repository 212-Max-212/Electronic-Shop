package org.example.image;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/products/{productId}/images")
public class ImageController {

    private final imageDao imageDao;

    public ImageController(imageDao imageDao) {
        this.imageDao = imageDao;
    }

    @GetMapping
    public List<image> findByProductId(@PathVariable Long productId) {
        return imageDao.findByProductId(productId);
    }

    @GetMapping("/main")
    public image findMainByProductId(@PathVariable Long productId) {
        return imageDao.findMainByProductId(productId).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Main image not found for product: " + productId
        ));
    }

    @PutMapping("/{sortOrder}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@PathVariable Long productId, @PathVariable int sortOrder, @RequestBody image img) {
        if (img == null || !productId.equals(img.productId()) || sortOrder != img.sortOrder())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image data does not match the request path");

        imageDao.save(img);
    }

    @DeleteMapping("/{sortOrder}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long productId, @PathVariable int sortOrder) {
        imageDao.delete(productId, sortOrder);
    }
}
