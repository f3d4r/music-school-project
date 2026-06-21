package com.example.music_school.services;

import com.example.music_school.dto.*;
import com.example.music_school.entities.*;
import com.example.music_school.repositories.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentService unit tests")
class StudentServiceTest {

    @Mock UserRepository   userRepository;
    @Mock LessonRepository lessonRepository;
    @Mock GradeRepository  gradeRepository;
    @Mock CourseRepository courseRepository;

    @InjectMocks StudentService studentService;

    private User buildStudent(String email) {
        User u = new User(); u.setId(1L); u.setEmail(email);
        u.setFirstName("Anna"); u.setLastName("Koval"); u.setRole(Role.STUDENT); u.setEnabled(true);
        return u;
    }

    // ===== getProfile =====

    @Test
    @DisplayName("getProfile: returns profile")
    void getProfile_success() {
        User s = buildStudent("anna@t.com");
        when(userRepository.findByEmail("anna@t.com")).thenReturn(Optional.of(s));
        StudentProfileResponse resp = studentService.getProfile("anna@t.com");
        assertThat(resp.getEmail()).isEqualTo("anna@t.com");
        assertThat(resp.getFirstName()).isEqualTo("Anna");
        assertThat(resp.getRole()).isEqualTo("STUDENT");
    }

    @Test
    @DisplayName("getProfile: not found -> UsernameNotFoundException")
    void getProfile_notFound() {
        when(userRepository.findByEmail("ghost@t.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> studentService.getProfile("ghost@t.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    // ===== getGrades =====

    @Test
    @DisplayName("getGrades: delegates to gradeRepository")
    void getGrades_success() {
        User s = buildStudent("anna@t.com");
        when(userRepository.findByEmail("anna@t.com")).thenReturn(Optional.of(s));
        when(gradeRepository.findByStudentId(eq(1L), isNull(), any(Pageable.class))).thenReturn(Page.empty());
        Page<GradeResponse> res = studentService.getGrades("anna@t.com", null, PageRequest.of(0,10));
        assertThat(res).isEmpty();
    }

    // ===== getCourses =====

    @Test
    @DisplayName("getCourses: delegates to courseRepository")
    void getCourses_success() {
        User s = buildStudent("anna@t.com");
        when(userRepository.findByEmail("anna@t.com")).thenReturn(Optional.of(s));
        when(courseRepository.findByStudentId(eq(1L), any(Pageable.class))).thenReturn(Page.empty());
        Page<CourseResponse> res = studentService.getCourses("anna@t.com", PageRequest.of(0,10));
        assertThat(res).isEmpty();
        verify(courseRepository).findByStudentId(eq(1L), any(Pageable.class));
    }
}