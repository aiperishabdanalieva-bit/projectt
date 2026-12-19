package com.example.projectt.service;

import com.example.projectt.exception.BusinessRuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

/**
 * Saves product photos uploaded in the admin panel into a folder on disk
 * ({@code store.upload-dir}, by default {@code ./uploads}). The site serves that folder at {@code /uploads/**}.
 */
@Service
public class ImageStorageService {

    public static final String URL_PREFIX = "/uploads/products/";
    public static final long MAX_SIZE = 5L * 1024 * 1024;

    private final Path productDir;

    public ImageStorageService(@Value("${store.upload-dir:uploads}") String uploadDir) {
        this.productDir = Path.of(uploadDir).toAbsolutePath().normalize().resolve("products");
    }

    /** Root folder that is published at /uploads/. */
    public Path getUploadRoot() {
        return productDir.getParent();
    }

    /**
     * Checks that the file really is a JPEG, PNG, WebP or GIF picture (by its first bytes, not by its name),
     * stores it under a new unique name and returns the URL to put into {@code Product.imageUrl}.
     */
    public String storeProductImage(String productId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("The photo file is empty");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessRuleException("The photo is too large: max 5 MB");
        }
        try {
            byte[] head = new byte[12];
            int read;
            try (InputStream in = file.getInputStream()) {
                read = in.readNBytes(head, 0, head.length);
            }
            String ext = detectExtension(Arrays.copyOf(head, read));
            if (ext == null) {
                throw new BusinessRuleException("Only JPG, PNG, WebP or GIF pictures can be uploaded");
            }
            String base = productId == null ? "product" : productId.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-]", "");
            String name = (base.isEmpty() ? "product" : base) + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;

            Files.createDirectories(productDir);
            Path target = productDir.resolve(name);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return URL_PREFIX + name;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the photo", e);
        }
    }

    /** Deletes a photo that was uploaded here earlier. External URLs and unknown paths are ignored. */
    public void deleteIfUploaded(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith(URL_PREFIX)) {
            return;
        }
        Path file = productDir.resolve(imageUrl.substring(URL_PREFIX.length())).normalize();
        if (!file.getParent().equals(productDir)) {
            return; // never leave the upload folder
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
            // the old picture stays on disk; not a reason to fail the request
        }
    }

    static String detectExtension(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "png";
        }
        if (b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') {
            return "gif";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
