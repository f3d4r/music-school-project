package com.example.music_school.services;

import com.example.music_school.dto.CreateTestRequest;
import com.example.music_school.dto.SubmitTestRequest;
import com.example.music_school.dto.TestAttemptResponse;
import com.example.music_school.dto.TestResponse;
import com.example.music_school.entities.*;
import com.example.music_school.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final TestAttemptRepository testAttemptRepository;
    private final TestAnswerRepository testAnswerRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final GradeRepository gradeRepository;

    private static int scoreToGrade(int score) {
        if (score >= 90) return 5;
        if (score >= 75) return 4;
        if (score >= 50) return 3;
        return 2;
    }

    @Transactional
    public TestResponse createTest(String teacherEmail, CreateTestRequest request) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Курс не найден"));

        if (!course.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Это не ваш курс");
        }

        Test test = new Test();
        test.setCourse(course);
        test.setTitle(request.getTitle());
        test.setTimeLimitMinutes(request.getTimeLimitMinutes());
        Test savedTest = testRepository.save(test);

        for (CreateTestRequest.QuestionDto qDto : request.getQuestions()) {
            Question question = new Question();
            question.setTest(savedTest);
            question.setText(qDto.getText());
            question.setType(QuestionType.valueOf(qDto.getType()));
            Question savedQuestion = questionRepository.save(question);

            for (CreateTestRequest.AnswerOptionDto optDto : qDto.getOptions()) {
                AnswerOption option = new AnswerOption();
                option.setQuestion(savedQuestion);
                option.setText(optDto.getText());
                option.setCorrect(optDto.isCorrect());
                answerOptionRepository.save(option);
            }
        }

        return toTestResponse(savedTest, true);
    }

    @Transactional(readOnly = true)
    public List<TestResponse> getTestsByCourse(String teacherEmail, Long courseId) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Курс не найден"));

        if (!course.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Это не ваш курс");
        }

        List<Test> tests = testRepository.findByCourseId(courseId);
        return tests.stream()
                .map(t -> toTestResponse(t, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TestAttemptResponse> getTestResults(String teacherEmail, Long testId) {
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Тест не найден"));

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Преподаватель не найден"));

        if (!test.getCourse().getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Это не ваш тест");
        }

        List<TestAttempt> attempts = testAttemptRepository.findByTestId(testId);
        return attempts.stream()
                .map(this::toAttemptResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TestResponse> getCourseTestsForStudent(String studentEmail, Long courseId) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Студент не найден"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Курс не найден"));

        if (!course.getStudents().contains(student)) {
            throw new IllegalArgumentException("Вы не записаны на этот курс");
        }

        List<Test> tests = testRepository.findByCourseId(courseId);
        return tests.stream()
                .map(t -> toTestResponse(t, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public TestResponse getTestForStudent(String studentEmail, Long testId) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Студент не найден"));

        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Тест не найден"));

        Course course = test.getCourse();
        if (!course.getStudents().contains(student)) {
            throw new IllegalArgumentException("Вы не записаны на этот курс");
        }

        return toTestResponse(test, true);
    }

    @Transactional
    public TestAttemptResponse submitTest(String studentEmail, Long testId, SubmitTestRequest request) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Студент не найден"));

        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Тест не найден"));

        if (!test.getCourse().getStudents().contains(student)) {
            throw new IllegalArgumentException("Вы не записаны на этот курс");
        }

        List<Question> questions = questionRepository.findByTestId(testId);
        List<Long> questionIds = questions.stream().map(Question::getId).toList();
        List<AnswerOption> allOptions = answerOptionRepository.findByQuestionIds(questionIds);

        Map<Long, List<Long>> correctAnswers = allOptions.stream()
                .filter(AnswerOption::isCorrect)
                .collect(Collectors.groupingBy(
                    opt -> opt.getQuestion().getId(),
                    Collectors.mapping(AnswerOption::getId, Collectors.toList())
                ));

        int totalQuestions = questions.size();
        int correctCount = 0;

        for (Question question : questions) {
            List<Long> studentAnswers = request.getAnswers().getOrDefault(question.getId(), List.of());
            List<Long> expectedAnswers = correctAnswers.getOrDefault(question.getId(), List.of());

            if (studentAnswers.size() == expectedAnswers.size() 
                && studentAnswers.containsAll(expectedAnswers)) {
                correctCount++;
            }
        }

        int score = (totalQuestions > 0) ? (correctCount * 100 / totalQuestions) : 0;

        TestAttempt attempt = new TestAttempt();
        attempt.setTest(test);
        attempt.setStudent(student);
        attempt.setScore(score);

        int autoGrade = scoreToGrade(score);
        attempt.setTeacherGrade(autoGrade);

        TestAttempt savedAttempt = testAttemptRepository.save(attempt);

        Grade grade = gradeRepository.findByTestIdAndStudentId(test.getId(), student.getId())
                .orElseGet(Grade::new);
        grade.setStudent(student);
        grade.setTeacher(test.getCourse().getTeacher());
        grade.setSubject(test.getCourse().getSubject());
        grade.setCourse(test.getCourse());
        grade.setTest(test);
        grade.setValue(autoGrade);
        grade.setComment("Тест: " + test.getTitle() + " (" + score + "%)");
        gradeRepository.save(grade);

        for (Map.Entry<Long, List<Long>> entry : request.getAnswers().entrySet()) {
            Long questionId = entry.getKey();
            Question question = questions.stream()
                    .filter(q -> q.getId().equals(questionId))
                    .findFirst().orElse(null);

            if (question == null) continue;

            for (Long optionId : entry.getValue()) {
                AnswerOption option = allOptions.stream()
                        .filter(o -> o.getId().equals(optionId))
                        .findFirst().orElse(null);

                if (option == null) continue;

                TestAnswer answer = new TestAnswer();
                answer.setTestAttempt(savedAttempt);
                answer.setQuestion(question);
                answer.setAnswerOption(option);
                testAnswerRepository.save(answer);
            }
        }

        return toAttemptResponse(savedAttempt);
    }

    @Transactional(readOnly = true)
    public List<TestAttemptResponse> getMyAttempts(String studentEmail) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Студент не найден"));

        List<TestAttempt> attempts = testAttemptRepository.findByStudentId(student.getId());
        return attempts.stream()
                .map(this::toAttemptResponse)
                .toList();
    }

    private TestResponse toTestResponse(Test test, boolean includeQuestions) {
        List<TestResponse.QuestionResponse> questionResponses = null;
        int questionCount = 0;

        if (includeQuestions) {
            List<Question> questions = questionRepository.findByTestId(test.getId());
            questionCount = questions.size();

            questionResponses = questions.stream().map(q -> {
                List<AnswerOption> options = answerOptionRepository.findByQuestionId(q.getId());
                List<TestResponse.OptionResponse> optionResponses = options.stream()
                        .map(o -> new TestResponse.OptionResponse(o.getId(), o.getText()))
                        .toList();
                return new TestResponse.QuestionResponse(
                    q.getId(), q.getText(), q.getType().name(), optionResponses
                );
            }).toList();
        } else {
            questionCount = questionRepository.findByTestId(test.getId()).size();
        }

        return new TestResponse(
            test.getId(),
            test.getTitle(),
            test.getCourse().getId(),
            test.getCourse().getTitle(),
            test.getTimeLimitMinutes(),
            questionCount,
            questionResponses
        );
    }

    private TestAttemptResponse toAttemptResponse(TestAttempt attempt) {
        return new TestAttemptResponse(
            attempt.getId(),
            attempt.getTest().getId(),
            attempt.getTest().getTitle(),
            attempt.getStudent().getFirstName() + " " + attempt.getStudent().getLastName(),
            attempt.getScore(),
            attempt.getTeacherGrade(),
            attempt.getCreatedAt()
        );
    }
}
