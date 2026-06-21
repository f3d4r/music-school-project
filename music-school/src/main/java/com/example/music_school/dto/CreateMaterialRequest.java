package com.example.music_school.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMaterialRequest {
    
    @NotBlank(message = "Название материала обязательно")
    @Size(max = 200, message = "Название не должно превышать 200 символов")
    private String title;

    @Size(max = 50000, message = "Текст не должен превышать 50000 символов")
    private String text;

    @PositiveOrZero(message = "Порядок должен быть >= 0")
    private int orderIndex;
}
