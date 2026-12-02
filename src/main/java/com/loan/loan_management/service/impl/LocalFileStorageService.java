package com.loan.loan_management.service.impl;

import com.loan.loan_management.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class LocalFileStorageService implements FileStorageService {

    private final Path root;

    public LocalFileStorageService(@Value("${app.storage.location:./uploads}") String location) {
        this.root = Paths.get(location).toAbsolutePath().normalize();
    }

    @Override
    public String store(Long loanId, MultipartFile file) {
        try {
            Path loanDir = root.resolve(String.valueOf(loanId)).normalize();
            if (!loanDir.startsWith(root)) {
                throw new IllegalStateException("Invalid storage path");
            }
            Files.createDirectories(loanDir);

            // random name, so the client-supplied file name never touches the disk path
            Path target = loanDir.resolve(UUID.randomUUID().toString());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return target.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store file", e);
        }
    }
}
