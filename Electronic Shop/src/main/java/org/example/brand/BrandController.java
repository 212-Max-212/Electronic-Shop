package org.example.brand;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/brands")
public class BrandController {

    private final BrandDao brandDao;

    public BrandController(BrandDao brandDao) {
        this.brandDao = brandDao;
    }

    @GetMapping
    public List<Brand> findAll() {
        return brandDao.findAll();
    }

    @GetMapping("/{id}")
    public Brand findById(@PathVariable Long id) {
        return brandDao.findById(id);
    }

    @PostMapping
    public Brand create(@RequestBody Brand brand) {
        return brandDao.create(brand);
    }

    @PutMapping("/{id}")
    public void update(@PathVariable Long id, @RequestBody Brand brand) {
        brandDao.update(new Brand(id, brand.name()));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        brandDao.delete(id);
    }
}
