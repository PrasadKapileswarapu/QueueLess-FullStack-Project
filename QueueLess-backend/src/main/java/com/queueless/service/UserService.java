package com.queueless.service;

import com.queueless.dto.Dtos.*;
import com.queueless.exception.ApiException;
import com.queueless.model.Role;
import com.queueless.model.User;
import com.queueless.repository.UserRepository;
import com.queueless.security.JwtUtil;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository users, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.users = users;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    /** Public registration always creates a CUSTOMER. */
    public AuthResponse register(RegisterRequest request) {
        return toAuth(create(request, Role.CUSTOMER));
    }

    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email().trim().toLowerCase())
                .filter(u -> u.isActive() && encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return toAuth(user);
    }

    public UserResponse addStaff(RegisterRequest request) {
        return UserResponse.of(create(request, Role.STAFF));
    }

    public List<UserResponse> list(Role role) {
        return users.findByRoleOrderByName(role).stream().map(UserResponse::of).toList();
    }

    public UserResponse setStaffActive(Long id, boolean active) {
        User staff = users.findById(id)
                .filter(u -> u.getRole() == Role.STAFF)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff member not found"));
        staff.setActive(active);
        return UserResponse.of(users.save(staff));
    }

    private User create(RegisterRequest request, Role role) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        return users.save(new User(request.name().trim(), email, encoder.encode(request.password()), role));
    }

    private AuthResponse toAuth(User user) {
        return new AuthResponse(jwtUtil.createToken(user.getEmail()), user.getName(), user.getEmail(), user.getRole());
    }
}
