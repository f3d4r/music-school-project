package com.example.music_school.repositories;

import com.example.music_school.entities.TestAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestAttemptRepository extends JpaRepository<TestAttempt, Long> {

    @Query("SELECT ta FROM TestAttempt ta " +
           "JOIN FETCH ta.test " +
           "JOIN FETCH ta.student " +
           "WHERE ta.test.id = :testId " +
           "ORDER BY ta.createdAt DESC")
    List<TestAttempt> findByTestId(@Param("testId") Long testId);

    @Query("SELECT ta FROM TestAttempt ta " +
           "JOIN FETCH ta.test " +
           "WHERE ta.student.id = :studentId " +
           "ORDER BY ta.createdAt DESC")
    List<TestAttempt> findByStudentId(@Param("studentId") Long studentId);

    @Modifying
    @Query("DELETE FROM TestAttempt ta WHERE ta.student.id = :studentId")
    int deleteByStudentId(@Param("studentId") Long studentId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM TestAttempt ta WHERE ta.test.course.id = :courseId")
    int deleteByCourseId(@Param("courseId") Long courseId);
}
