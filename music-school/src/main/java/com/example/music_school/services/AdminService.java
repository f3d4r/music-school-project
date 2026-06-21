package com.example.music_school.services;

import com.example.music_school.dto.AdminCourseResponse;
import com.example.music_school.dto.AdminCreateUserRequest;
import com.example.music_school.dto.AdminUpdateUserRequest;
import com.example.music_school.dto.AdminUserResponse;
import com.example.music_school.dto.CreateSubjectRequest;
import com.example.music_school.dto.SubjectResponse;
import com.example.music_school.entities.Course;
import com.example.music_school.entities.Role;
import com.example.music_school.entities.Subject;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.CourseRepository;
import com.example.music_school.repositories.GradeRepository;
import com.example.music_school.repositories.SubjectRepository;
import com.example.music_school.repositories.TestAnswerRepository;
import com.example.music_school.repositories.TestAttemptRepository;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final TestAttemptRepository testAttemptRepository;
    private final TestAnswerRepository testAnswerRepository;
    private final CourseService courseService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<AdminUserResponse> getUsers(String role, String search, Pageable pageable) {
        Role roleEnum = null;
        if (role != null && !role.isBlank()) {
            try {
                roleEnum = Role.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Неверная роль: " + role);
            }
        }

        String searchParam = (search != null && !search.isBlank()) ? search : "";

        Page<User> users;
        if (roleEnum != null) {
            users = userRepository.findAllWithRoleAndSearch(roleEnum, searchParam, pageable);
        } else {
            users = userRepository.findAllWithSearch(searchParam, pageable);
        }
        
        return users.map(this::toUserResponse);
    }

    @Transactional(readOnly = true)
    public AdminUserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
        return toUserResponse(user);
    }

    @Transactional
    public AdminUserResponse createUser(AdminCreateUserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        Role role;
        try {
            role = Role.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неверная роль: " + request.getRole() +
                    ". Допустимые: STUDENT, TEACHER, ADMIN");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setRole(role);
        user.setEnabled(true);

        User saved = userRepository.save(user);
        return toUserResponse(saved);
    }

    @Transactional
    public AdminUserResponse blockUser(Long id, String currentUserEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        if (currentUserEmail != null && currentUserEmail.equals(user.getEmail())) {
            throw new IllegalArgumentException("Нельзя заблокировать собственный аккаунт");
        }

        user.setEnabled(false);
        User updated = userRepository.save(user);
        return toUserResponse(updated);
    }

    @Transactional
    public AdminUserResponse unblockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        user.setEnabled(true);
        User updated = userRepository.save(user);
        return toUserResponse(updated);
    }

    @Transactional
    public AdminUserResponse updateUser(Long id, AdminUpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        String newEmail = request.getEmail().trim();
        if (!newEmail.equalsIgnoreCase(user.getEmail())) {
            userRepository.findByEmail(newEmail).ifPresent(existing -> {
                throw new IllegalArgumentException("Пользователь с таким email уже существует");
            });
            user.setEmail(newEmail);
        }

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setPhone(request.getPhone() != null && !request.getPhone().isBlank()
                ? request.getPhone().trim()
                : null);

        String newPassword = request.getNewPassword();
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < 8) {
                throw new IllegalArgumentException("Пароль должен быть минимум 8 символов");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
        }

        User updated = userRepository.save(user);
        return toUserResponse(updated);
    }

    @Transactional
    public void deleteUser(Long id, String currentUserEmail) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        if (currentUserEmail != null && currentUserEmail.equals(user.getEmail())) {
            throw new IllegalArgumentException("Нельзя удалить собственный аккаунт");
        }

        switch (user.getRole()) {
            case STUDENT -> deleteStudent(user);
            case TEACHER -> deleteTeacher(user);
            case ADMIN -> userRepository.delete(user);
        }
    }

    private void deleteStudent(User student) {
        Long studentId = student.getId();

        testAnswerRepository.deleteByStudentId(studentId);
        
        testAttemptRepository.deleteByStudentId(studentId);
        
        gradeRepository.deleteByStudentId(studentId);

        List<Course> studentCourses = courseRepository.findByStudentIdAll(studentId);
        for (Course c : studentCourses) {
            c.getStudents().remove(student);
        }
        
        courseRepository.saveAll(studentCourses);

        userRepository.delete(student);
    }

    private void deleteTeacher(User teacher) {
        
        List<Course> myCourses = courseRepository.findByTeacherId(teacher.getId());
        if (!myCourses.isEmpty()) {
            throw new IllegalArgumentException(
                "Нельзя удалить преподавателя — у него " + myCourses.size() +
                " курс(ов). Сначала удалите его курсы."
            );
        }

        gradeRepository.deleteByTeacherId(teacher.getId());

        userRepository.delete(teacher);
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(s -> new SubjectResponse(s.getId(), s.getName(), s.getDescription()))
                .toList();
    }

    @Transactional
    public SubjectResponse createSubject(CreateSubjectRequest request) {
        Subject subject = new Subject();
        subject.setName(request.getName());
        subject.setDescription(request.getDescription());

        Subject saved = subjectRepository.save(subject);
        return new SubjectResponse(saved.getId(), saved.getName(), saved.getDescription());
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        long usedInCourses = courseRepository.countBySubjectId(id);
        if (usedInCourses > 0) {
            throw new IllegalArgumentException(
                "Нельзя удалить предмет — он используется в " + usedInCourses + " курсах"
            );
        }

        subjectRepository.delete(subject);
    }

    @Transactional(readOnly = true)
    public List<AdminCourseResponse> getAllCourses() {
        return courseRepository.findAllForAdmin().stream()
                .map(this::toAdminCourseResponse)
                .toList();
    }

    @Transactional
    public void deleteCourseAsAdmin(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Курс не найден"));
        courseService.cascadeDeleteCourse(course);
    }

    private AdminCourseResponse toAdminCourseResponse(Course course) {
        return new AdminCourseResponse(
            course.getId(),
            course.getTitle(),
            course.getDescription(),
            course.getSubject().getName(),
            course.getTeacher().getFirstName() + " " + course.getTeacher().getLastName(),
            course.getTeacher().getEmail(),
            course.getStudents() != null ? course.getStudents().size() : 0
        );
    }

    private AdminUserResponse toUserResponse(User user) {
        return new AdminUserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getPhone(),
            user.getRole().name(),
            user.isEnabled(),
            user.getCreatedAt()
        );
    }
}
