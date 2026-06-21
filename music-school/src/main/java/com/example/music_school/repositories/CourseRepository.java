package com.example.music_school.repositories;

import com.example.music_school.entities.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query(value = "SELECT DISTINCT c FROM Course c " +
                   "JOIN FETCH c.subject " +
                   "JOIN FETCH c.teacher " +
                   "JOIN c.students s " +
                   "WHERE s.id = :studentId",
           countQuery = "SELECT COUNT(DISTINCT c) FROM Course c " +
                        "JOIN c.students s " +
                        "WHERE s.id = :studentId")
    Page<Course> findByStudentId(@Param("studentId") Long studentId, Pageable pageable);

    @Query("SELECT c FROM Course c " +
           "JOIN FETCH c.subject " +
           "JOIN FETCH c.teacher " +
           "WHERE c.teacher.id = :teacherId")
    List<Course> findByTeacherId(@Param("teacherId") Long teacherId);

    @Query("SELECT DISTINCT c FROM Course c JOIN c.students s WHERE s.id = :studentId")
    List<Course> findByStudentIdAll(@Param("studentId") Long studentId);

    @Query("SELECT DISTINCT c FROM Course c " +
           "JOIN FETCH c.subject " +
           "JOIN FETCH c.teacher " +
           "ORDER BY c.id DESC")
    List<Course> findAllForAdmin();

    long countBySubjectId(Long subjectId);
}
