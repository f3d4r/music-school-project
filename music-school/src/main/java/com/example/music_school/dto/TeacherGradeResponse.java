package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class TeacherGradeResponse {
    
    private Long id;
    private String studentName;      
    private String subjectName;      
    private String courseName;       
    private Integer value;           
    private String comment;          
    private LocalDateTime createdAt; 
    private String lessonInfo;       
}
