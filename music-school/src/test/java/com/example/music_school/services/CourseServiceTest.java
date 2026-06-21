package com.example.music_school.services;

import com.example.music_school.dto.*;
import com.example.music_school.entities.*;
import com.example.music_school.repositories.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
@DisplayName("CourseService unit tests")
class CourseServiceTest {

    @Mock CourseRepository         courseRepository;
    @Mock CourseMaterialRepository courseMaterialRepository;
    @Mock SubjectRepository        subjectRepository;
    @Mock UserRepository           userRepository;
    @Mock GradeRepository          gradeRepository;
    @Mock TestRepository           testRepository;
    @Mock QuestionRepository       questionRepository;
    @Mock AnswerOptionRepository   answerOptionRepository;
    @Mock TestAttemptRepository    testAttemptRepository;
    @Mock TestAnswerRepository     testAnswerRepository;
    @Mock FileStorageService       fileStorageService;

    @InjectMocks CourseService courseService;

    private User teacher(long id, String email) {
        User u = new User(); u.setId(id); u.setEmail(email);
        u.setFirstName("T"); u.setLastName("T"); u.setRole(Role.TEACHER); u.setEnabled(true);
        return u;
    }

    private User student(long id) {
        User u = new User(); u.setId(id); u.setEmail("s" + id + "@t.com");
        u.setFirstName("S"); u.setLastName("S"); u.setRole(Role.STUDENT); u.setEnabled(true);
        return u;
    }

    private Subject subject(long id) { return new Subject(id, "Music", null); }

    private Course course(long id, User t, Subject s) {
        Course c = new Course(); c.setId(id); c.setTitle("Course#" + id);
        c.setDescription("Desc"); c.setTeacher(t); c.setSubject(s); c.setStudents(new HashSet<>());
        return c;
    }

    // ===== getMyCourses =====

