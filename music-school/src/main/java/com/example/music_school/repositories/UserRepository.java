package com.example.music_school.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.music_school.entities.Role;
import com.example.music_school.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);

    @Query("SELECT DISTINCT s FROM Course c JOIN c.students s " +
           "WHERE c.teacher.id = :teacherId AND s.role = 'STUDENT'")
    List<User> findStudentsByTeacherId(@Param("teacherId") Long teacherId);

    @Query(value = "SELECT u FROM User u " +
                   "WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "   OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "   OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%'))",
           countQuery = "SELECT COUNT(u) FROM User u " +
                        "WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "   OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "   OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<User> findAllWithSearch(@Param("search") String search, Pageable pageable);

    @Query(value = "SELECT u FROM User u " +
                   "WHERE u.role = :role " +
                   "AND (LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "   OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "   OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')))",
           countQuery = "SELECT COUNT(u) FROM User u " +
                        "WHERE u.role = :role " +
                        "AND (LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "   OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "   OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> findAllWithRoleAndSearch(@Param("role") Role role,
                                        @Param("search") String search,
                                        Pageable pageable);

    boolean existsByRole(Role role);
}
