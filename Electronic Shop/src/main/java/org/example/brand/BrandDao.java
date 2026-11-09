package org.example.brand;

import java.util.List;

public interface BrandDao {

    Brand create(Brand brand);

    Brand findById(Long id);

    Brand findByName(String name);

    List<Brand> findAll();

    void update(Brand Brand);

    void delete(Long id);
}
