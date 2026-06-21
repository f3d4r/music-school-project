package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AdminCourseResponse {
    private Long id;
    private String title;
    private String description;
    private String subjectName;
    private String teacherName;
    private String teacherEmail;
    private int studentsCount;
}
