package com.exam.auth.repository;

import com.exam.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRollNumberIgnoreCase(String rollNumber);
    long countByRole_Name(String roleName);
    long countByActive(Boolean active);

    @Query("SELECT u.id FROM User u WHERE u.role.name = 'ROLE_STUDENT' AND u.active = true")
    List<Long> findAllActiveStudentIds();

    @Query("""
        SELECT u FROM User u
        WHERE (:role IS NULL OR :role = '' OR u.role.name = :role)
          AND (:active IS NULL OR u.active = :active)
          AND (:q IS NULL OR :q = '' OR
               LOWER(u.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(COALESCE(u.rollNumber, '')) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(COALESCE(u.department, '')) LIKE LOWER(CONCAT('%', :q, '%')))
        ORDER BY u.createdAt DESC
        """)
    List<User> searchUsers(@Param("role") String role,
                           @Param("active") Boolean active,
                           @Param("q") String q);
}
