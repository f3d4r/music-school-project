package com.example.music_school.services;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class LocalFileStorageService implements FileStorageService {

    private static final long MAX_FILE_SIZE = 1024 * 1024 * 1024; 
    
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
        
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "text/plain",
        
        "image/jpeg",
        "image/png",
        "image/gif",
        "image/webp",
        "image/svg+xml",
        
        "audio/mpeg",
        "audio/mp3",
        "audio/wav",
        "audio/x-wav",
        "audio/ogg",
        "audio/mp4",
        "audio/aac",
        "audio/x-m4a",
        
        "video/mp4",
        "video/webm",
        "video/quicktime",
        "video/x-matroska"
    );

    private final Path uploadDir;

    public LocalFileStorageService(@Value("${app.upload.dir}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(uploadDir);
            log.info("Папка для загрузок: {}", uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать папку для загрузок: " + uploadDir, e);
        }
    }

    @Override
    public String save(MultipartFile file, String subFolder) {
        validateFile(file);

        try {
            
            Path targetDir = uploadDir.resolve(subFolder).normalize();
            Files.createDirectories(targetDir);

            String extension = getExtension(file.getOriginalFilename());
            String uniqueName = UUID.randomUUID() + extension;

            Path target = targetDir.resolve(uniqueName);
            
            if (!target.startsWith(uploadDir)) {
                throw new IllegalArgumentException("Недопустимый путь к файлу");
            }

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            
            log.info("Файл сохранён: {}", target);

            return "/uploads/" + subFolder + "/" + uniqueName;
            
        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения файла: " + e.getMessage(), e);
        }
    }

    @Override
    public Resource load(String filePath) {
        try {
            
            String relativePath = filePath.startsWith("/uploads/") 
                ? filePath.substring("/uploads/".length())
                : filePath;

            Path file = uploadDir.resolve(relativePath).normalize();

            if (!file.startsWith(uploadDir)) {
                throw new IllegalArgumentException("Недопустимый путь к файлу");
            }

            Resource resource = new UrlResource(file.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("Файл не найден: " + filePath);
            }

            return resource;
            
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Некорректный путь к файлу: " + filePath, e);
        }
    }

    @Override
    public void delete(String filePath) {
        try {
            String relativePath = filePath.startsWith("/uploads/") 
                ? filePath.substring("/uploads/".length())
                : filePath;

            Path file = uploadDir.resolve(relativePath).normalize();

            if (!file.startsWith(uploadDir)) {
                throw new IllegalArgumentException("Недопустимый путь к файлу");
            }

            boolean deleted = Files.deleteIfExists(file);
            if (deleted) {
                log.info("Файл удалён: {}", file);
            } else {
                log.warn("Файл не найден при удалении: {}", file);
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Ошибка удаления файла: " + filePath, e);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Файл пустой");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                "Файл слишком большой. Максимум: " + (MAX_FILE_SIZE / 1024 / 1024) + " MB"
            );
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Недопустимый тип файла: " + contentType);
        }
    }

    private String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex >= 0) ? filename.substring(dotIndex) : "";
    }
}
