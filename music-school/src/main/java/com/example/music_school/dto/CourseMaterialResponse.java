package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CourseMaterialResponse {
    
    private Long id;
    private Long courseId;
    private String title;
    private String text;
    private String filePath;     
    private int orderIndex;
}
