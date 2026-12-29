package com.exam.auth.controller;

import com.exam.auth.dto.AuthDtos.*;
import com.exam.auth.service.AuthService;
import com.exam.common.dto.ApiResponse;
import com.exam.common.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDto>>> listUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(ApiResponse.ok(authService.listUsers(role, active, q)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDto>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            @AuthenticationPrincipal UserPrincipal actor) {
        UserDto created = authService.createUser(request, actor);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal UserPrincipal actor) {
        return ResponseEntity.ok(ApiResponse.ok("User updated successfully",
                authService.updateUser(id, request, actor)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserDto>> updateStatus(
            @PathVariable Long id,
            @RequestBody UserStatusRequest request,
            @AuthenticationPrincipal UserPrincipal actor) {
        boolean active = request.active() != null && request.active();
        UserDto updated = authService.setUserStatus(id, active, actor);
        return ResponseEntity.ok(ApiResponse.ok(
                active ? "Account activated" : "Account deactivated", updated));
    }

    @GetMapping("/internal/students/ids")
    public ResponseEntity<ApiResponse<List<Long>>> getActiveStudentIds() {
        return ResponseEntity.ok(ApiResponse.ok(authService.getAllActiveStudentIds()));
    }

    @GetMapping("/internal/basic/{id}")
    public ResponseEntity<ApiResponse<UserDto>> getUserBasic(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(authService.getUserBasic(id)));
    }
}
