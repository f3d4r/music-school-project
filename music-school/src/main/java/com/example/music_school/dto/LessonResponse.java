package com.example.music_school.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LessonResponse {
    private Long id;
    private String subjectName;
    private String teacherName;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private String classroom;
    private String type;
}
