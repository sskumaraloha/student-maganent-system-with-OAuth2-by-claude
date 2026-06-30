package com.studentmgmt.repository;

import com.studentmgmt.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, UUID>, JpaSpecificationExecutor<Teacher> {

    Optional<Teacher> findByEmployeeId(String employeeId);

    Optional<Teacher> findByUserId(UUID userId);

    boolean existsByEmployeeId(String employeeId);

    boolean existsByUserId(UUID userId);

    @Query("SELECT t FROM Teacher t JOIN t.user u WHERE " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(t.employeeId) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Teacher> searchTeachers(@Param("query") String query, Pageable pageable);

    Page<Teacher> findByDepartment(String department, Pageable pageable);
}
