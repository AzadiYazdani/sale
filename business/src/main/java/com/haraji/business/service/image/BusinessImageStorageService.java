
package com.haraji.business.service.image;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.UUID;

@Service
public class BusinessImageStorageService {

    private final Path storageDirectory;
    private final long maxFileSize;

    public BusinessImageStorageService(
            @Value("${app.file-storage.business-images-dir:uploads/business-images}") String storageDirectory,
            @Value("${app.file-storage.business-images-max-size:5242880}") long maxFileSize
    ) {
        if (maxFileSize <= 0) {
            throw new IllegalArgumentException("Maximum image file size must be greater than zero");
        }

        this.storageDirectory = Paths.get(storageDirectory).toAbsolutePath().normalize();
        this.maxFileSize = maxFileSize;

        try {
            Files.createDirectories(this.storageDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize business image storage", e);
        }
    }

    public StoredImage store(MultipartFile file) {
        validateFile(file);

        try {
            byte[] content = file.getBytes();

            if (content.length == 0 || content.length > maxFileSize) {
                throw new IllegalArgumentException("Invalid image file size");
            }

            String extension = detectImageExtension(content);
            String fileName = UUID.randomUUID() + extension;
            Path target = resolvePath(fileName);

            Files.write(target, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);

            String contentType = extension.equals(".png") ? "image/png" : "image/jpeg";

            return new StoredImage(fileName, file.getOriginalFilename(), contentType, content.length);

        } catch (IOException e) {
            throw new IllegalStateException("Could not store business image", e);
        }
    }

    public byte[] load(String fileName) {
        Path file = resolvePath(fileName);

        try {
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                throw new IllegalArgumentException("Image file not found");
            }

            return Files.readAllBytes(file);

        } catch (IOException e) {
            throw new IllegalStateException("Could not read business image", e);
        }
    }

    public void delete(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return;
        }

        Path file = resolvePath(fileName);

        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new IllegalStateException("Could not delete business image", e);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("Image file size exceeds the allowed limit");
        }
    }

    private String detectImageExtension(byte[] content) {
        if (content == null || content.length < 8) {
            throw new IllegalArgumentException("Invalid image file");
        }

        String extension;

        if (isPng(content)) {
            extension = ".png";
        } else if (isJpeg(content)) {
            extension = ".jpg";
        } else {
            throw new IllegalArgumentException("Only JPEG and PNG images are allowed");
        }

        try (ImageInputStream inputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Invalid image file");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(inputStream);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException("Invalid image file");
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(inputStream, true, true);

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0) {
                    throw new IllegalArgumentException("Invalid image dimensions");
                }

                if ((long) width * height > 40_000_000L) {
                    throw new IllegalArgumentException("Image dimensions exceed the allowed limit");
                }

                BufferedImage image = reader.read(0);

                if (image == null) {
                    throw new IllegalArgumentException("Invalid image file");
                }

                return extension;

            } finally {
                reader.dispose();
            }

        } catch (IOException e) {
            throw new IllegalArgumentException("Could not validate image file", e);
        }
    }

    private boolean isPng(byte[] content) {
        return content.length >= 8
                && (content[0] & 0xFF) == 0x89
                && content[1] == 0x50
                && content[2] == 0x4E
                && content[3] == 0x47
                && content[4] == 0x0D
                && content[5] == 0x0A
                && content[6] == 0x1A
                && content[7] == 0x0A;
    }

    private boolean isJpeg(byte[] content) {
        return content.length >= 3
                && (content[0] & 0xFF) == 0xFF
                && (content[1] & 0xFF) == 0xD8
                && (content[2] & 0xFF) == 0xFF;
    }

    private Path resolvePath(String fileName) {
        if (fileName == null || !fileName.matches(
                "[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}\\.(jpg|png)"
        )) {
            throw new IllegalArgumentException("Invalid image file name");
        }

        Path file = storageDirectory.resolve(fileName).normalize();

        if (!storageDirectory.equals(file.getParent())) {
            throw new IllegalArgumentException("Invalid image path");
        }

        return file;
    }

    public record StoredImage(
            String fileName,
            String originalFileName,
            String contentType,
            long fileSize
    ) {
    }
}
