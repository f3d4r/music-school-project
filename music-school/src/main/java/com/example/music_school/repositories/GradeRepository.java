package com.example.music_school.repositories;

import com.example.music_school.entities.Grade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    @Query(value = "SELECT g FROM Grade g " +
                   "JOIN FETCH g.subject " +
                   "JOIN FETCH g.teacher " +
                   "LEFT JOIN FETCH g.course " +
                   "LEFT JOIN FETCH g.lesson " +
                   "WHERE g.student.id = :studentId " +
                   "AND (:subjectId IS NULL OR g.subject.id = :subjectId)",
           countQuery = "SELECT COUNT(g) FROM Grade g " +
                        "WHERE g.student.id = :studentId " +
                        "AND (:subjectId IS NULL OR g.subject.id = :subjectId)")
    Page<Grade> findByStudentId(@Param("studentId") Long studentId,
                                 @Param("subjectId") Long subjectId,
                                 Pageable pageable);

    @Query(value = "SELECT g FROM Grade g " +
                   "JOIN FETCH g.subject " +
                   "JOIN FETCH g.student " +
                   "LEFT JOIN FETCH g.course " +
                   "LEFT JOIN FETCH g.lesson " +
                   "WHERE g.teacher.id = :teacherId " +
                   "AND (:subjectId IS NULL OR g.subject.id = :subjectId)",
           countQuery = "SELECT COUNT(g) FROM Grade g " +
                        "WHERE g.teacher.id = :teacherId " +
                        "AND (:subjectId IS NULL OR g.subject.id = :subjectId)")
    Page<Grade> findByTeacherId(@Param("teacherId") Long teacherId,
                                 @Param("subjectId") Long subjectId,
                                 Pageable pageable);

    @Query(value = "SELECT g FROM Grade g " +
                   "JOIN FETCH g.subject " +
                   "JOIN FETCH g.student " +
                   "LEFT JOIN FETCH g.course " +
                   "LEFT JOIN FETCH g.lesson " +
                   "WHERE g.teacher.id = :teacherId " +
                   "AND g.student.id = :studentId",
           countQuery = "SELECT COUNT(g) FROM Grade g " +
                        "WHERE g.teacher.id = :teacherId " +
                        "AND g.student.id = :studentId")
    Page<Grade> findByTeacherIdAndStudentId(@Param("teacherId") Long teacherId,
                                             @Param("studentId") Long studentId,
                                             Pageable pageable);

    @Query(value = "SELECT g FROM Grade g " +
                   "JOIN FETCH g.subject " +
                   "JOIN FETCH g.student " +
                   "LEFT JOIN FETCH g.course " +
                   "LEFT JOIN FETCH g.lesson " +
                   "WHERE g.course.id = :courseId",
           countQuery = "SELECT COUNT(g) FROM Grade g " +
                        "WHERE g.course.id = :courseId")
    Page<Grade> findByCourseId(@Param("courseId") Long courseId, Pageable pageable);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Grade g WHERE g.course.id = :courseId")
    int deleteByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT g FROM Grade g WHERE g.test.id = :testId AND g.student.id = :studentId")
    Optional<Grade> findByTestIdAndStudentId(@Param("testId") Long testId,
                                             @Param("studentId") Long studentId);

    @Modifying
    @Query("DELETE FROM Grade g WHERE g.student.id = :studentId")
    int deleteByStudentId(@Param("studentId") Long studentId);

    @Modifying
    @Query("DELETE FROM Grade g WHERE g.teacher.id = :teacherId")
    int deleteByTeacherId(@Param("teacherId") Long teacherId);
}
