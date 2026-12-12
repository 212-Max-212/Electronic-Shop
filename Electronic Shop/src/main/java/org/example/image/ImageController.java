package org.example.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/products/{productId}/images")
public class ImageController {

    private final ImageDao imageDao;

    private final Path imageDirectory;

    public ImageController(ImageDao imageDao, @Value("${app.images.directory}") String imageDirectory) {
        this.imageDao = imageDao;
        this.imageDirectory = Path.of(imageDirectory)
                .toAbsolutePath()
                .normalize();
    }

    @GetMapping
    public List<Image> findByProductId(@PathVariable Long productId) {
        return imageDao.findByProductId(productId);
    }

    @GetMapping("/main")
    public Image findMainByProductId(@PathVariable Long productId) {
        return imageDao
                .findMainByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Main image not found for product: " + productId)
                );
    }

    @PutMapping("/{sortOrder}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@PathVariable Long productId, @PathVariable int sortOrder, @RequestBody Image img) {
        if (img == null || !productId.equals(img.productId()) || sortOrder != img.sortOrder())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image data does not match the request path");

        try {
            imageDao.save(img);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/{sortOrder}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long productId, @PathVariable int sortOrder) {
        try {
            imageDao.delete(productId, sortOrder);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping("/{sortOrder}/file")
    public ResponseEntity<byte[]> getImage(@PathVariable Long productId, @PathVariable int sortOrder) {
        Image image = imageDao
                .findByProductId(productId)
                .stream()
                .filter(img -> img.sortOrder() == sortOrder)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));

        if (image.path() == null || image.path().isBlank())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image file path is missing");

        try {
            Path file = imageDirectory
                    .resolve(image.path())
                    .toAbsolutePath()
                    .normalize();

            if (!file.startsWith(imageDirectory))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            if (!Files.isRegularFile(file))
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image file not found");

            String contentType = Files.probeContentType(file);

            MediaType mediaType = contentType == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(contentType);

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(Files.readAllBytes(file));

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read image");
        }
    }
}
