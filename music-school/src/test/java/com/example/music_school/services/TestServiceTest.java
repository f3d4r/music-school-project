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
@DisplayName("TestService unit tests")
class TestServiceTest {

    @Mock com.example.music_school.repositories.TestRepository testRepository;
    @Mock QuestionRepository    questionRepository;
    @Mock AnswerOptionRepository answerOptionRepository;
    @Mock TestAttemptRepository testAttemptRepository;
    @Mock TestAnswerRepository  testAnswerRepository;
    @Mock CourseRepository      courseRepository;
    @Mock UserRepository        userRepository;
    @Mock GradeRepository       gradeRepository;

    @InjectMocks TestService testService;

    private User buildUser(long id, String email, Role role) {
        User u = new User(); u.setId(id); u.setEmail(email);
        u.setFirstName("N"); u.setLastName("S"); u.setRole(role); u.setEnabled(true);
        return u;
    }

    private Course buildCourse(long id, User teacher) {
        Subject subj = new Subject(1L, "Music", null);
        Course c = new Course(); c.setId(id); c.setTitle("Course#" + id);
        c.setTeacher(teacher); c.setSubject(subj); c.setStudents(new HashSet<>());
        return c;
    }

    private com.example.music_school.entities.Test buildTest(long id, Course course) {
        com.example.music_school.entities.Test t = new com.example.music_school.entities.Test();
        t.setId(id); t.setTitle("Test#" + id); t.setCourse(course); t.setTimeLimitMinutes(30);
        return t;
    }

    private Question buildQ(long id, com.example.music_school.entities.Test test) {
        Question q = new Question(); q.setId(id); q.setText("Q" + id);
        q.setTest(test); q.setType(QuestionType.SINGLE_CHOICE);
        return q;
    }

    private AnswerOption buildOpt(long id, Question q, boolean correct) {
        AnswerOption o = new AnswerOption(); o.setId(id); o.setQuestion(q);
        o.setText("Opt" + id); o.setCorrect(correct);
        return o;
    }

    // createTest

    @Test
    @DisplayName("createTest: success")
    void createTest_success() {
        User teacher = buildUser(1L, "t@t.com", Role.TEACHER);
        Course course = buildCourse(1L, teacher);
        com.example.music_school.entities.Test savedTest = buildTest(10L, course);

        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(teacher));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(testRepository.save(any())).thenReturn(savedTest);
        when(questionRepository.save(any())).thenAnswer(inv -> { Question q = inv.getArgument(0); q.setId(100L); return q; });
        when(answerOptionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(questionRepository.findByTestId(10L)).thenReturn(Collections.emptyList());

        CreateTestRequest.AnswerOptionDto o1 = new CreateTestRequest.AnswerOptionDto(); o1.setText("Y"); o1.setCorrect(true);
        CreateTestRequest.AnswerOptionDto o2 = new CreateTestRequest.AnswerOptionDto(); o2.setText("N"); o2.setCorrect(false);
        CreateTestRequest.QuestionDto qDto = new CreateTestRequest.QuestionDto();
        qDto.setText("Q?"); qDto.setType("SINGLE_CHOICE"); qDto.setOptions(List.of(o1, o2));
        CreateTestRequest req = new CreateTestRequest();
        req.setTitle("Test#1"); req.setCourseId(1L); req.setTimeLimitMinutes(30); req.setQuestions(List.of(qDto));

        TestResponse resp = testService.createTest("t@t.com", req);
        assertThat(resp.getId()).isEqualTo(10L);
        verify(testRepository).save(any());
        verify(questionRepository).save(any());
    }

