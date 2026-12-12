package org.example.orders.address;

import org.example.rest.RestClient;

import java.util.List;

public class RestAddressDao implements AddressDao {

    private final RestClient restClient;

    public RestAddressDao(RestClient restClient) {
        this.restClient = restClient;
    }

    private void validateId(Long id) {
        if (id == null || id <= 0)
            throw new IllegalArgumentException("Id must be positive");
    }

    @Override
    public Address create(Address address) {
        if (address == null)
            throw new IllegalArgumentException("Address cannot be null");

        return restClient.post("/addresses", address, Address.class);
    }

    @Override
    public Address findById(Long id) {
        validateId(id);

        return restClient.get("/addresses/" + id, Address.class);
    }

    @Override
    public List<Address> findByUserId(Long userId) {
        validateId(userId);

        return restClient.getList("/addresses/user/" + userId, Address.class);
    }

    @Override
    public List<Address> findActiveByUserId(Long userId) {
        validateId(userId);

        return restClient.getList("/addresses/user/" + userId + "/active", Address.class);
    }

    @Override
    public List<Address> findAll() {
        return restClient.getList("/addresses", Address.class);
    }

    @Override
    public void update(Address address) {
        if (address == null)
            throw new IllegalArgumentException("Address cannot be null");

        validateId(address.id());

        restClient.put("/addresses/" + address.id(), address);
    }

    @Override
    public void deactivate(Long id) {
        validateId(id);

        restClient.patch("/addresses/" + id + "/deactivate", null);
    }

    @Override
    public void reactivate(Long id) {
        validateId(id);

        restClient.patch("/addresses/" + id + "/reactivate", null);
    }
}
