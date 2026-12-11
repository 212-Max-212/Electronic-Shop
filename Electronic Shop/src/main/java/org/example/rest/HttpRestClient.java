package org.example.rest;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;

public class HttpRestClient implements RestClient {

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public HttpRestClient(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank())
            throw new IllegalArgumentException("Server address cannot be empty");

        this.baseUrl = baseUrl.replaceAll("/+$", "");

        this.httpClient = HttpClient
                .newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    private HttpRequest.Builder requestBuilder(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(REQUEST_TIMEOUT);
    }

    @Override
    public <T> T get(String path, Class<T> responseType) {
        HttpRequest request = requestBuilder(path)
                .GET()
                .build();

        return send(request, responseType);
    }

    @Override
    public <T> List<T> getList(String path, Class<T> elementType) {
        HttpRequest request = requestBuilder(path)
                .GET()
                .build();

        HttpResponse<String> response = execute(request);

        try {
            JavaType listType = objectMapper
                    .getTypeFactory()
                    .constructCollectionType(List.class, elementType);

            return objectMapper.readValue(response.body(), listType);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize response", e);
        }
    }

    @Override
    public <T> T post(String path, Object body, Class<T> responseType) {
        HttpRequest request = createRequest(path, "POST", body);

        return send(request, responseType);
    }

    @Override
    public void put(String path, Object body) {
        HttpRequest request = createRequest(path, "PUT", body);

        execute(request);
    }

    @Override
    public void patch(String path, Object body) {
        HttpRequest.BodyPublisher publisher;

        try {
            publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(
                    objectMapper.writeValueAsString(body)
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize PATCH request", e);
        }

        HttpRequest request = requestBuilder(path)
                .header("Content-Type", "application/json")
                .method("PATCH", publisher)
                .build();

        execute(request);
    }

    @Override
    public void delete(String path) {
        HttpRequest request = requestBuilder(path)
                .DELETE()
                .build();

        execute(request);
    }

    private HttpRequest createRequest(String path, String method, Object body) {
        try {
            String json = objectMapper.writeValueAsString(body);

            return requestBuilder(path)
                    .header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json))
                    .build();

        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize request", e);
        }
    }

    private <T> T send(HttpRequest request, Class<T> responseType) {
        HttpResponse<String> response = execute(request);

        if (response.body().isBlank()) return null;

        try {
            return objectMapper.readValue(response.body(), responseType);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize response", e);
        }
    }

    private HttpResponse<String> execute(HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status == 404)
                throw new NoSuchElementException("Resource not found");
            if (status < 200 || status >= 300)
                throw new RuntimeException("HTTP error: " + status + ", " + response.body());

            return response;
        } catch (IOException e) {
            throw new RuntimeException("REST request failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("REST request interrupted", e);
        }
    }
}
