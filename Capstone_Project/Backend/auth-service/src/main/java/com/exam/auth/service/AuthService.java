package com.exam.auth.service;

import com.exam.auth.dto.AuthDtos.*;
import com.exam.auth.entity.AuditLog;
import com.exam.auth.entity.Role;
import com.exam.auth.entity.User;
import com.exam.auth.repository.AuditLogRepository;
import com.exam.auth.repository.RoleRepository;
import com.exam.auth.repository.UserRepository;
import com.exam.common.exception.BadRequestException;
import com.exam.common.exception.ConflictException;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.exception.ResourceNotFoundException;
import com.exam.common.security.JwtUtil;
import com.exam.common.security.UserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       AuditLogRepository auditLogRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse registerStudent(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        String roll = normalizeBlank(req.rollNumber());
        if (roll != null && userRepository.existsByRollNumberIgnoreCase(roll)) {
            throw new ConflictException("This roll number is already registered");
        }

        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseThrow(() -> new BadRequestException("ROLE_STUDENT is not configured"));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(studentRole);
        user.setDepartment(normalizeBlank(req.department()));
        user.setRollNumber(roll);
        user.setPhone(normalizeBlank(req.phone()));
        user.setActive(true);
        user = userRepository.save(user);

        recordAudit(user.getId(), user.getEmail(), studentRole.getName(),
                "STUDENT_REGISTERED", "USER", user.getId(), "New student registered: " + user.getFullName());

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ForbiddenException("Your account has been deactivated. Contact administrator.");
        }

        recordAudit(user.getId(), user.getEmail(), user.getRole().getName(),
                "USER_LOGIN", "USER", user.getId(), "User logged in");

        return buildAuthResponse(user);
    }

    @Transactional
    public void logout(UserPrincipal principal) {
        if (principal != null) {
            recordAudit(principal.id(), principal.email(), principal.role(),
                    "USER_LOGOUT", "USER", principal.id(), "User logged out");
        }
    }

    public UserDto getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toDto(user);
    }

    public List<UserDto> listUsers(String role, Boolean active, String q) {
        String roleFilter = normalizeRoleFilter(role);
        return userRepository.searchUsers(roleFilter, active, q == null ? null : q.trim())
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public UserDto createUser(CreateUserRequest req, UserPrincipal actor) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        String roll = normalizeBlank(req.rollNumber());
        if (roll != null && userRepository.existsByRollNumberIgnoreCase(roll)) {
            throw new ConflictException("This roll number is already registered");
        }
        String roleName = normalizeRole(req.role());
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new BadRequestException("Invalid role: " + req.role()));

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(role);
        user.setDepartment(normalizeBlank(req.department()));
        user.setRollNumber(roll);
        user.setPhone(normalizeBlank(req.phone()));
        user.setActive(true);
        user = userRepository.save(user);

        recordAudit(actor.id(), actor.email(), actor.role(),
                "USER_CREATED", "USER", user.getId(),
                "Created " + roleName + " account: " + user.getEmail());

        return toDto(user);
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest req, UserPrincipal actor) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String roll = normalizeBlank(req.rollNumber());
        if (roll != null && !roll.equalsIgnoreCase(user.getRollNumber() == null ? "" : user.getRollNumber())
                && userRepository.existsByRollNumberIgnoreCase(roll)) {
            throw new ConflictException("This roll number is already assigned to another user");
        }

        user.setFullName(req.fullName().trim());
        user.setDepartment(normalizeBlank(req.department()));
        user.setRollNumber(roll);
        user.setPhone(normalizeBlank(req.phone()));

        if (req.role() != null && !req.role().isBlank()) {
            String roleName = normalizeRole(req.role());
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new BadRequestException("Invalid role: " + req.role()));
            user.setRole(role);
        }

        user = userRepository.save(user);
        recordAudit(actor.id(), actor.email(), actor.role(),
                "USER_UPDATED", "USER", user.getId(), "Updated account: " + user.getEmail());
        return toDto(user);
    }

    @Transactional
    public UserDto setUserStatus(Long id, boolean active, UserPrincipal actor) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getId().equals(actor.id()) && !active) {
            throw new BadRequestException("You cannot deactivate your own admin account");
        }
        user.setActive(active);
        user = userRepository.save(user);

        recordAudit(actor.id(), actor.email(), actor.role(),
                active ? "USER_ACTIVATED" : "USER_DEACTIVATED", "USER", user.getId(),
                (active ? "Activated" : "Deactivated") + " account: " + user.getEmail());
        return toDto(user);
    }

    public List<Long> getAllActiveStudentIds() {
        return userRepository.findAllActiveStudentIds();
    }

    public UserDto getUserBasic(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toDto(user);
    }

    @Transactional
    public void recordAudit(Long userId, String email, String role, String action,
                            String entityType, Long entityId, String details) {
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setUserEmail(email);
        log.setUserRole(role);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details != null && details.length() > 495 ? details.substring(0, 495) : details);
        auditLogRepository.save(log);
    }

    public List<AuditLog> getRecentAuditLogs() {
        return auditLogRepository.findTop30ByOrderByCreatedAtDesc();
    }

    private AuthResponse buildAuthResponse(User user) {
        UserPrincipal principal = new UserPrincipal(
                user.getId(), user.getEmail(), user.getFullName(), user.getRole().getName());
        String token = jwtUtil.generateToken(principal);
        return new AuthResponse(token, "Bearer", jwtUtil.getExpirationMs(), toDto(user));
    }

    public UserDto toDto(User u) {
        return new UserDto(
                u.getId(), u.getFullName(), u.getEmail(), u.getRole().getName(),
                u.getDepartment(), u.getRollNumber(), u.getPhone(), u.getActive(), u.getCreatedAt()
        );
    }

    private String normalizeRole(String raw) {
        String r = raw.trim().toUpperCase();
        return r.startsWith("ROLE_") ? r : "ROLE_" + r;
    }

    private String normalizeRoleFilter(String raw) {
        if (raw == null || raw.isBlank() || "ALL".equalsIgnoreCase(raw)) return null;
        return normalizeRole(raw);
    }

    private String normalizeBlank(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
