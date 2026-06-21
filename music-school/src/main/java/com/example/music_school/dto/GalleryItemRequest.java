package com.example.music_school.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GalleryItemRequest {
    
    @NotBlank(message = "Название обязательно")
    @Size(max = 255, message = "Название может содержать не больше 255 символов")
    private String title;
    
    private String description;
    
    @NotBlank(message = "Путь к картинке обязателен")
    private String imagePath;
}
