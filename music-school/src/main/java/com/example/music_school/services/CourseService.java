package com.example.music_school.services;

import com.example.music_school.dto.CourseMaterialResponse;
import com.example.music_school.dto.CourseResponse;
import com.example.music_school.dto.CreateCourseGradeRequest;
import com.example.music_school.dto.CreateCourseRequest;
import com.example.music_school.dto.CreateMaterialRequest;
import com.example.music_school.dto.TeacherGradeResponse;
import com.example.music_school.dto.TeacherStudentResponse;
import com.example.music_school.dto.UpdateCourseRequest;
import com.example.music_school.entities.Course;
import com.example.music_school.entities.CourseMaterial;
import com.example.music_school.entities.Grade;
import com.example.music_school.entities.Subject;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.AnswerOptionRepository;
import com.example.music_school.repositories.CourseMaterialRepository;
import com.example.music_school.repositories.CourseRepository;
import com.example.music_school.repositories.GradeRepository;
import com.example.music_school.repositories.QuestionRepository;
import com.example.music_school.repositories.SubjectRepository;
import com.example.music_school.repositories.TestAnswerRepository;
import com.example.music_school.repositories.TestAttemptRepository;
import com.example.music_school.repositories.TestRepository;
import com.example.music_school.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private static final DateTimeFormatter LESSON_INFO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CourseRepository courseRepository;
    private final CourseMaterialRepository courseMaterialRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;
    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final TestAttemptRepository testAttemptRepository;
    private final TestAnswerRepository testAnswerRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public List<CourseResponse> getMyCourses(String teacherEmail) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        List<Course> courses = courseRepository.findByTeacherId(teacher.getId());

        return courses.stream()
                .map(this::toCourseResponse)
                .toList();
    }

    @Transactional
    public CourseResponse createCourse(String teacherEmail, CreateCourseRequest request) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Предмет не найден"));

        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setSubject(subject);
        course.setTeacher(teacher);

        Course saved = courseRepository.save(course);
        return toCourseResponse(saved);
    }

    @Transactional
    public CourseResponse updateCourse(String teacherEmail, Long courseId, UpdateCourseRequest request) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());

        Course updated = courseRepository.save(course);
        return toCourseResponse(updated);
    }

    @Transactional
    public void deleteCourse(String teacherEmail, Long courseId) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);
        cascadeDeleteCourse(course);
    }

    @Transactional
    public void cascadeDeleteCourse(Course course) {
        Long courseId = course.getId();

        List<String> filePaths = courseMaterialRepository.findByCourseId(courseId).stream()
                .map(CourseMaterial::getFilePath)
                .filter(p -> p != null)
                .toList();

        testAnswerRepository.deleteByCourseId(courseId);
        testAttemptRepository.deleteByCourseId(courseId);
        answerOptionRepository.deleteByCourseId(courseId);
        questionRepository.deleteByCourseId(courseId);
        gradeRepository.deleteByCourseId(courseId);
        testRepository.deleteByCourseId(courseId);
        courseMaterialRepository.deleteByCourseId(courseId);

        Course freshCourse = courseRepository.findById(courseId)
                .orElse(null);
        if (freshCourse != null) {
            courseRepository.delete(freshCourse);
        }

        for (String fp : filePaths) {
            try {
                fileStorageService.delete(fp);
            } catch (Exception ignore) {
                
            }
        }
    }

    @Transactional
    public void enrollStudent(String teacherEmail, Long courseId, Long studentId) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        course.getStudents().add(student);
        courseRepository.save(course);
    }

    @Transactional
    public void unenrollStudent(String teacherEmail, Long courseId, Long studentId) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        course.getStudents().remove(student);
        courseRepository.save(course);
    }

    @Transactional(readOnly = true)
    public List<TeacherStudentResponse> getCourseStudents(String teacherEmail, Long courseId) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        return course.getStudents().stream()
                .map(this::toStudentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<TeacherGradeResponse> getCourseGrades(String teacherEmail, Long courseId, Pageable pageable) {
        findCourseAndCheckOwnership(teacherEmail, courseId);

        Page<Grade> grades = gradeRepository.findByCourseId(courseId, pageable);
        return grades.map(this::toGradeResponse);
    }

    @Transactional
    public TeacherGradeResponse addGradeToCourse(String teacherEmail, Long courseId,
                                                  CreateCourseGradeRequest request) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        if (!course.getStudents().contains(student)) {
            throw new IllegalArgumentException("Студент не записан на этот курс");
        }

        Grade grade = new Grade();
        grade.setStudent(student);
        grade.setTeacher(course.getTeacher());
        grade.setSubject(course.getSubject());
        grade.setCourse(course);
        grade.setValue(request.getValue());
        grade.setComment(request.getComment());

        Grade saved = gradeRepository.save(grade);
        return toGradeResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CourseMaterialResponse> getMaterials(Long courseId) {
        List<CourseMaterial> materials = courseMaterialRepository.findByCourseId(courseId);

        return materials.stream()
                .map(this::toMaterialResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseMaterialResponse> getMaterialsForStudent(String studentEmail, Long courseId) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Студент не найден"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Курс не найден"));

        if (!course.getStudents().contains(student)) {
            throw new IllegalArgumentException("Вы не записаны на этот курс");
        }

        return getMaterials(courseId);
    }

    @Transactional
    public CourseMaterialResponse addMaterial(String teacherEmail, Long courseId, 
                                               CreateMaterialRequest request, MultipartFile file) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        CourseMaterial material = new CourseMaterial();
        material.setCourse(course);
        material.setTitle(request.getTitle());
        material.setText(request.getText());
        material.setOrderIndex(request.getOrderIndex());

        if (file != null && !file.isEmpty()) {
            String filePath = fileStorageService.save(file, "courses");
            material.setFilePath(filePath);
        }

        CourseMaterial saved = courseMaterialRepository.save(material);
        return toMaterialResponse(saved);
    }

    @Transactional
    public CourseMaterialResponse updateMaterial(String teacherEmail, Long courseId, Long materialId,
                                                  CreateMaterialRequest request, MultipartFile file) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        CourseMaterial material = courseMaterialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));

        if (!material.getCourse().getId().equals(course.getId())) {
            throw new IllegalArgumentException("Материал не принадлежит этому курсу");
        }

        material.setTitle(request.getTitle());
        material.setText(request.getText());
        material.setOrderIndex(request.getOrderIndex());

        if (file != null && !file.isEmpty()) {
            if (material.getFilePath() != null) {
                fileStorageService.delete(material.getFilePath());
            }
            String filePath = fileStorageService.save(file, "courses");
            material.setFilePath(filePath);
        }

        CourseMaterial updated = courseMaterialRepository.save(material);
        return toMaterialResponse(updated);
    }

    @Transactional
    public void deleteMaterial(String teacherEmail, Long courseId, Long materialId) {
        Course course = findCourseAndCheckOwnership(teacherEmail, courseId);

        CourseMaterial material = courseMaterialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));

        if (!material.getCourse().getId().equals(course.getId())) {
            throw new IllegalArgumentException("Материал не принадлежит этому курсу");
        }

        if (material.getFilePath() != null) {
            fileStorageService.delete(material.getFilePath());
        }

        courseMaterialRepository.delete(material);
    }

    private Course findCourseAndCheckOwnership(String teacherEmail, Long courseId) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Курс не найден"));

        if (!course.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Это не ваш курс");
        }

        return course;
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

    private CourseMaterialResponse toMaterialResponse(CourseMaterial material) {
        return new CourseMaterialResponse(
            material.getId(),
            material.getCourse().getId(),
            material.getTitle(),
            material.getText(),
            material.getFilePath(),
            material.getOrderIndex()
        );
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
