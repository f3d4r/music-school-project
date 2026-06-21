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
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TeacherService unit tests")
class TeacherServiceTest {

    @Mock UserRepository    userRepository;
    @Mock GradeRepository   gradeRepository;
    @Mock SubjectRepository subjectRepository;
    @Mock LessonRepository  lessonRepository;

    @InjectMocks TeacherService teacherService;

    private User teacher(long id, String email) {
        User u = new User(); u.setId(id); u.setEmail(email);
        u.setFirstName("Peter"); u.setLastName("Sid"); u.setRole(Role.TEACHER); u.setEnabled(true);
        return u;
    }

    private User student(long id) {
        User u = new User(); u.setId(id); u.setEmail("s" + id + "@t.com");
        u.setFirstName("Mary"); u.setLastName("Iv"); u.setRole(Role.STUDENT); u.setEnabled(true);
        return u;
    }

    private Grade grade(long id, User teacher, User student, Subject subject) {
        Grade g = new Grade(); g.setId(id); g.setTeacher(teacher);
        g.setStudent(student); g.setSubject(subject); g.setValue(4); g.setComment("ok");
        return g;
    }

    // ===== getProfile =====

    @Test
    @DisplayName("getProfile: success")
    void getProfile_success() {
        User t = teacher(1L, "t@t.com");
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        TeacherProfileResponse resp = teacherService.getProfile("t@t.com");
        assertThat(resp.getEmail()).isEqualTo("t@t.com");
        assertThat(resp.getRole()).isEqualTo("TEACHER");
    }

    @Test
    @DisplayName("getProfile: not found -> UsernameNotFoundException")
    void getProfile_notFound() {
        when(userRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> teacherService.getProfile("x@x.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    // ===== getStudents =====

    @Test
    @DisplayName("getStudents: returns list of students")
    void getStudents_success() {
        User t = teacher(1L, "t@t.com"); User s = student(10L);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(userRepository.findStudentsByTeacherId(1L)).thenReturn(List.of(s));
        List<TeacherStudentResponse> res = teacherService.getStudents("t@t.com");
        assertThat(res).hasSize(1);
        assertThat(res.get(0).getEmail()).isEqualTo("s10@t.com");
    }

    // ===== getSchedule =====

   /*   @Test
    @DisplayName("getSchedule: delegates to lessonRepository")
    void getSchedule_success() {
        User t = teacher(1L, "t@t.com");
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(lessonRepository.findByTeacherId(eq(1L), any(), any())).thenReturn(Collections.emptyList());
        List<LessonResponse> res = teacherService.getSchedule(
                "t@t.com", LocalDate.of(2026,6,1), LocalDate.of(2026,6,30));
        assertThat(res).isEmpty();
        verify(lessonRepository).findByTeacherId(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class));
    } */
 
    // ===== createGrade =====

    @Test
    @DisplayName("createGrade: success")
    void createGrade_success() {
        User t = teacher(1L, "t@t.com"); User s = student(5L);
        Subject subj = new Subject(1L, "Solfege", null);
        Grade saved = grade(100L, t, s, subj);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(userRepository.findById(5L)).thenReturn(Optional.of(s));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subj));
        when(gradeRepository.save(any(Grade.class))).thenReturn(saved);
        CreateGradeRequest req = new CreateGradeRequest();
        req.setStudentId(5L); req.setSubjectId(1L); req.setValue(4); req.setComment("Good");
        TeacherGradeResponse resp = teacherService.createGrade("t@t.com", req);
        assertThat(resp.getValue()).isEqualTo(4);
        verify(gradeRepository).save(any(Grade.class));
    }

    @Test
    @DisplayName("createGrade: teacher not found -> UsernameNotFoundException")
    void createGrade_teacherNotFound() {
        when(userRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> teacherService.createGrade("x@x.com", new CreateGradeRequest()))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("createGrade: student not found -> IllegalArgumentException")
    void createGrade_studentNotFound() {
        User t = teacher(1L, "t@t.com");
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        CreateGradeRequest req = new CreateGradeRequest();
        req.setStudentId(999L); req.setSubjectId(1L); req.setValue(3);
        assertThatThrownBy(() -> teacherService.createGrade("t@t.com", req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("createGrade: subject not found -> IllegalArgumentException")
    void createGrade_subjectNotFound() {
        User t = teacher(1L, "t@t.com"); User s = student(5L);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(userRepository.findById(5L)).thenReturn(Optional.of(s));
        when(subjectRepository.findById(99L)).thenReturn(Optional.empty());
        CreateGradeRequest req = new CreateGradeRequest();
        req.setStudentId(5L); req.setSubjectId(99L); req.setValue(3);
        assertThatThrownBy(() -> teacherService.createGrade("t@t.com", req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== updateGrade =====

    @Test
    @DisplayName("updateGrade: success updates value and comment")
    void updateGrade_success() {
        User t = teacher(1L, "t@t.com"); Subject subj = new Subject(1L, "Solfege", null);
        Grade g = grade(10L, t, student(5L), subj);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(gradeRepository.findById(10L)).thenReturn(Optional.of(g));
        when(gradeRepository.save(g)).thenReturn(g);
        UpdateGradeRequest req = new UpdateGradeRequest(); req.setValue(5); req.setComment("Excellent");
        TeacherGradeResponse resp = teacherService.updateGrade("t@t.com", 10L, req);
        assertThat(resp.getValue()).isEqualTo(5);
    }

    @Test
    @DisplayName("updateGrade: not owner -> IllegalArgumentException")
    void updateGrade_notOwner() {
        User real = teacher(1L, "real@t.com"); User other = teacher(2L, "other@t.com");
        Subject subj = new Subject(1L, "Solfege", null);
        Grade g = grade(10L, real, student(5L), subj);
        when(userRepository.findByEmail("other@t.com")).thenReturn(Optional.of(other));
        when(gradeRepository.findById(10L)).thenReturn(Optional.of(g));
        UpdateGradeRequest req = new UpdateGradeRequest(); req.setValue(2);
        assertThatThrownBy(() -> teacherService.updateGrade("other@t.com", 10L, req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("updateGrade: not found -> IllegalArgumentException")
    void updateGrade_gradeNotFound() {
        User t = teacher(1L, "t@t.com");
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(gradeRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> teacherService.updateGrade("t@t.com", 999L, new UpdateGradeRequest()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== deleteGrade =====

    @Test
    @DisplayName("deleteGrade: success")
    void deleteGrade_success() {
        User t = teacher(1L, "t@t.com"); Subject subj = new Subject(1L, "Solfege", null);
        Grade g = grade(10L, t, student(5L), subj);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(gradeRepository.findById(10L)).thenReturn(Optional.of(g));
        teacherService.deleteGrade("t@t.com", 10L);
        verify(gradeRepository).delete(g);
    }

    @Test
    @DisplayName("deleteGrade: not owner -> IllegalArgumentException")
    void deleteGrade_notOwner() {
        User real = teacher(1L, "real@t.com"); User other = teacher(2L, "other@t.com");
        Subject subj = new Subject(1L, "Solfege", null);
        Grade g = grade(10L, real, student(5L), subj);
        when(userRepository.findByEmail("other@t.com")).thenReturn(Optional.of(other));
        when(gradeRepository.findById(10L)).thenReturn(Optional.of(g));
        assertThatThrownBy(() -> teacherService.deleteGrade("other@t.com", 10L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}