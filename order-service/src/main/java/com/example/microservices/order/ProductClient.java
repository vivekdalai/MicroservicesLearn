package com.example.microservices.order;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ProductClient {

    private static final Logger LOG = LoggerFactory.getLogger(ProductClient.class);

    private final URI productBaseUrl;

    public ProductClient(@Value("${product.service.base-url}") URI productBaseUrl) {
        this.productBaseUrl = productBaseUrl;
    }

    public String fetchProduct(long id) {
        URI productUri = productBaseUrl.resolve("/products/" + id);
        HttpURLConnection connection = null;

        try {
            connection = (HttpURLConnection) productUri.toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(2_000);
            connection.setReadTimeout(2_000);
            connection.setInstanceFollowRedirects(false);

            LOG.debug("Calling Product service for product {}", id);
            int status = connection.getResponseCode();
            if (status == HttpURLConnection.HTTP_NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
            }
            if (status != HttpURLConnection.HTTP_OK) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Product service returned HTTP " + status);
            }

            try (InputStream body = connection.getInputStream()) {
                return new String(body.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (SocketTimeoutException exception) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Product service timed out", exception);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not read from Product service", exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
