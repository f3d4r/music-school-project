package com.example.music_school.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateTestRequest {

    @NotBlank(message = "Название теста обязательно")
    @Size(max = 200)
    private String title;

    @NotNull(message = "ID курса обязателен")
    private Long courseId;

    @PositiveOrZero(message = "Время должно быть >= 0")
    private int timeLimitMinutes;

    @NotNull(message = "Вопросы обязательны")
    @Size(min = 1, message = "Тест должен содержать хотя бы 1 вопрос")
    @Valid
    private List<QuestionDto> questions;

    @Getter
    @Setter
    public static class QuestionDto {

        @NotBlank(message = "Текст вопроса обязателен")
        private String text;

        @NotNull(message = "Тип вопроса обязателен")
        private String type;

        @NotNull(message = "Варианты ответов обязательны")
        @Size(min = 2, message = "Должно быть минимум 2 варианта")
        @Valid
        private List<AnswerOptionDto> options;
    }

    @Getter
    @Setter
    public static class AnswerOptionDto {

        @NotBlank(message = "Текст варианта обязателен")
        private String text;

        private boolean correct;
    }
}
