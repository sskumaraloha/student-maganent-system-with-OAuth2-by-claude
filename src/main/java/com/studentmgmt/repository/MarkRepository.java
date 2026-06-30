package com.studentmgmt.repository;

import com.studentmgmt.entity.Mark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MarkRepository extends JpaRepository<Mark, UUID>, JpaSpecificationExecutor<Mark> {

    Page<Mark> findByStudentId(UUID studentId, Pageable pageable);

    Page<Mark> findByStudentIdAndSubjectId(UUID studentId, UUID subjectId, Pageable pageable);

    List<Mark> findByStudentIdAndAcademicYear(UUID studentId, String academicYear);

    boolean existsByStudentIdAndSubjectIdAndExamType(UUID studentId, UUID subjectId, String examType);
}
