package com.studentmgmt.repository;

import com.studentmgmt.entity.Attendance;
import com.studentmgmt.enums.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID>, JpaSpecificationExecutor<Attendance> {

    Optional<Attendance> findByStudentIdAndSubjectIdAndAttendanceDate(
            UUID studentId, UUID subjectId, LocalDate date);

    Page<Attendance> findByStudentId(UUID studentId, Pageable pageable);

    Page<Attendance> findByStudentIdAndAttendanceDateBetween(
            UUID studentId, LocalDate from, LocalDate to, Pageable pageable);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.subject.id = :subjectId AND a.status = :status")
    long countByStudentAndSubjectAndStatus(@Param("studentId") UUID studentId,
                                           @Param("subjectId") UUID subjectId,
                                           @Param("status") AttendanceStatus status);

    List<Attendance> findByStudentIdAndSubjectIdOrderByAttendanceDateDesc(UUID studentId, UUID subjectId);
}
