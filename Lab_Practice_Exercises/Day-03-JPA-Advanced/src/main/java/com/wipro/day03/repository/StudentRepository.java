package com.wipro.day03.repository;

import com.wipro.day03.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Pagination + department filtering
    Page<Student> findByDepartment_NameIgnoreCase(String departmentName, Pageable pageable);

    // Custom JPQL Queries (Exercise 3)
    @Query("SELECT s FROM Student s WHERE s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopScorers(@Param("minMarks") double minMarks);

    @Query("SELECT s FROM Student s JOIN s.department d WHERE LOWER(d.name) = LOWER(:deptName)")
    List<Student> findStudentsByDepartmentJpql(@Param("deptName") String deptName);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE LOWER(c.courseName) = LOWER(:courseName)")
    List<Student> findStudentsEnrolledInCourse(@Param("courseName") String courseName);

    @Query("SELECT s.department.name, COUNT(s) FROM Student s GROUP BY s.department.name")
    List<Object[]> countStudentsByDepartment();
}
