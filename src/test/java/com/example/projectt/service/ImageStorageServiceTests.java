package com.example.projectt.service;

import com.example.projectt.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageStorageServiceTests {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

    @TempDir
    Path dir;

    @Test
    void storesPictureAndDeletesItAgain() {
        ImageStorageService storage = new ImageStorageService(dir.toString());

        String url = storage.storeProductImage("SKU-1001", new MockMultipartFile("imageFile", "phone.png", "image/png", PNG));

        assertTrue(url.startsWith("/uploads/products/sku-1001-") && url.endsWith(".png"));
        Path file = dir.resolve("products").resolve(url.substring("/uploads/products/".length()));
        assertTrue(Files.exists(file));

        storage.deleteIfUploaded(url);
        assertFalse(Files.exists(file));
    }

    @Test
    void rejectsFilesThatAreNotPictures() {
        ImageStorageService storage = new ImageStorageService(dir.toString());
        // a script renamed to .jpg is still refused: the type is checked by the file content
        var fake = new MockMultipartFile("imageFile", "photo.jpg", "image/jpeg", "<script>alert(1)</script>".getBytes());
        assertThrows(BusinessRuleException.class, () -> storage.storeProductImage("SKU-1", fake));
        assertThrows(BusinessRuleException.class, () -> storage.storeProductImage("SKU-1",
                new MockMultipartFile("imageFile", new byte[0])));
    }

    @Test
    void neverDeletesFilesOutsideTheUploadFolder() throws Exception {
        ImageStorageService storage = new ImageStorageService(dir.toString());
        Path outside = Files.writeString(dir.resolve("keep.txt"), "important");
        storage.deleteIfUploaded("/uploads/products/../keep.txt");
        storage.deleteIfUploaded("https://example.com/a.png");
        assertTrue(Files.exists(outside));
    }
}