    @Test
    @DisplayName("createTest: not owner -> IllegalArgumentException")
    void createTest_notOwner() {
        User real = buildUser(1L, "owner@t.com", Role.TEACHER);
        User bad  = buildUser(2L, "bad@t.com",   Role.TEACHER);
        Course course = buildCourse(1L, real);
        when(userRepository.findByEmail("bad@t.com")).thenReturn(Optional.of(bad));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        CreateTestRequest req = new CreateTestRequest();
        req.setTitle("H"); req.setCourseId(1L); req.setTimeLimitMinutes(0); req.setQuestions(List.of());
        assertThatThrownBy(() -> testService.createTest("bad@t.com", req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("createTest: course not found -> IllegalArgumentException")
    void createTest_courseNotFound() {
        User teacher = buildUser(1L, "t@t.com", Role.TEACHER);
        when(userRepository.findByEmail("t@t.com")).thenReturn(Optional.of(teacher));
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());
        CreateTestRequest req = new CreateTestRequest();
        req.setCourseId(999L); req.setTitle("T"); req.setTimeLimitMinutes(0); req.setQuestions(List.of());
        assertThatThrownBy(() -> testService.createTest("t@t.com", req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // submitTest

    @Test
    @DisplayName("submitTest: student not enrolled -> IllegalArgumentException")
    void submitTest_notEnrolled() {
        User teacher = buildUser(1L, "t@t.com", Role.TEACHER);
        User student = buildUser(2L, "s@t.com",  Role.STUDENT);
        Course course = buildCourse(1L, teacher);
        com.example.music_school.entities.Test test = buildTest(1L, course);
        when(userRepository.findByEmail("s@t.com")).thenReturn(Optional.of(student));
        when(testRepository.findById(1L)).thenReturn(Optional.of(test));
        SubmitTestRequest req = new SubmitTestRequest(); req.setAnswers(Map.of());
        assertThatThrownBy(() -> testService.submitTest("s@t.com", 1L, req))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("submitTest: all correct -> score=100, grade=5")
    void submitTest_allCorrect() {
        User teacher = buildUser(1L, "t@t.com", Role.TEACHER);
        User student = buildUser(2L, "s@t.com",  Role.STUDENT);
        Course course = buildCourse(1L, teacher); course.getStudents().add(student);
        com.example.music_school.entities.Test test = buildTest(1L, course);
        Question q1 = buildQ(1L, test);
        AnswerOption correct = buildOpt(10L, q1, true);
        AnswerOption wrong   = buildOpt(11L, q1, false);
        TestAttempt savedAttempt = new TestAttempt(); savedAttempt.setId(99L); savedAttempt.setTest(test);
        savedAttempt.setStudent(student); savedAttempt.setScore(100); savedAttempt.setTeacherGrade(5);
        Grade savedGrade = new Grade(); savedGrade.setId(50L);
        when(userRepository.findByEmail("s@t.com")).thenReturn(Optional.of(student));
        when(testRepository.findById(1L)).thenReturn(Optional.of(test));
        when(questionRepository.findByTestId(1L)).thenReturn(List.of(q1));
        when(answerOptionRepository.findByQuestionIds(List.of(1L))).thenReturn(List.of(correct, wrong));
        when(testAttemptRepository.save(any())).thenReturn(savedAttempt);
        when(gradeRepository.findByTestIdAndStudentId(1L, 2L)).thenReturn(Optional.empty());
        when(gradeRepository.save(any())).thenReturn(savedGrade);
        SubmitTestRequest req = new SubmitTestRequest(); req.setAnswers(Map.of(1L, List.of(10L)));
        TestAttemptResponse resp = testService.submitTest("s@t.com", 1L, req);
        assertThat(resp.getScore()).isEqualTo(100);
        assertThat(resp.getTeacherGrade()).isEqualTo(5);
    }

    @Test
    @DisplayName("submitTest: none correct -> score=0, grade=2")
    void submitTest_noneCorrect() {
        User teacher = buildUser(1L, "t@t.com", Role.TEACHER);
        User student = buildUser(2L, "s@t.com",  Role.STUDENT);
        Course course = buildCourse(1L, teacher); course.getStudents().add(student);
        com.example.music_school.entities.Test test = buildTest(1L, course);
        Question q1 = buildQ(1L, test);
        AnswerOption correct = buildOpt(10L, q1, true);
        AnswerOption wrong   = buildOpt(11L, q1, false);
        TestAttempt savedAttempt = new TestAttempt(); savedAttempt.setId(99L); savedAttempt.setTest(test);
        savedAttempt.setStudent(student); savedAttempt.setScore(0); savedAttempt.setTeacherGrade(2);
        Grade savedGrade = new Grade(); savedGrade.setId(51L);
        when(userRepository.findByEmail("s@t.com")).thenReturn(Optional.of(student));
        when(testRepository.findById(1L)).thenReturn(Optional.of(test));
        when(questionRepository.findByTestId(1L)).thenReturn(List.of(q1));
        when(answerOptionRepository.findByQuestionIds(List.of(1L))).thenReturn(List.of(correct, wrong));
        when(testAttemptRepository.save(any())).thenReturn(savedAttempt);
        when(gradeRepository.findByTestIdAndStudentId(1L, 2L)).thenReturn(Optional.empty());
        when(gradeRepository.save(any())).thenReturn(savedGrade);
        SubmitTestRequest req = new SubmitTestRequest(); req.setAnswers(Map.of(1L, List.of(11L)));
        TestAttemptResponse resp = testService.submitTest("s@t.com", 1L, req);
        assertThat(resp.getScore()).isEqualTo(0);
        assertThat(resp.getTeacherGrade()).isEqualTo(2);
    }

    // scoreToGrade boundaries (via submitTest, 2 questions)

    private TestAttemptResponse runWith2Questions(int correctCount) {
        User teacher = buildUser(1L, "t@t.com", Role.TEACHER);
        User student = buildUser(2L, "s@t.com",  Role.STUDENT);
        Course course = buildCourse(1L, teacher); course.getStudents().add(student);
        com.example.music_school.entities.Test test = buildTest(1L, course);
        Question q1 = buildQ(1L, test); Question q2 = buildQ(2L, test);
        AnswerOption c1 = buildOpt(10L, q1, true);  AnswerOption w1 = buildOpt(11L, q1, false);
        AnswerOption c2 = buildOpt(20L, q2, true);  AnswerOption w2 = buildOpt(21L, q2, false);
        when(userRepository.findByEmail("s@t.com")).thenReturn(Optional.of(student));
        when(testRepository.findById(1L)).thenReturn(Optional.of(test));
        when(questionRepository.findByTestId(1L)).thenReturn(List.of(q1, q2));
        when(answerOptionRepository.findByQuestionIds(anyList())).thenReturn(List.of(c1, w1, c2, w2));
        when(testAttemptRepository.save(any())).thenAnswer(inv -> {
            TestAttempt a = inv.getArgument(0); a.setId(99L); a.setTest(test); a.setStudent(student); return a;
        });
        when(gradeRepository.findByTestIdAndStudentId(anyLong(), anyLong())).thenReturn(Optional.empty());
        when(gradeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Map<Long, List<Long>> ans = new HashMap<>();
        ans.put(1L, correctCount >= 1 ? List.of(10L) : List.of(11L));
        ans.put(2L, correctCount >= 2 ? List.of(20L) : List.of(21L));
        SubmitTestRequest req = new SubmitTestRequest(); req.setAnswers(ans);
        TestAttemptResponse resp = testService.submitTest("s@t.com", 1L, req);
        reset(userRepository, testRepository, questionRepository, answerOptionRepository,
              testAttemptRepository, gradeRepository);
        return resp;
    }

    @Test @DisplayName("scoreToGrade: 2/2 correct -> score=100, grade=5")
    void scoreGrade_100_grade5() { var r = runWith2Questions(2); assertThat(r.getScore()).isEqualTo(100); assertThat(r.getTeacherGrade()).isEqualTo(5); }

    @Test @DisplayName("scoreToGrade: 1/2 correct -> score=50, grade=3")
    void scoreGrade_50_grade3()  { var r = runWith2Questions(1); assertThat(r.getScore()).isEqualTo(50);  assertThat(r.getTeacherGrade()).isEqualTo(3); }

    @Test @DisplayName("scoreToGrade: 0/2 correct -> score=0, grade=2")
    void scoreGrade_0_grade2()   { var r = runWith2Questions(0); assertThat(r.getScore()).isEqualTo(0);   assertThat(r.getTeacherGrade()).isEqualTo(2); }

    // getMyAttempts

    @Test
    @DisplayName("getMyAttempts: student not found -> UsernameNotFoundException")
    void getMyAttempts_notFound() {
        when(userRepository.findByEmail("ghost@t.com")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> testService.getMyAttempts("ghost@t.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("getMyAttempts: returns attempts list")
    void getMyAttempts_success() {
        User student = buildUser(2L, "s@t.com", Role.STUDENT);
        when(userRepository.findByEmail("s@t.com")).thenReturn(Optional.of(student));
        when(testAttemptRepository.findByStudentId(2L)).thenReturn(Collections.emptyList());
        List<TestAttemptResponse> res = testService.getMyAttempts("s@t.com");
        assertThat(res).isEmpty();
        verify(testAttemptRepository).findByStudentId(2L);
    }

    // getTestsByCourse

    @Test
    @DisplayName("getTestsByCourse: not owner -> IllegalArgumentException")
    void getTestsByCourse_notOwner() {
        User real    = buildUser(1L, "owner@t.com", Role.TEACHER);
        User intruder = buildUser(2L, "bad@t.com",  Role.TEACHER);
        Course course = buildCourse(1L, real);
        when(userRepository.findByEmail("bad@t.com")).thenReturn(Optional.of(intruder));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        assertThatThrownBy(() -> testService.getTestsByCourse("bad@t.com", 1L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // getCourseTestsForStudent

    @Test
    @DisplayName("getCourseTestsForStudent: not enrolled -> IllegalArgumentException")
    void getCourseTestsForStudent_notEnrolled() {
        User teacher = buildUser(1L, "t@t.com", Role.TEACHER);
        User student = buildUser(2L, "s@t.com", Role.STUDENT);
        Course course = buildCourse(1L, teacher);
        when(userRepository.findByEmail("s@t.com")).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        assertThatThrownBy(() -> testService.getCourseTestsForStudent("s@t.com", 1L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}