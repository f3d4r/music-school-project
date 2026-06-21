package com.example.music_school.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class EventResponse {
    
    private Long id;
    private String title;
    private String description;
    private LocalDateTime eventDate;
    private String location;
    private String imagePath;
    private String authorName;
    private LocalDateTime createdAt;
}
