package com.example.music_school.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class EventRequest {
    
    @NotBlank(message = "Название обязательно")
    @Size(max = 255, message = "Название не больше 255 символов")
    private String title;
    
    @NotBlank(message = "Описание обязательно")
    private String description;
    
    @NotNull(message = "Дата проведения обязательна")
    private LocalDateTime eventDate;
    
    @Size(max = 255, message = "Название локации не больше 255 символов")
    private String location;
    
    private String imagePath;
}
