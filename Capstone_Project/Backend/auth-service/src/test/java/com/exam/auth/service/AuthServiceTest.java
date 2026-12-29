package com.exam.auth.service;

import com.exam.auth.dto.AuthDtos.*;
import com.exam.auth.entity.Role;
import com.exam.auth.entity.User;
import com.exam.auth.repository.AuditLogRepository;
import com.exam.auth.repository.RoleRepository;
import com.exam.auth.repository.UserRepository;
import com.exam.common.exception.BadRequestException;
import com.exam.common.exception.ConflictException;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private AuditLogRepository auditLogRepository;

    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtUtil = new JwtUtil("TestJwtSecretKeyForUnitTestsMustBeAtLeast32BytesLong!", 3600000);
        authService = new AuthService(userRepository, roleRepository, auditLogRepository, passwordEncoder, jwtUtil);
    }

    @Test
    void validLoginReturnsJwtAndUser() {
        Role role = new Role("ROLE_STUDENT", "Student");
        role.setId(3L);
        User user = new User();
        user.setId(10L);
        user.setFullName("Test Student");
        user.setEmail("student@test.com");
        user.setPasswordHash(passwordEncoder.encode("Secret@123"));
        user.setRole(role);
        user.setActive(true);

        when(userRepository.findByEmailIgnoreCase("student@test.com")).thenReturn(Optional.of(user));
        AuthResponse response = authService.login(new LoginRequest("student@test.com", "Secret@123"));

        assertNotNull(response.token());
        assertTrue(jwtUtil.isValid(response.token()));
        assertEquals("ROLE_STUDENT", response.user().role());
        assertEquals("student@test.com", jwtUtil.parseToken(response.token()).email());
    }

    @Test
    void invalidPasswordThrowsBadRequest() {
        Role role = new Role("ROLE_STUDENT", "Student");
        User user = new User();
        user.setId(10L);
        user.setEmail("student@test.com");
        user.setPasswordHash(passwordEncoder.encode("Correct@123"));
        user.setRole(role);
        user.setActive(true);

        when(userRepository.findByEmailIgnoreCase("student@test.com")).thenReturn(Optional.of(user));
        assertThrows(BadRequestException.class,
                () -> authService.login(new LoginRequest("student@test.com", "WrongPassword")));
    }

    @Test
    void deactivatedUserCannotLogin() {
        Role role = new Role("ROLE_STUDENT", "Student");
        User user = new User();
        user.setId(10L);
        user.setEmail("inactive@test.com");
        user.setPasswordHash(passwordEncoder.encode("Secret@123"));
        user.setRole(role);
        user.setActive(false);

        when(userRepository.findByEmailIgnoreCase("inactive@test.com")).thenReturn(Optional.of(user));
        assertThrows(ForbiddenException.class,
                () -> authService.login(new LoginRequest("inactive@test.com", "Secret@123")));
    }

    @Test
    void duplicateRegistrationThrowsConflict() {
        when(userRepository.existsByEmailIgnoreCase("dup@test.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> authService.registerStudent(
                new RegisterRequest("Dup User", "dup@test.com", "Secret@123", "CS", "CS01", "9999999999")));
    }

    @Test
    void validStudentRegistrationAssignsStudentRole() {
        Role studentRole = new Role("ROLE_STUDENT", "Student");
        when(userRepository.existsByEmailIgnoreCase("new@test.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_STUDENT")).thenReturn(Optional.of(studentRole));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        AuthResponse res = authService.registerStudent(
                new RegisterRequest("New Student", "new@test.com", "Secret@123", "CS", "CS42", "9999999999"));
        assertEquals("ROLE_STUDENT", res.user().role());
        assertEquals(42L, res.user().id());
        assertNotNull(res.token());
    }
}
