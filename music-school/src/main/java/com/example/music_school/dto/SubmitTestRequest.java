package com.example.music_school.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class SubmitTestRequest {

    @NotNull(message = "Ответы обязательны")
    private Map<Long, List<Long>> answers;
}
