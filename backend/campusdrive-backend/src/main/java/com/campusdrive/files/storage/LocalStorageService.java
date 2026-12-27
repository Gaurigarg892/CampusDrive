package com.campusdrive.files.storage;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {

    private final Path root = Path.of("uploads");

    @Override
    public String upload(MultipartFile file) {
        try {
            Files.createDirectories(root);

            String storageKey = UUID.randomUUID().toString();

            Files.copy(
                    file.getInputStream(),
                    root.resolve(storageKey)
            );

            return storageKey;

        } catch (IOException e) {
            throw new RuntimeException("File upload failed", e);
        }
    }

    @Override
    public byte[] download(String storageKey) {
        try {
            return Files.readAllBytes(root.resolve(storageKey));

        } catch (IOException e) {
            throw new RuntimeException("File download failed", e);
        }
    }

    @Override
    public void delete(String storageKey) {
        try {
            Files.deleteIfExists(root.resolve(storageKey));

        } catch (IOException e) {
            throw new RuntimeException("File deletion failed", e);
        }
    }
}