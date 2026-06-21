package com.example.music_school.services;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String save(MultipartFile file, String subFolder);

    Resource load(String filePath);

    void delete(String filePath);
}
