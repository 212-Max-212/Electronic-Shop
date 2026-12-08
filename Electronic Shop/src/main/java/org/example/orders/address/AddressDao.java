package org.example.orders.address;

import java.util.List;

public interface AddressDao {

    Address create(Address address);

    Address findById(Long id);

    List<Address> findByUserId(Long userId);

    List<Address> findActiveByUserId(Long userId);

    List<Address> findAll();

    void update(Address address);

    void deactivate(Long id);

    void reactivate(Long id);
}
