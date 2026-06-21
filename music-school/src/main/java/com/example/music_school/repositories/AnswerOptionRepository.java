package com.example.music_school.repositories;

import com.example.music_school.entities.AnswerOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {

    @Query("SELECT a FROM AnswerOption a WHERE a.question.id = :questionId")
    List<AnswerOption> findByQuestionId(@Param("questionId") Long questionId);

    @Query("SELECT a FROM AnswerOption a WHERE a.question.id IN :questionIds")
    List<AnswerOption> findByQuestionIds(@Param("questionIds") List<Long> questionIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM AnswerOption a WHERE a.question.test.course.id = :courseId")
    int deleteByCourseId(@Param("courseId") Long courseId);
}
