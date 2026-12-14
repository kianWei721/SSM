package com.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Stores user files outside the executable web application. */
@Service
public class FileStorage {
    private final Path root;
    private static final Set<String> CONTRACT_TYPES = Set.of(".pdf", ".doc", ".docx");

    public FileStorage(@Value("${app.storage.root}") String root) {
        this.root = Path.of(root).toAbsolutePath().normalize();
    }

    public Path imageDirectory() { return root.resolve("images"); }
    private Path contractDirectory() { return root.resolve("contracts"); }

    public String storeImage(MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            byte[] header = input.readNBytes(12);
            String suffix;
            if (header.length >= 3 && (header[0] & 255) == 255 && (header[1] & 255) == 216 && (header[2] & 255) == 255) {
                suffix = ".jpg";
            } else if (header.length >= 8 && java.util.Arrays.equals(
                    java.util.Arrays.copyOf(header, 8), new byte[]{(byte)137,80,78,71,13,10,26,10})) {
                suffix = ".png";
            } else if (header.length >= 6 && new String(header, 0, 6, java.nio.charset.StandardCharsets.US_ASCII).matches("GIF8[79]a")) {
                suffix = ".gif";
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported image type");
            }
            return store(file, imageDirectory(), suffix);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Image storage failed", e);
        }
    }

    public String storeContract(MultipartFile file) {
        String name = file.getOriginalFilename();
        int dot = name == null ? -1 : name.lastIndexOf('.');
        String suffix = dot < 0 ? "" : name.substring(dot).toLowerCase(Locale.ROOT);
        if (!CONTRACT_TYPES.contains(suffix)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported contract type");
        }
        return store(file, contractDirectory(), suffix);
    }

    private String store(MultipartFile file, Path directory, String suffix) {
        if (file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Empty upload");
        String name = UUID.randomUUID() + suffix;
        Path target = directory.resolve(name);
        try {
            Files.createDirectories(directory);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target);
            }
            return name;
        } catch (IOException e) {
            try { Files.deleteIfExists(target); } catch (IOException ignored) {}
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "File storage failed", e);
        }
    }

    public Resource readContract(String name) {
        if (name == null || name.isBlank() || name.contains("/") || name.contains("\\") || name.contains("..")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid filename");
        }
        Path directory = contractDirectory();
        Path file = directory.resolve(name).normalize();
        if (!file.startsWith(directory) || !Files.isRegularFile(file, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new FileSystemResource(file);
    }
}
