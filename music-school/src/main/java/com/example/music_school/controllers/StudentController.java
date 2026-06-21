package com.example.music_school.controllers;

import org.springframework.web.bind.annotation.RestController;

import com.example.music_school.dto.CourseMaterialResponse;
import com.example.music_school.dto.CourseResponse;
import com.example.music_school.dto.GradeResponse;
import com.example.music_school.dto.StudentProfileResponse;
import com.example.music_school.services.CourseService;
import com.example.music_school.services.StudentService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final CourseService courseService;

    @GetMapping("/me")
    public StudentProfileResponse getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        return studentService.getProfile(email); 
    }

    @GetMapping("/grades")
    public Page<GradeResponse> getMyGrades(
            Authentication authentication,
            @RequestParam(required = false) Long subjectId,
            Pageable pageable) {
        String email = authentication.getName();
        return studentService.getGrades(email, subjectId, pageable);
    }

    @GetMapping("/courses")
    public Page<CourseResponse> getCourses(Authentication authentication, Pageable pageable) {
        String email = authentication.getName();
        return studentService.getCourses(email, pageable);
    }

    @GetMapping("/courses/{id}/materials")
    public List<CourseMaterialResponse> getCourseMaterials(
            Authentication authentication,
            @PathVariable Long id) {
        String email = authentication.getName();
        return courseService.getMaterialsForStudent(email, id);
    }
}