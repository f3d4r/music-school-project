package com.example.music_school.services;

import com.example.music_school.dto.CreateGradeRequest;
import com.example.music_school.dto.SubjectResponse;
import com.example.music_school.dto.TeacherGradeResponse;
import com.example.music_school.dto.TeacherProfileResponse;
import com.example.music_school.dto.TeacherStudentResponse;
import com.example.music_school.dto.UpdateGradeRequest;
import com.example.music_school.entities.Grade;
import com.example.music_school.entities.Lesson;
import com.example.music_school.entities.Role;
import com.example.music_school.entities.Subject;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.GradeRepository;
import com.example.music_school.repositories.LessonRepository;
import com.example.music_school.repositories.SubjectRepository;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private static final DateTimeFormatter LESSON_INFO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;
    private final SubjectRepository subjectRepository;
    private final LessonRepository lessonRepository;

    @Transactional(readOnly = true)
    public List<TeacherStudentResponse> getStudents(String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        List<User> students = userRepository.findStudentsByTeacherId(teacher.getId());

        return students.stream()
                .map(this::toStudentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TeacherStudentResponse> searchAllStudents(String search, Pageable pageable) {
        String searchParam = (search != null) ? search : "";
        Page<User> students = userRepository.findAllWithRoleAndSearch(Role.STUDENT, searchParam, pageable);
        return students.map(this::toStudentResponse);
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(s -> new SubjectResponse(s.getId(), s.getName(), s.getDescription()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TeacherProfileResponse getProfile(String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        return new TeacherProfileResponse(
            teacher.getId(),
            teacher.getEmail(),
            teacher.getFirstName(),
            teacher.getLastName(),
            teacher.getPhone(),
            teacher.getRole().name(),
            teacher.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<TeacherGradeResponse> getStudentGrades(String email, Long studentId, Pageable pageable) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Page<Grade> grades = gradeRepository.findByTeacherIdAndStudentId(teacher.getId(), studentId, pageable);

        return grades.map(this::toGradeResponse);
    }

    @Transactional(readOnly = true)
    public Page<TeacherGradeResponse> getGrades(String email, Long subjectId, Pageable pageable) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Page<Grade> grades = gradeRepository.findByTeacherId(teacher.getId(), subjectId, pageable);

        return grades.map(this::toGradeResponse);
    }

    @Transactional
    public TeacherGradeResponse createGrade(String email, CreateGradeRequest request) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        Grade grade = new Grade();
        grade.setStudent(student);
        grade.setTeacher(teacher);
        grade.setSubject(subject);
        grade.setValue(request.getValue());
        grade.setComment(request.getComment());

        if (request.getLessonId() != null) {
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new IllegalArgumentException("Занятие не найдено"));
            grade.setLesson(lesson);
        }

        Grade saved = gradeRepository.save(grade);
        return toGradeResponse(saved);
    }

    @Transactional
    public TeacherGradeResponse updateGrade(String email, Long gradeId, UpdateGradeRequest request) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IllegalArgumentException("Оценка не найдена"));

        if (!grade.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Вы не можете редактировать эту оценку");
        }

        grade.setValue(request.getValue());
        grade.setComment(request.getComment());

        Grade updated = gradeRepository.save(grade);
        return toGradeResponse(updated);
    }

    @Transactional
    public void deleteGrade(String email, Long gradeId) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new IllegalArgumentException("Оценка не найдена"));

        if (!grade.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Вы не можете удалить эту оценку");
        }

        gradeRepository.delete(grade);
    }

    private TeacherStudentResponse toStudentResponse(User student) {
        return new TeacherStudentResponse(
            student.getId(),
            student.getEmail(),
            student.getFirstName(),
            student.getLastName(),
            student.getPhone()
        );
    }

    private TeacherGradeResponse toGradeResponse(Grade grade) {
        String lessonInfo = null;
        if (grade.getLesson() != null) {
            lessonInfo = grade.getLesson().getStartsAt().format(LESSON_INFO_FORMATTER);
        }

        String courseName = (grade.getCourse() != null) ? grade.getCourse().getTitle() : null;

        return new TeacherGradeResponse(
            grade.getId(),
            grade.getStudent().getFirstName() + " " + grade.getStudent().getLastName(),
            grade.getSubject().getName(),
            courseName,
            grade.getValue(),
            grade.getComment(),
            grade.getCreatedAt(),
            lessonInfo
        );
    }
}
