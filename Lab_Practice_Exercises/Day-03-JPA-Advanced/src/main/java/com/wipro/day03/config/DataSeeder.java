package com.wipro.day03.config;

import com.wipro.day03.entity.Address;
import com.wipro.day03.entity.Course;
import com.wipro.day03.entity.Department;
import com.wipro.day03.entity.Student;
import com.wipro.day03.repository.CourseRepository;
import com.wipro.day03.repository.DepartmentRepository;
import com.wipro.day03.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public DataSeeder(StudentRepository studentRepository,
                      DepartmentRepository departmentRepository,
                      CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) return;

        Department cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));

        Course javaCourse = courseRepository.save(new Course("Java Full Stack", 4));
        Course dbms = courseRepository.save(new Course("DBMS", 3));
        Course spring = courseRepository.save(new Course("Spring Boot", 4));

        Student s1 = new Student("Aarav Patel", "aarav@adv.edu", 88.0,
                new Address("MG Road", "Hyderabad", "Telangana", "500001"), cse);
        s1.setCourses(Set.of(javaCourse, spring));

        Student s2 = new Student("Diya Nair", "diya@adv.edu", 94.5,
                new Address("MG Street", "Bengaluru", "Karnataka", "560001"), ece);
        s2.setCourses(Set.of(dbms));

        Student s3 = new Student("Rohan Kulkarni", "rohan@adv.edu", 76.0,
                new Address("FC Road", "Pune", "Maharashtra", "411004"), cse);
        s3.setCourses(Set.of(javaCourse, dbms));

        Student s4 = new Student("Meera Iyer", "meera@adv.edu", 91.0,
                new Address("Anna Nagar", "Chennai", "Tamil Nadu", "600040"), cse);
        s4.setCourses(Set.of(spring, dbms));

        Student s5 = new Student("Vikram Reddy", "vikram@adv.edu", 68.5,
                new Address("Banjara Hills", "Hyderabad", "Telangana", "500034"), ece);
        s5.setCourses(Set.of(javaCourse));

        studentRepository.saveAll(List.of(s1, s2, s3, s4, s5));
    }
}
