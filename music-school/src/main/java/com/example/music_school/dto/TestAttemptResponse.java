package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class TestAttemptResponse {

    private Long id;
    private Long testId;
    private String testTitle;
    private String studentName;
    private int score;              
    private Integer teacherGrade;   
    private LocalDateTime createdAt;
}
