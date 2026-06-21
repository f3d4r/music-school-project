package com.example.music_school.controllers;

import com.example.music_school.dto.CourseMaterialResponse;
import com.example.music_school.dto.CourseResponse;
import com.example.music_school.dto.CreateCourseGradeRequest;
import com.example.music_school.dto.CreateCourseRequest;
import com.example.music_school.dto.CreateGradeRequest;
import com.example.music_school.dto.CreateMaterialRequest;
import com.example.music_school.dto.SubjectResponse;
import com.example.music_school.dto.TeacherGradeResponse;
import com.example.music_school.dto.TeacherProfileResponse;
import com.example.music_school.dto.TeacherStudentResponse;
import com.example.music_school.dto.UpdateCourseRequest;
import com.example.music_school.dto.UpdateGradeRequest;
import com.example.music_school.services.CourseService;
import com.example.music_school.services.TeacherService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;
    private final CourseService courseService;

    @GetMapping("/me")
    public TeacherProfileResponse getMyProfile(Authentication authentication) {
        String email = authentication.getName();
        return teacherService.getProfile(email);
    }

    @GetMapping("/students")
    public List<TeacherStudentResponse> getMyStudents(Authentication authentication) {
        String email = authentication.getName();
        return teacherService.getStudents(email);
    }

    @GetMapping("/students/{id}/grades")
    public Page<TeacherGradeResponse> getStudentGrades(
            Authentication authentication,
            @PathVariable Long id,
            Pageable pageable) {
        String email = authentication.getName();
        return teacherService.getStudentGrades(email, id, pageable);
    }

    @GetMapping("/students/search")
    public Page<TeacherStudentResponse> searchStudents(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return teacherService.searchAllStudents(search, pageable);
    }

    @GetMapping("/subjects")
    public List<SubjectResponse> getSubjects() {
        return teacherService.getAllSubjects();
    }

    @GetMapping("/grades")
    public Page<TeacherGradeResponse> getMyGrades(
            Authentication authentication,
            @RequestParam(required = false) Long subjectId,
            Pageable pageable) {
        String email = authentication.getName();
        return teacherService.getGrades(email, subjectId, pageable);
    }

    @PostMapping("/grades")
    public TeacherGradeResponse createGrade(
            Authentication authentication,
            @Valid @RequestBody CreateGradeRequest request) {
        String email = authentication.getName();
        return teacherService.createGrade(email, request);
    }

    @PutMapping("/grades/{id}")
    public TeacherGradeResponse updateGrade(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateGradeRequest request) {
        String email = authentication.getName();
        return teacherService.updateGrade(email, id, request);
    }

    @DeleteMapping("/grades/{id}")
    public ResponseEntity<Void> deleteGrade(
            Authentication authentication,
            @PathVariable Long id) {
        String email = authentication.getName();
        teacherService.deleteGrade(email, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses")
    public List<CourseResponse> getMyCourses(Authentication authentication) {
        String email = authentication.getName();
        return courseService.getMyCourses(email);
    }

    @PostMapping("/courses")
    public CourseResponse createCourse(
            Authentication authentication,
            @Valid @RequestBody CreateCourseRequest request) {
        String email = authentication.getName();
        return courseService.createCourse(email, request);
    }

    @PutMapping("/courses/{id}")
    public CourseResponse updateCourse(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequest request) {
        String email = authentication.getName();
        return courseService.updateCourse(email, id, request);
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(
            Authentication authentication,
            @PathVariable Long id) {
        String email = authentication.getName();
        courseService.deleteCourse(email, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/courses/{courseId}/students/{studentId}")
    public ResponseEntity<Void> enrollStudent(
            Authentication authentication,
            @PathVariable Long courseId,
            @PathVariable Long studentId) {
        String email = authentication.getName();
        courseService.enrollStudent(email, courseId, studentId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/courses/{courseId}/students/{studentId}")
    public ResponseEntity<Void> unenrollStudent(
            Authentication authentication,
            @PathVariable Long courseId,
            @PathVariable Long studentId) {
        String email = authentication.getName();
        courseService.unenrollStudent(email, courseId, studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses/{courseId}/students")
    public List<TeacherStudentResponse> getCourseStudents(
            Authentication authentication,
            @PathVariable Long courseId) {
        String email = authentication.getName();
        return courseService.getCourseStudents(email, courseId);
    }

    @GetMapping("/courses/{courseId}/grades")
    public Page<TeacherGradeResponse> getCourseGrades(
            Authentication authentication,
            @PathVariable Long courseId,
            Pageable pageable) {
        String email = authentication.getName();
        return courseService.getCourseGrades(email, courseId, pageable);
    }

    @PostMapping("/courses/{courseId}/grades")
    public TeacherGradeResponse createCourseGrade(
            Authentication authentication,
            @PathVariable Long courseId,
            @Valid @RequestBody CreateCourseGradeRequest request) {
        String email = authentication.getName();
        return courseService.addGradeToCourse(email, courseId, request);
    }

    @GetMapping("/courses/{id}/materials")
    public List<CourseMaterialResponse> getMaterials(@PathVariable Long id) {
        return courseService.getMaterials(id);
    }

    @PostMapping(value = "/courses/{id}/materials", consumes = "multipart/form-data")
    public CourseMaterialResponse addMaterial(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestPart("data") CreateMaterialRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        String email = authentication.getName();
        return courseService.addMaterial(email, id, request, file);
    }

    @PutMapping(value = "/courses/{courseId}/materials/{materialId}", consumes = "multipart/form-data")
    public CourseMaterialResponse updateMaterial(
            Authentication authentication,
            @PathVariable Long courseId,
            @PathVariable Long materialId,
            @Valid @RequestPart("data") CreateMaterialRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        String email = authentication.getName();
        return courseService.updateMaterial(email, courseId, materialId, request, file);
    }

    @DeleteMapping("/courses/{courseId}/materials/{materialId}")
    public ResponseEntity<Void> deleteMaterial(
            Authentication authentication,
            @PathVariable Long courseId,
            @PathVariable Long materialId) {
        String email = authentication.getName();
        courseService.deleteMaterial(email, courseId, materialId);
        return ResponseEntity.noContent().build();
    }
}
