package org.example.rest;

import java.util.List;

public interface RestClient {

    <T> T get(String path, Class<T> responseType);

    <T> List<T> getList(String path, Class<T> elementType);

    <T> T post(String path, Object body, Class<T> responseType);

    void put(String path, Object body);

    void patch(String path, Object body);

    void delete(String path);
}
