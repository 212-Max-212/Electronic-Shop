package org.example.ui.product_card;

import org.example.product.Product;
import org.example.product.ProductDao;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.Instant;

public class ProductFileLoader {

    public void load(String resourcePath, ProductDao dao) throws IOException {
        InputStream stream = getClass().getResourceAsStream(resourcePath);

        if (stream == null) {
            throw new IOException("File not found: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream))) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split("\\|", -1);

                if (fields.length != 10) {
                    throw new IOException("Invalid product data: " + line);
                }

                Product product = new Product(
                        null,
                        fields[0],
                        fields[1],
                        fields[2],
                        new BigDecimal(fields[3]),
                        Integer.parseInt(fields[4]),
                        fields[5],
                        Long.parseLong(fields[6]),
                        Long.parseLong(fields[7]),
                        Boolean.parseBoolean(fields[8]),
                        Instant.parse(fields[9])
                );

                dao.create(product);
            }
        }
    }
}
