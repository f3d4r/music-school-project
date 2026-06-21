package com.example.music_school.repositories;

import com.example.music_school.entities.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestRepository extends JpaRepository<Test, Long> {

    @Query("SELECT t FROM Test t JOIN FETCH t.course WHERE t.course.id = :courseId")
    List<Test> findByCourseId(@Param("courseId") Long courseId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Test t WHERE t.course.id = :courseId")
    int deleteByCourseId(@Param("courseId") Long courseId);
}
