package com.example.music_school.repositories;

import com.example.music_school.entities.CourseMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseMaterialRepository extends JpaRepository<CourseMaterial, Long> {

    @Query("SELECT m FROM CourseMaterial m " +
           "WHERE m.course.id = :courseId " +
           "ORDER BY m.orderIndex ASC")
    List<CourseMaterial> findByCourseId(@Param("courseId") Long courseId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM CourseMaterial m WHERE m.course.id = :courseId")
    int deleteByCourseId(@Param("courseId") Long courseId);
}
