package com.example.music_school.controllers;

import com.example.music_school.dto.AdminCourseResponse;
import com.example.music_school.dto.AdminCreateUserRequest;
import com.example.music_school.dto.AdminUpdateUserRequest;
import com.example.music_school.dto.AdminUserResponse;
import com.example.music_school.dto.CreateSubjectRequest;
import com.example.music_school.dto.SubjectResponse;
import com.example.music_school.services.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public Page<AdminUserResponse> getUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return adminService.getUsers(role, search, pageable);
    }

    @GetMapping("/users/{id}")
    public AdminUserResponse getUser(@PathVariable Long id) {
        return adminService.getUserById(id);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminUserResponse createUser(@Valid @RequestBody AdminCreateUserRequest request) {
        return adminService.createUser(request);
    }

    @PutMapping("/users/{id}/block")
    public AdminUserResponse blockUser(@PathVariable Long id, Authentication authentication) {
        return adminService.blockUser(id, authentication.getName());
    }

    @PutMapping("/users/{id}/unblock")
    public AdminUserResponse unblockUser(@PathVariable Long id) {
        return adminService.unblockUser(id);
    }

    @PutMapping("/users/{id}")
    public AdminUserResponse updateUser(@PathVariable Long id,
                                         @Valid @RequestBody AdminUpdateUserRequest request) {
        return adminService.updateUser(id, request);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, Authentication authentication) {
        adminService.deleteUser(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/subjects")
    public List<SubjectResponse> getSubjects() {
        return adminService.getAllSubjects();
    }

    @PostMapping("/subjects")
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectResponse createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        return adminService.createSubject(request);
    }

    @DeleteMapping("/subjects/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        adminService.deleteSubject(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses")
    public List<AdminCourseResponse> getCourses() {
        return adminService.getAllCourses();
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        adminService.deleteCourseAsAdmin(id);
        return ResponseEntity.noContent().build();
    }
}
