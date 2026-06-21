package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SubjectResponse {
    private Long id;
    private String name;
    private String description;
}
