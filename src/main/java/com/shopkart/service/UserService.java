
package com.shopkart.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.shopkart.dto.LoginRequest;
import com.shopkart.dto.LoginResponse;
import com.shopkart.entity.User;
import com.shopkart.entity.UserRole;
import com.shopkart.repository.UserRepository;
import com.shopkart.security.JwtService;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Register user
    public User registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        // Assign default CUSTOMER role
        user.setRole(UserRole.CUSTOMER);

        // Encrypt password using BCrypt
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    // Login user
    public LoginResponse loginUser(LoginRequest request) {

        // Find user using email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // Verify password using BCrypt
        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Check whether user has a role
        if (user.getRole() == null) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User role is not assigned"
            );
        }

        // Get user role
        String role = user.getRole().name();

        // Generate JWT token
        String token = jwtService.generateToken(
                user.getEmail(),
                role
        );

        // Return login response with JWT token
        return new LoginResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                role,
                token,
                "Login successful"
        );
    }
}
