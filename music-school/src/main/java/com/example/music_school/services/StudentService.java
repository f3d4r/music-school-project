package com.example.music_school.services;

import com.example.music_school.dto.CourseResponse;
import com.example.music_school.dto.GradeResponse;
import com.example.music_school.dto.StudentProfileResponse;
import com.example.music_school.entities.Course;
import com.example.music_school.entities.Grade;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.CourseRepository;
import com.example.music_school.repositories.GradeRepository;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class StudentService {

    private static final DateTimeFormatter LESSON_INFO_FORMATTER = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;
    private final CourseRepository courseRepository;

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->  new UsernameNotFoundException("Пользователь не найден"));

        return toProfileResponse(user);
    }

    @Transactional(readOnly = true)
    public Page<GradeResponse> getGrades(String email, Long subjectId, Pageable pageable) {
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        Page<Grade> grades = gradeRepository.findByStudentId(student.getId(), subjectId, pageable);
        
        return grades.map(this::toGradeResponse);
    }

    @Transactional(readOnly = true)
    public Page<CourseResponse> getCourses(String email, Pageable pageable) {
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        
        Page<Course> courses = courseRepository.findByStudentId(student.getId(), pageable);
        
        return courses.map(this::toCourseResponse);
    }
    
    private StudentProfileResponse toProfileResponse(User user) {
        return new StudentProfileResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getPhone(),
            user.getRole().name(),
            user.getCreatedAt()
        );
    }   

    private GradeResponse toGradeResponse(Grade grade) {
        String lessonInfo = null;
        if (grade.getLesson() != null) {
            lessonInfo = grade.getLesson().getStartsAt().format(LESSON_INFO_FORMATTER);
        }

        String courseName = (grade.getCourse() != null) ? grade.getCourse().getTitle() : null;

        return new GradeResponse(
            grade.getId(),
            grade.getSubject().getName(),
            courseName,
            grade.getTeacher().getFirstName() + " " + grade.getTeacher().getLastName(),
            grade.getValue(),
            grade.getComment(),
            grade.getCreatedAt(),
            lessonInfo
        );
    }

    private CourseResponse toCourseResponse(Course course) {
        return new CourseResponse(
            course.getId(),
            course.getTitle(),
            course.getDescription(),
            course.getSubject().getName(),
            course.getTeacher().getFirstName() + " " + course.getTeacher().getLastName()
        );
    }
}