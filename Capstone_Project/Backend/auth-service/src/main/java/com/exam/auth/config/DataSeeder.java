package com.exam.auth.config;

import com.exam.auth.entity.Role;
import com.exam.auth.entity.User;
import com.exam.auth.repository.RoleRepository;
import com.exam.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Role adminRole = ensureRole("ROLE_ADMIN", "Platform administrator with full system control");
        Role facultyRole = ensureRole("ROLE_FACULTY", "Faculty member who manages questions and exams");
        Role studentRole = ensureRole("ROLE_STUDENT", "Student who attends exams and views results");

        ensureUser("System Administrator", "admin@examportal.com", "Admin@123", adminRole, "Administration", null, "9000000001");
        ensureUser("Dr. Priya Sharma", "faculty@examportal.com", "Faculty@123", facultyRole, "Computer Science", null, "9000000002");
        ensureUser("Prof. Rajesh Verma", "rajesh.verma@examportal.com", "Faculty@123", facultyRole, "Information Technology", null, "9000000003");
        ensureUser("Aarav Patel", "student@examportal.com", "Student@123", studentRole, "Computer Science", "CS2026-001", "9000000011");
        ensureUser("Ananya Nair", "ananya@examportal.com", "Student@123", studentRole, "Computer Science", "CS2026-002", "9000000012");
        ensureUser("Rohan Kulkarni", "rohan@examportal.com", "Student@123", studentRole, "Information Technology", "IT2026-003", "9000000013");
    }

    private Role ensureRole(String name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name, description)));
    }

    private void ensureUser(String fullName, String email, String rawPassword, Role role,
                            String department, String rollNumber, String phone) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User u = new User();
        u.setFullName(fullName);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setDepartment(department);
        u.setRollNumber(rollNumber);
        u.setPhone(phone);
        u.setActive(true);
        userRepository.save(u);
    }
}
