package org.example.medicalappointment.user.repository;

import org.example.medicalappointment.user.entity.User;
import org.example.medicalappointment.user.enums.UserRole;
import org.example.medicalappointment.user.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
        SELECT u FROM User u
        WHERE (:role IS NULL OR u.role = :role)
        AND (:status IS NULL OR u.status = :status)
        ORDER BY u.createdAt DESC
        """)
    Page<User> findAllFiltered(
        @Param("role") UserRole role,
        @Param("status") UserStatus status,
        Pageable pageable);

    @Query(value = """
        SELECT u.id, u.email, u.role, u.status, u.created_at,
               COALESCE(p.full_name, d.full_name, 'Administrator') AS full_name,
               u.lock_reason, u.locked_at
        FROM users u
        LEFT JOIN patients p ON p.id = u.id
        LEFT JOIN doctors d ON d.id = u.id
        WHERE (:role IS NULL OR u.role = CAST(:role AS VARCHAR))
        AND (:status IS NULL OR u.status = CAST(:status AS VARCHAR))
        ORDER BY u.created_at DESC
        """,
        countQuery = """
        SELECT COUNT(*) FROM users u
        WHERE (:role IS NULL OR u.role = CAST(:role AS VARCHAR))
        AND (:status IS NULL OR u.status = CAST(:status AS VARCHAR))
        """,
        nativeQuery = true)
    Page<Object[]> findAllFilteredWithNames(
        @Param("role") String role,
        @Param("status") String status,
        Pageable pageable);
}
