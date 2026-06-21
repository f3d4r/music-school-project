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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminService unit tests")
class AdminServiceTest {

    @Mock UserRepository        userRepository;
    @Mock CourseRepository      courseRepository;
    @Mock SubjectRepository     subjectRepository;
    @Mock GradeRepository       gradeRepository;
    @Mock TestAttemptRepository testAttemptRepository;
    @Mock TestAnswerRepository  testAnswerRepository;
    @Mock CourseService         courseService;
    @Mock PasswordEncoder       passwordEncoder;

    @InjectMocks AdminService adminService;

    private User buildUser(Long id, String email, Role role) {
        User u = new User();
        u.setId(id); u.setEmail(email); u.setPassword("hashed");
        u.setFirstName("Name"); u.setLastName("Surname");
        u.setRole(role); u.setEnabled(true);
        return u;
    }

    private AdminCreateUserRequest buildCreateReq(String email, String role) {
        AdminCreateUserRequest r = new AdminCreateUserRequest();
        r.setEmail(email); r.setPassword("Password1");
        r.setFirstName("Name"); r.setLastName("Surname"); r.setRole(role);
        return r;
    }

    // ===== createUser =====

    @Test
    @DisplayName("createUser: success saves user and returns DTO")
    void createUser_success() {
        AdminCreateUserRequest req = buildCreateReq("new@t.com", "STUDENT");
        User saved = buildUser(10L, "new@t.com", Role.STUDENT);
        when(userRepository.findByEmail("new@t.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(saved);
        AdminUserResponse resp = adminService.createUser(req);
        assertThat(resp.getEmail()).isEqualTo("new@t.com");
        assertThat(resp.getRole()).isEqualTo("STUDENT");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("createUser: duplicate email -> IllegalArgumentException")
    void createUser_duplicateEmail() {
        when(userRepository.findByEmail(anyString()))
                .thenReturn(Optional.of(buildUser(1L, "dup@t.com", Role.STUDENT)));
        assertThatThrownBy(() -> adminService.createUser(buildCreateReq("dup@t.com", "STUDENT")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("createUser: invalid role -> IllegalArgumentException")
    void createUser_invalidRole() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.createUser(buildCreateReq("x@x.com", "SUPERUSER")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== blockUser =====

    @Test
    @DisplayName("blockUser: success sets enabled=false")
    void blockUser_success() {
        User user = buildUser(5L, "victim@t.com", Role.STUDENT);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        AdminUserResponse resp = adminService.blockUser(5L, "admin@t.com");
        assertThat(resp.isEnabled()).isFalse();
    }

    @Test
    @DisplayName("blockUser: self-block -> IllegalArgumentException")
    void blockUser_selfBlock() {
        User user = buildUser(1L, "admin@t.com", Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertThatThrownBy(() -> adminService.blockUser(1L, "admin@t.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("blockUser: not found -> IllegalArgumentException")
    void blockUser_notFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.blockUser(99L, "admin@t.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== unblockUser =====

    @Test
    @DisplayName("unblockUser: sets enabled=true")
    void unblockUser_setsEnabled() {
        User user = buildUser(7L, "u@t.com", Role.STUDENT);
        user.setEnabled(false);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        assertThat(adminService.unblockUser(7L).isEnabled()).isTrue();
    }

    // ===== updateUser =====

    @Test
    @DisplayName("updateUser: success updates fields")
    void updateUser_success() {
        User user = buildUser(3L, "old@t.com", Role.TEACHER);
        AdminUpdateUserRequest req = new AdminUpdateUserRequest();
        req.setEmail("old@t.com"); req.setFirstName("New"); req.setLastName("Name");
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        AdminUserResponse resp = adminService.updateUser(3L, req);
        assertThat(resp.getFirstName()).isEqualTo("New");
    }

    @Test
    @DisplayName("updateUser: new email taken -> IllegalArgumentException")
    void updateUser_emailTaken() {
        User user    = buildUser(3L, "old@t.com", Role.TEACHER);
        User another = buildUser(9L, "taken@t.com", Role.TEACHER);
        AdminUpdateUserRequest req = new AdminUpdateUserRequest();
        req.setEmail("taken@t.com"); req.setFirstName("N"); req.setLastName("N");
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("taken@t.com")).thenReturn(Optional.of(another));
        assertThatThrownBy(() -> adminService.updateUser(3L, req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("updateUser: short password -> IllegalArgumentException")
    void updateUser_shortPassword() {
        User user = buildUser(3L, "u@t.com", Role.STUDENT);
        AdminUpdateUserRequest req = new AdminUpdateUserRequest();
        req.setEmail("u@t.com"); req.setFirstName("N"); req.setLastName("N"); req.setNewPassword("short");
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        assertThatThrownBy(() -> adminService.updateUser(3L, req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== deleteUser =====

    @Test
    @DisplayName("deleteUser: self-delete -> IllegalArgumentException")
    void deleteUser_selfDelete() {
        User admin = buildUser(1L, "admin@t.com", Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        assertThatThrownBy(() -> adminService.deleteUser(1L, "admin@t.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("deleteUser: teacher with courses -> IllegalArgumentException")
    void deleteUser_teacherHasCourses() {
        User teacher = buildUser(2L, "t@t.com", Role.TEACHER);
        Course course = new Course(); course.setId(1L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(teacher));
        when(courseRepository.findByTeacherId(2L)).thenReturn(List.of(course));
        assertThatThrownBy(() -> adminService.deleteUser(2L, "admin@t.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("deleteUser: student cascade cleanup")
    void deleteUser_student_cascadeCleanup() {
        User student = buildUser(3L, "s@t.com", Role.STUDENT);
        when(userRepository.findById(3L)).thenReturn(Optional.of(student));
        when(courseRepository.findByStudentIdAll(3L)).thenReturn(Collections.emptyList());
        adminService.deleteUser(3L, "admin@t.com");
        verify(testAnswerRepository).deleteByStudentId(3L);
        verify(testAttemptRepository).deleteByStudentId(3L);
        verify(gradeRepository).deleteByStudentId(3L);
        verify(userRepository).delete(student);
    }

    @Test
    @DisplayName("deleteUser: teacher without courses deletes grades and user")
    void deleteUser_teacher_noCourses() {
        User teacher = buildUser(4L, "t@t.com", Role.TEACHER);
        when(userRepository.findById(4L)).thenReturn(Optional.of(teacher));
        when(courseRepository.findByTeacherId(4L)).thenReturn(Collections.emptyList());
        adminService.deleteUser(4L, "admin@t.com");
        verify(gradeRepository).deleteByTeacherId(4L);
        verify(userRepository).delete(teacher);
    }

    @Test
    @DisplayName("deleteUser: admin -> only delete from repository")
    void deleteUser_admin() {
        User admin = buildUser(5L, "other@t.com", Role.ADMIN);
        when(userRepository.findById(5L)).thenReturn(Optional.of(admin));
        adminService.deleteUser(5L, "main@t.com");
        verify(userRepository).delete(admin);
    }

    // ===== getUsers =====

    @Test
    @DisplayName("getUsers: invalid role -> IllegalArgumentException")
    void getUsers_invalidRole() {
        assertThatThrownBy(() -> adminService.getUsers("UNKNOWN", "", Pageable.unpaged()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("getUsers: no role filter -> findAllWithSearch")
    void getUsers_noRole() {
        when(userRepository.findAllWithSearch(anyString(), any(Pageable.class))).thenReturn(Page.empty());
        adminService.getUsers(null, "", PageRequest.of(0, 10));
        verify(userRepository).findAllWithSearch(anyString(), any(Pageable.class));
        verify(userRepository, never()).findAllWithRoleAndSearch(any(), anyString(), any());
    }

    @Test
    @DisplayName("getUsers: role=TEACHER -> findAllWithRoleAndSearch")
    void getUsers_withTeacherRole() {
        when(userRepository.findAllWithRoleAndSearch(eq(Role.TEACHER), anyString(), any(Pageable.class)))
                .thenReturn(Page.empty());
        adminService.getUsers("TEACHER", "", PageRequest.of(0, 10));
        verify(userRepository).findAllWithRoleAndSearch(eq(Role.TEACHER), anyString(), any(Pageable.class));
    }

    // ===== Subjects =====

    @Test
    @DisplayName("createSubject: saves and returns DTO")
    void createSubject_success() {
        CreateSubjectRequest req = new CreateSubjectRequest();
        req.setName("Piano"); req.setDescription("Classical");
        Subject saved = new Subject(1L, "Piano", "Classical");
        when(subjectRepository.save(any(Subject.class))).thenReturn(saved);
        SubjectResponse resp = adminService.createSubject(req);
        assertThat(resp.getName()).isEqualTo("Piano");
        verify(subjectRepository).save(any(Subject.class));
    }

    @Test
    @DisplayName("deleteSubject: not found -> IllegalArgumentException")
    void deleteSubject_notFound() {
        when(subjectRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.deleteSubject(99L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("deleteSubject: used in courses -> IllegalArgumentException")
    void deleteSubject_usedInCourses() {
        Subject s = new Subject(1L, "Solfege", null);
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(s));
        when(courseRepository.countBySubjectId(1L)).thenReturn(3L);
        assertThatThrownBy(() -> adminService.deleteSubject(1L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("deleteSubject: success")
    void deleteSubject_success() {
        Subject s = new Subject(2L, "Drums", null);
        when(subjectRepository.findById(2L)).thenReturn(Optional.of(s));
        when(courseRepository.countBySubjectId(2L)).thenReturn(0L);
        adminService.deleteSubject(2L);
        verify(subjectRepository).delete(s);
    }

    // ===== deleteCourseAsAdmin =====

    @Test
    @DisplayName("deleteCourseAsAdmin: not found -> IllegalArgumentException")
    void deleteCourseAsAdmin_notFound() {
        when(courseRepository.findById(77L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> adminService.deleteCourseAsAdmin(77L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("deleteCourseAsAdmin: delegates to courseService.cascadeDeleteCourse")
    void deleteCourseAsAdmin_delegates() {
        Course course = new Course(); course.setId(5L);
        when(courseRepository.findById(5L)).thenReturn(Optional.of(course));
        adminService.deleteCourseAsAdmin(5L);
        verify(courseService).cascadeDeleteCourse(course);
    }
}