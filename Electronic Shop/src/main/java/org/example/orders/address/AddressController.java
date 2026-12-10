package org.example.orders.address;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/addresses")
public class AddressController {

    private final AddressDao addressDao;

    public AddressController(AddressDao addressDao) {
        this.addressDao = addressDao;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Address create(@RequestBody Address address) {
        return addressDao.create(address);
    }

    @GetMapping("/{id}")
    public Address findById(@PathVariable Long id) {
        try {
            return addressDao.findById(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @GetMapping
    public List<Address> findAll() {
        return addressDao.findAll();
    }

    @GetMapping("/user/{userId}")
    public List<Address> findByUserId(@PathVariable Long userId) {
        return addressDao.findByUserId(userId);
    }

    @GetMapping("/user/{userId}/active")
    public List<Address> findActiveByUserId(@PathVariable Long userId) {
        return addressDao.findActiveByUserId(userId);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Long id, @RequestBody Address address) {
        try {
            addressDao.update(new Address(
                    id,
                    address.userId(),
                    address.street(),
                    address.houseNumber(),
                    address.city(),
                    address.postalCode(),
                    address.countryCode(),
                    address.active()
            ));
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
            addressDao.deactivate(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PatchMapping("/{id}/reactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reactivate(@PathVariable Long id) {
        try {
            addressDao.reactivate(id);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
