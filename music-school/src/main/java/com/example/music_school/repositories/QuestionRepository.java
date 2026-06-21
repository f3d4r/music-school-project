package com.example.music_school.repositories;

import com.example.music_school.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("SELECT q FROM Question q WHERE q.test.id = :testId")
    List<Question> findByTestId(@Param("testId") Long testId);

    @Query("SELECT q FROM Question q WHERE q.test.course.id = :courseId")
    List<Question> findByCourseId(@Param("courseId") Long courseId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Question q WHERE q.test.course.id = :courseId")
    int deleteByCourseId(@Param("courseId") Long courseId);
}
