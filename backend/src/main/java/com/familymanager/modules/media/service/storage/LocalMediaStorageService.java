package com.familymanager.modules.media.service.storage;

import com.familymanager.common.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class LocalMediaStorageService implements MediaStorageService {

    private final Path storageLocation;

    public LocalMediaStorageService(
            @Value("${app.media.storage-dir:./storage/media}")
            String storageDirectory
    ) {
        this.storageLocation = Path.of(storageDirectory)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(this.storageLocation);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not initialize media storage directory",
                    exception
            );
        }
    }

    @Override
    public void store(String storageKey, MultipartFile file) {
        Path destination = resolvePath(storageKey);

        try {
            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not store uploaded file",
                    exception
            );
        }
    }

    @Override
    public Resource loadAsResource(String storageKey) {
        Path file = resolvePath(storageKey);

        try {
            Resource resource = new UrlResource(file.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            }

            throw new ResourceNotFoundException("Media file not found");
        } catch (IOException exception) {
            throw new ResourceNotFoundException("Media file not found");
        }
    }

    @Override
    public void delete(String storageKey) {
        Path file = resolvePath(storageKey);

        try {
            Files.deleteIfExists(file);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not delete stored media file",
                    exception
            );
        }
    }

    private Path resolvePath(String storageKey) {
        Path destination = storageLocation.resolve(storageKey)
                .normalize();

        if (!destination.startsWith(storageLocation)) {
            throw new IllegalArgumentException("Invalid storage key");
        }

        return destination;
    }
}