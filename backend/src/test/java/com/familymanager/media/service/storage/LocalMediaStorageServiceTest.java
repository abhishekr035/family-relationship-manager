package com.familymanager.media.service.storage;

import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.media.service.storage.LocalMediaStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalMediaStorageServiceTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void constructorCreatesStorageDirectory() {
        Path storageDirectory = temporaryDirectory.resolve("nested/media");
        new LocalMediaStorageService(storageDirectory.toString());
        assertTrue(Files.isDirectory(storageDirectory));
    }

    @Test
    void storeWritesFileAndLoadReturnsReadableResource() throws Exception {
        LocalMediaStorageService storage = new LocalMediaStorageService(temporaryDirectory.toString());
        byte[] content = new byte[]{1, 2, 3, 4};
        MockMultipartFile upload = new MockMultipartFile("file", "sample.bin", "application/octet-stream", content);

        storage.store("media-key", upload);
        Resource resource = storage.loadAsResource("media-key");

        assertTrue(resource.exists());
        assertTrue(resource.isReadable());
        try (var inputStream = resource.getInputStream()) {
            assertArrayEquals(content, inputStream.readAllBytes());
        }
    }

    @Test
    void storeReplacesExistingFileForSameStorageKey() throws Exception {
        LocalMediaStorageService storage = new LocalMediaStorageService(temporaryDirectory.toString());
        storage.store("media-key", new MockMultipartFile("file", "first.bin", null, new byte[]{1}));
        storage.store("media-key", new MockMultipartFile("file", "second.bin", null, new byte[]{2, 3}));

        assertArrayEquals(new byte[]{2, 3}, Files.readAllBytes(temporaryDirectory.resolve("media-key")));
    }

    @Test
    void loadMissingFileThrowsResourceNotFoundException() {
        LocalMediaStorageService storage = new LocalMediaStorageService(temporaryDirectory.toString());
        assertThrows(ResourceNotFoundException.class, () -> storage.loadAsResource("missing-key"));
    }

    @Test
    void deleteRemovesExistingFileAndIsSafeWhenFileDoesNotExist() throws Exception {
        LocalMediaStorageService storage = new LocalMediaStorageService(temporaryDirectory.toString());
        storage.store("media-key", new MockMultipartFile("file", "sample.bin", null, new byte[]{1}));

        storage.delete("media-key");
        storage.delete("media-key");

        assertFalse(Files.exists(temporaryDirectory.resolve("media-key")));
    }

    @Test
    void storageKeyCannotEscapeStorageDirectory() {
        LocalMediaStorageService storage = new LocalMediaStorageService(temporaryDirectory.toString());
        assertThrows(IllegalArgumentException.class, () -> storage.store("../outside.txt",
                new MockMultipartFile("file", "outside.txt", null, new byte[]{1})));
        assertThrows(IllegalArgumentException.class, () -> storage.loadAsResource("../outside.txt"));
        assertThrows(IllegalArgumentException.class, () -> storage.delete("../outside.txt"));
    }
}
