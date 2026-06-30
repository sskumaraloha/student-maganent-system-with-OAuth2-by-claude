package com.studentmgmt.repository;

import com.studentmgmt.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, UUID>, JpaSpecificationExecutor<Classroom> {

    List<Classroom> findByTeacherId(UUID teacherId);

    List<Classroom> findByGradeLevel(String gradeLevel);

    boolean existsByNameAndAcademicYear(String name, String academicYear);
}
