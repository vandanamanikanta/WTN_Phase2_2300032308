package com.wipro.day06.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Student record used by CRUD REST endpoints")
public class Student {

    @Schema(description = "Auto-generated unique student ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long studentId;

    @NotBlank(message = "Student name is required")
    @Schema(description = "Full name of the student", example = "Aarav Patel")
    private String studentName;

    @NotBlank(message = "Department is required")
    @Schema(description = "Academic department", example = "CSE")
    private String department;

    @NotBlank @Email
    @Schema(description = "Valid email address", example = "aarav@college.edu")
    private String email;

    @DecimalMin("0.0") @DecimalMax("100.0")
    @Schema(description = "Marks obtained (0 to 100)", example = "88.5")
    private double marks;

    public Student() {}
    public Student(Long studentId, String studentName, String department, String email, double marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.email = email;
        this.marks = marks;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }
}
