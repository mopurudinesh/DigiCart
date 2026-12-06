package com.digicart.catalog.product.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.stereotype.Component;

@Component
public class ProductPerceptualHash {
    private static final int MAX_DIMENSION = 4096;
    private static final long MAX_PIXELS = 16_777_216L;
    private static final int HASH_SIZE = 8;
    private static final int DCT_SIZE = 32;

    public String fromBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) throw new IllegalArgumentException("Choose a JPG or PNG product photo.");
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (input == null) throw new IllegalArgumentException("This image file could not be read. Choose a JPG or PNG photo.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException("This image format is not supported. Choose a JPG or PNG photo.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > MAX_DIMENSION || height > MAX_DIMENSION
                        || (long) width * height > MAX_PIXELS) {
                    throw new IllegalArgumentException("The image is too large to process. Use an image up to 4096 × 4096 pixels.");
                }
                BufferedImage image = reader.read(0);
                if (image == null) throw new IllegalArgumentException("This image file could not be decoded.");
                return hash(image);
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException("This image file could not be decoded.", exception);
        }
    }

    private String hash(BufferedImage source) {
        BufferedImage scaled = new BufferedImage(DCT_SIZE, DCT_SIZE, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D graphics = scaled.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(source, 0, 0, DCT_SIZE, DCT_SIZE, null);
        } finally {
            graphics.dispose();
        }

        double[][] pixels = new double[DCT_SIZE][DCT_SIZE];
        for (int y = 0; y < DCT_SIZE; y++) {
            for (int x = 0; x < DCT_SIZE; x++) pixels[y][x] = scaled.getRaster().getSample(x, y, 0);
        }

        double[][] lowFrequency = new double[HASH_SIZE][HASH_SIZE];
        double xScale = Math.PI / DCT_SIZE;
        for (int v = 0; v < HASH_SIZE; v++) {
            double cv = v == 0 ? 1.0 / Math.sqrt(2) : 1;
            for (int u = 0; u < HASH_SIZE; u++) {
                double cu = u == 0 ? 1.0 / Math.sqrt(2) : 1;
                double total = 0;
                for (int y = 0; y < DCT_SIZE; y++) {
                    double vertical = Math.cos((2 * y + 1) * v * xScale / 2);
                    for (int x = 0; x < DCT_SIZE; x++) {
                        total += pixels[y][x] * Math.cos((2 * x + 1) * u * xScale / 2) * vertical;
                    }
                }
                lowFrequency[v][u] = cu * cv * total;
            }
        }

        double[] ac = new double[HASH_SIZE * HASH_SIZE - 1];
        int position = 0;
        for (int y = 0; y < HASH_SIZE; y++) {
            for (int x = 0; x < HASH_SIZE; x++) if (x != 0 || y != 0) ac[position++] = lowFrequency[y][x];
        }
        Arrays.sort(ac);
        double median = ac[ac.length / 2];
        long bits = 0;
        for (int y = 0; y < HASH_SIZE; y++) {
            for (int x = 0; x < HASH_SIZE; x++) {
                bits = (bits << 1) | ((x != 0 || y != 0) && lowFrequency[y][x] >= median ? 1L : 0L);
            }
        }
        return String.format(java.util.Locale.ROOT, "%016x", bits);
    }

    public static int hammingDistance(String first, String second) {
        return Long.bitCount(Long.parseUnsignedLong(first, 16) ^ Long.parseUnsignedLong(second, 16));
    }
}
