package com.example.music_school.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateGradeRequest {
    
    @NotNull(message = "ID студента обязателен")
    private Long studentId;
    
    @NotNull(message = "ID предмета обязателен")
    private Long subjectId;
    
    private Long lessonId;  
    
    @NotNull(message = "Оценка обязательна")
    @Min(value = 1, message = "Оценка должна быть от 1 до 5")
    @Max(value = 5, message = "Оценка должна быть от 1 до 5")
    private Integer value;
    
    private String comment;
}
