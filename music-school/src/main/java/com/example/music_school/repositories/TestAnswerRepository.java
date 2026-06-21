package com.example.music_school.repositories;

import com.example.music_school.entities.TestAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TestAnswerRepository extends JpaRepository<TestAnswer, Long> {

    @Modifying
    @Query("DELETE FROM TestAnswer ans WHERE ans.testAttempt.student.id = :studentId")
    int deleteByStudentId(@Param("studentId") Long studentId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM TestAnswer ans WHERE ans.testAttempt.test.course.id = :courseId")
    int deleteByCourseId(@Param("courseId") Long courseId);
}