    @Test
    @DisplayName("getMyCourses: teacher not found -> UsernameNotFoundException")
    void getMyCourses_teacherNotFound() {
        when(userRepository.findByEmail("x@t.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> courseService.getMyCourses("x@t.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("getMyCourses: returns teacher courses")
    void getMyCourses_success() {
        User t = teacher(1L, "t@t.com");
        Course c = course(1L, t, subject(1L));
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(courseRepository.findByTeacherId(1L)).thenReturn(List.of(c));
        List<CourseResponse> res = courseService.getMyCourses("t@t.com");
        assertThat(res).hasSize(1);
        assertThat(res.get(0).getTitle()).isEqualTo("Course#1");
    }

    // ===== createCourse =====

    @Test
    @DisplayName("createCourse: success")
    void createCourse_success() {
        User t = teacher(1L, "t@t.com"); Subject subj = subject(1L);
        Course saved = course(10L, t, subj);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subj));
        when(courseRepository.save(any(Course.class))).thenReturn(saved);
        CreateCourseRequest req = new CreateCourseRequest(); req.setTitle("C"); req.setSubjectId(1L);
        CourseResponse resp = courseService.createCourse("t@t.com", req);
        assertThat(resp.getId()).isEqualTo(10L);
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    @DisplayName("createCourse: teacher not found -> UsernameNotFoundException")
    void createCourse_teacherNotFound() {
        when(userRepository.findByEmail("g@t.com")).thenReturn(Optional.empty());
        CreateCourseRequest req = new CreateCourseRequest(); req.setTitle("C"); req.setSubjectId(1L);
        assertThatThrownBy(() -> courseService.createCourse("g@t.com", req))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("createCourse: subject not found -> IllegalArgumentException")
    void createCourse_subjectNotFound() {
        User t = teacher(1L, "t@t.com");
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(subjectRepository.findById(999L)).thenReturn(Optional.empty());
        CreateCourseRequest req = new CreateCourseRequest(); req.setTitle("C"); req.setSubjectId(999L);
        assertThatThrownBy(() -> courseService.createCourse("t@t.com", req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== updateCourse =====

    @Test
    @DisplayName("updateCourse: success")
    void updateCourse_success() {
        User t = teacher(1L, "t@t.com"); Course c = course(1L, t, subject(1L));
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(courseRepository.save(c)).thenReturn(c);
        UpdateCourseRequest req = new UpdateCourseRequest(); req.setTitle("NewTitle"); req.setDescription("D");
        CourseResponse resp = courseService.updateCourse("t@t.com", 1L, req);
        assertThat(resp.getTitle()).isEqualTo("NewTitle");
    }

    @Test
    @DisplayName("updateCourse: not owner -> IllegalArgumentException")
    void updateCourse_notOwner() {
        User owner = teacher(1L, "o@t.com"); User intruder = teacher(2L, "i@t.com");
        Course c = course(1L, owner, subject(1L));
        when(userRepository.findByEmail("i@t.com")).thenReturn(Optional.of(intruder));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        UpdateCourseRequest req = new UpdateCourseRequest(); req.setTitle("Hack");
        assertThatThrownBy(() -> courseService.updateCourse("i@t.com", 1L, req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== enroll / unenroll =====

    @Test
    @DisplayName("enrollStudent: adds student to course")
    void enrollStudent_success() {
        User t = teacher(1L, "t@t.com"); User s = student(10L); Course c = course(1L, t, subject(1L));
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(userRepository.findById(10L)).thenReturn(Optional.of(s));
        when(courseRepository.save(c)).thenReturn(c);
        courseService.enrollStudent("t@t.com", 1L, 10L);
        assertThat(c.getStudents()).contains(s);
    }

    @Test
    @DisplayName("unenrollStudent: removes student from course")
    void unenrollStudent_success() {
        User t = teacher(1L, "t@t.com"); User s = student(10L); Course c = course(1L, t, subject(1L));
        c.getStudents().add(s);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(userRepository.findById(10L)).thenReturn(Optional.of(s));
        when(courseRepository.save(c)).thenReturn(c);
        courseService.unenrollStudent("t@t.com", 1L, 10L);
        assertThat(c.getStudents()).doesNotContain(s);
    }

    // ===== addGradeToCourse =====

    @Test
    @DisplayName("addGradeToCourse: student not enrolled -> IllegalArgumentException")
    void addGrade_studentNotEnrolled() {
        User t = teacher(1L, "t@t.com"); User s = student(5L); Course c = course(1L, t, subject(1L));
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(userRepository.findById(5L)).thenReturn(Optional.of(s));
        CreateCourseGradeRequest req = new CreateCourseGradeRequest(); req.setStudentId(5L); req.setValue(4);
        assertThatThrownBy(() -> courseService.addGradeToCourse("t@t.com", 1L, req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("addGradeToCourse: success")
    void addGrade_success() {
        User t = teacher(1L, "t@t.com"); User s = student(5L);
        Subject subj = subject(1L); Course c = course(1L, t, subj);
        c.getStudents().add(s);
        Grade savedGrade = new Grade(); savedGrade.setId(100L); savedGrade.setStudent(s);
        savedGrade.setTeacher(t); savedGrade.setSubject(subj); savedGrade.setCourse(c); savedGrade.setValue(4);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(t));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        when(userRepository.findById(5L)).thenReturn(Optional.of(s));
        when(gradeRepository.save(any(Grade.class))).thenReturn(savedGrade);
        CreateCourseGradeRequest req = new CreateCourseGradeRequest();
        req.setStudentId(5L); req.setValue(4); req.setComment("Good");
        TeacherGradeResponse resp = courseService.addGradeToCourse("t@t.com", 1L, req);
        assertThat(resp.getValue()).isEqualTo(4);
        verify(gradeRepository).save(any(Grade.class));
    }

    // ===== getMaterialsForStudent =====

    @Test
    @DisplayName("getMaterialsForStudent: not enrolled -> IllegalArgumentException")
    void getMaterialsForStudent_notEnrolled() {
        User s = student(5L); User t = teacher(1L, "t@t.com"); Course c = course(1L, t, subject(1L));
        when(userRepository.findByEmail("s5@t.com")).thenReturn(Optional.of(s));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> courseService.getMaterialsForStudent("s5@t.com", 1L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}