package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class TestResponse {

    private Long id;
    private String title;
    private Long courseId;
    private String courseName;
    private int timeLimitMinutes;
    private int questionCount;
    private List<QuestionResponse> questions;

    @Getter
    @Setter
    @AllArgsConstructor
    public static class QuestionResponse {
        private Long id;
        private String text;
        private String type;
        private List<OptionResponse> options;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class OptionResponse {
        private Long id;
        private String text;
    }
}
