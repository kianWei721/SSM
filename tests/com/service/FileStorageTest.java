package com.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.Path;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {
    @TempDir Path directory;

    @Test void rejectsNonImageContentAndUnsafeContractPath() {
        FileStorage storage = new FileStorage(directory.toString());
        assertThrows(ResponseStatusException.class,
            () -> storage.storeImage(new MockMultipartFile("file", "bad.jpg", "image/jpeg", new byte[]{1,2,3})));
        assertThrows(ResponseStatusException.class, () -> storage.readContract("../secret"));
    }

    @Test void storesImageWithGeneratedNameOutsideWebroot() {
        FileStorage storage = new FileStorage(directory.toString());
        String name = storage.storeImage(new MockMultipartFile("file", "../bad.jsp", "image/png",
            new byte[]{(byte)137,80,78,71,13,10,26,10,1}));
        assertTrue(name.endsWith(".png"));
        assertTrue(Files.isRegularFile(directory.resolve("images").resolve(name)));
        assertFalse(name.contains("bad"));
    }
}
