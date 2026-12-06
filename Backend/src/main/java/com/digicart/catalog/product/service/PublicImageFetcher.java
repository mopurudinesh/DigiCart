package com.digicart.catalog.product.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;

import org.springframework.stereotype.Component;

@Component
public class PublicImageFetcher {
    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public byte[] fetch(String imageUrl) {
        URI uri;
        try { uri = URI.create(imageUrl); }
        catch (RuntimeException exception) { throw new IllegalArgumentException("Image URL is invalid."); }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null
                || (uri.getPort() != -1 && uri.getPort() != 443) || uri.getHost().endsWith(".local")
                || uri.getHost().equalsIgnoreCase("localhost")) {
            throw new IllegalArgumentException("Image indexing only supports public HTTPS image links.");
        }

        try {
            InetAddress[] addresses = InetAddress.getAllByName(uri.getHost());
            if (addresses.length == 0 || Arrays.stream(addresses).anyMatch(address -> !isPublicAddress(address))) {
                throw new IllegalArgumentException("Image links must resolve to a public internet address.");
            }
            HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
                    .header("Accept", "image/jpeg,image/png,image/gif,image/bmp")
                    .header("User-Agent", "DigiCart-ImageIndexer/1.0")
                    .GET().build();
            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream body = response.body()) {
                if (response.statusCode() != 200) throw new IllegalArgumentException("The product image host did not return an image.");
                String contentType = response.headers().firstValue("Content-Type").orElse("").toLowerCase(java.util.Locale.ROOT);
                if (!contentType.startsWith("image/") || contentType.contains("svg")) {
                    throw new IllegalArgumentException("The product image URL does not contain a supported raster image.");
                }
                long declaredLength = response.headers().firstValueAsLong("Content-Length").orElse(-1L);
                if (declaredLength > MAX_BYTES) throw new IllegalArgumentException("Product images must be 5 MB or smaller to index.");
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int count;
                while ((count = body.read(buffer)) != -1) {
                    if (output.size() + count > MAX_BYTES) throw new IllegalArgumentException("Product images must be 5 MB or smaller to index.");
                    output.write(buffer, 0, count);
                }
                return output.toByteArray();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Image indexing was interrupted.", exception);
        } catch (java.io.IOException exception) {
            throw new IllegalArgumentException("The product image could not be fetched for indexing.", exception);
        }
    }

    private boolean isPublicAddress(InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                || address.isSiteLocalAddress() || address.isMulticastAddress()) return false;
        byte[] bytes = address.getAddress();
        if (address instanceof Inet4Address) {
            int first = bytes[0] & 255;
            int second = bytes[1] & 255;
            int third = bytes[2] & 255;
            return first != 0 && first != 10 && first != 127 && first < 224
                    && !(first == 100 && second >= 64 && second <= 127)
                    && !(first == 169 && second == 254)
                    && !(first == 172 && second >= 16 && second <= 31)
                    && !(first == 192 && (second == 0 || second == 168))
                    && !(first == 198 && (second == 18 || second == 19 || second == 51))
                    && !(first == 203 && second == 0 && third == 113);
        }
        if (address instanceof Inet6Address) {
            int first = bytes[0] & 255;
            int second = bytes[1] & 255;
            boolean uniqueLocal = (first & 0xfe) == 0xfc;
            boolean documentation = first == 0x20 && second == 0x01 && (bytes[2] & 255) == 0x0d && (bytes[3] & 255) == 0xb8;
            boolean mappedIpv4 = first == 0 && (bytes[10] & 255) == 0xff && (bytes[11] & 255) == 0xff;
            return !uniqueLocal && !documentation && !mappedIpv4;
        }
        return false;
    }
}
