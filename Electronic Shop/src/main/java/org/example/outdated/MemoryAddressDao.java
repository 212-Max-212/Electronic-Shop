package org.example.outdated;

import org.example.orders.address.Address;
import org.example.orders.address.AddressDao;

import java.util.*;

public class MemoryAddressDao implements AddressDao {

    private final Map<Long, Address> addresses = new HashMap<>();
    private long sequence = 0;

    @Override
    public Address create(Address address) {
        if (address.id() != null && address.id() != 0L)
            throw new IllegalArgumentException("Address already exists");

        Address created = address.withId(++sequence);
        addresses.put(created.id(), created);

        return created;
    }

    @Override
    public Address findById(Long id) {
        Address address = addresses.get(id);

        if (address == null)
            throw new NoSuchElementException(
                    "Address with id: " + id + " not found"
            );

        return address;
    }

    @Override
    public List<Address> findByUserId(Long userId) {
        return addresses.values()
                .stream()
                .filter(address -> address.userId().equals(userId))
                .toList();
    }

    @Override
    public List<Address> findActiveByUserId(Long userId) {
        return addresses.values()
                .stream()
                .filter(address -> address.userId().equals(userId))
                .filter(Address::active)
                .toList();
    }

    @Override
    public List<Address> findAll() {
        return List.copyOf(addresses.values());
    }

    @Override
    public void update(Address address) {
        if (address.id() == null || !addresses.containsKey(address.id()))
            throw new NoSuchElementException(
                    "Address with id: " + address.id() + " not found"
            );

        addresses.put(address.id(), address);
    }

    @Override
    public void deactivate(Long id) {
        Address address = findById(id);
        update(address.withActive(false));
    }

    @Override
    public void reactivate(Long id) {
        Address address = findById(id);
        update(address.withActive(true));
    }
}
