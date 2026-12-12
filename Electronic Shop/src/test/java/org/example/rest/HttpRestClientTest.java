package org.example.rest;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class HttpRestClientTest {

    private HttpServer server;
    private HttpRestClient client;
    private final AtomicReference<String> requestMethod = new AtomicReference<>();
    private final AtomicReference<String> requestPath = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();
    private final AtomicReference<String> requestContentType = new AtomicReference<>();

    record TestDto(Long id, String name) {
    }

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);

        server.createContext("/", exchange -> {
            requestMethod.set(exchange.getRequestMethod());
            requestPath.set(exchange.getRequestURI().toString());
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            requestContentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            int status = 200;
            String response = "";

            if (path.equals("/item") && method.equals("GET")) {
                response = """
                        {"id":1,"name":"Phone"}
                        """;
            } else if (path.equals("/items") && method.equals("GET")) {
                response = """
                        [{"id":1,"name":"Phone"},{"id":2,"name":"Laptop"}]
                        """;
            } else if (path.equals("/empty") && method.equals("GET")) {
                response = "";
            } else if (path.equals("/not-found")) {
                status = 404;
                response = "Not found";
            } else if (path.equals("/error")) {
                status = 500;
                response = "Internal server error";
            } else if (path.equals("/created") && method.equals("POST")) {
                status = 201;
                response = """
                        {"id":3,"name":"Tablet"}
                        """;
            } else if (path.equals("/no-content")) {
                status = 204;
            }

            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

            if (status == 204) {
                exchange.sendResponseHeaders(status, -1);
            } else {
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(status, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
            exchange.close();
        });

        server.start();
        client = new HttpRestClient("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void constructorRejectsNullAddress() {
        assertThrows(IllegalArgumentException.class, () -> new HttpRestClient(null));
    }

    @Test
    void constructorRejectsBlankAddress() {
        assertThrows(IllegalArgumentException.class, () -> new HttpRestClient("   "));
    }

    @Test
    void getReturnsDeserializedObject() {
        TestDto result = client.get("/item", TestDto.class);

        assertEquals(new TestDto(1L, "Phone"), result);
        assertEquals("GET", requestMethod.get());
        assertEquals("/item", requestPath.get());
    }

    @Test
    void getListReturnsDeserializedList() {
        List<TestDto> result = client.getList("/items", TestDto.class);

        assertEquals(2, result.size());
        assertEquals(new TestDto(1L, "Phone"), result.get(0));
        assertEquals(new TestDto(2L, "Laptop"), result.get(1));
    }

    @Test
    void getReturnsNullForEmptyResponse() {
        TestDto result = client.get("/empty", TestDto.class);
        assertNull(result);
    }

    @Test
    void postSendsJsonAndReturnsCreatedObject() {
        TestDto body = new TestDto(3L, "Tablet");
        TestDto result = client.post("/created", body, TestDto.class);

        assertEquals(body, result);
        assertEquals("POST", requestMethod.get());
        assertEquals("/created", requestPath.get());
        assertTrue(requestBody.get().contains("\"name\":\"Tablet\""));
        assertEquals("application/json", requestContentType.get());
    }

    @Test
    void putSendsJson() {
        TestDto body = new TestDto(1L, "Updated Phone");

        client.put("/no-content", body);

        assertEquals("PUT", requestMethod.get());
        assertEquals("/no-content", requestPath.get());
        assertTrue(requestBody.get().contains("\"name\":\"Updated Phone\""));
        assertEquals("application/json", requestContentType.get());
    }

    @Test
    void patchSendsJson() {
        TestDto body = new TestDto(1L, "Patched Phone");
        client.patch("/no-content", body);

        assertEquals("PATCH", requestMethod.get());
        assertEquals("/no-content", requestPath.get());
        assertTrue(requestBody.get().contains("\"name\":\"Patched Phone\""));
        assertEquals("application/json", requestContentType.get());
    }

    @Test
    void patchSupportsNullBody() {
        client.patch("/no-content", null);

        assertEquals("PATCH", requestMethod.get());
        assertEquals("", requestBody.get());
    }

    @Test
    void deleteSendsDeleteRequest() {
        client.delete("/no-content");

        assertEquals("DELETE", requestMethod.get());
        assertEquals("/no-content", requestPath.get());
    }

    @Test
    void getThrowsNoSuchElementExceptionFor404() {
        assertThrows(java.util.NoSuchElementException.class, () -> client.get("/not-found", TestDto.class));
    }

    @Test
    void getThrowsRuntimeExceptionForServerError() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> client.get("/error", TestDto.class));
        assertTrue(exception.getMessage().contains("500"));
    }

    @Test
    void getListThrowsNoSuchElementExceptionFor404() {
        assertThrows(java.util.NoSuchElementException.class, () -> client.getList("/not-found", TestDto.class));
    }

    @Test
    void putThrowsRuntimeExceptionForServerError() {
        assertThrows(RuntimeException.class, () -> client.put("/error", new TestDto(1L, "Phone")));
    }

    @Test
    void patchThrowsRuntimeExceptionForServerError() {
        assertThrows(RuntimeException.class, () -> client.patch("/error", null));
    }

    @Test
    void deleteThrowsRuntimeExceptionForServerError() {
        assertThrows(RuntimeException.class, () -> client.delete("/error"));
    }

    @Test
    void removesTrailingSlashesFromBaseUrl() {
        HttpRestClient clientWithTrailingSlash = new HttpRestClient(
                "http://localhost:" + server.getAddress().getPort() + "///"
        );

        TestDto result = clientWithTrailingSlash.get("/item", TestDto.class);
        assertEquals(new TestDto(1L, "Phone"), result);
    }
}
