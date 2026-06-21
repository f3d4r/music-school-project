package com.example.music_school.controllers;

import com.example.music_school.dto.CreateTestRequest;
import com.example.music_school.dto.SubmitTestRequest;
import com.example.music_school.dto.TestAttemptResponse;
import com.example.music_school.dto.TestResponse;
import com.example.music_school.services.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    @PostMapping("/api/teacher/tests")
    public TestResponse createTest(
            Authentication authentication,
            @Valid @RequestBody CreateTestRequest request) {
        String email = authentication.getName();
        return testService.createTest(email, request);
    }

    @GetMapping("/api/teacher/courses/{courseId}/tests")
    public List<TestResponse> getTestsByCourse(
            Authentication authentication,
            @PathVariable Long courseId) {
        String email = authentication.getName();
        return testService.getTestsByCourse(email, courseId);
    }

    @GetMapping("/api/teacher/tests/{testId}/results")
    public List<TestAttemptResponse> getTestResults(
            Authentication authentication,
            @PathVariable Long testId) {
        String email = authentication.getName();
        return testService.getTestResults(email, testId);
    }

    @GetMapping("/api/student/courses/{courseId}/tests")
    public List<TestResponse> getStudentCourseTests(
            Authentication authentication,
            @PathVariable Long courseId) {
        String email = authentication.getName();
        return testService.getCourseTestsForStudent(email, courseId);
    }

    @GetMapping("/api/student/tests/{testId}")
    public TestResponse getTestForStudent(
            Authentication authentication,
            @PathVariable Long testId) {
        String email = authentication.getName();
        return testService.getTestForStudent(email, testId);
    }

    @PostMapping("/api/student/tests/{testId}/submit")
    public TestAttemptResponse submitTest(
            Authentication authentication,
            @PathVariable Long testId,
            @Valid @RequestBody SubmitTestRequest request) {
        String email = authentication.getName();
        return testService.submitTest(email, testId, request);
    }

    @GetMapping("/api/student/tests/results")
    public List<TestAttemptResponse> getMyResults(Authentication authentication) {
        String email = authentication.getName();
        return testService.getMyAttempts(email);
    }
}
