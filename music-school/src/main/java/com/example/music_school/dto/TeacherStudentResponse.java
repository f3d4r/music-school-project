package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TeacherStudentResponse {
    
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
}
