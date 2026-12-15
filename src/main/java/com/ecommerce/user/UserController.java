package com.ecommerce.user;

import com.ecommerce.security.JwtService;

import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(
    name = "Users",
    description = "User registration and authentication APIs"
)
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(
            @Valid @RequestBody User user) {

        User savedUser = userService.registerUser(user);

        Map<String, Object> response = Map.of(
                "message", "User registered successfully!",
                "id", savedUser.getId(),
                "name", savedUser.getName(),
                "email", savedUser.getEmail()
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Login an existing user
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(
            @Valid @RequestBody LoginRequest request) {

        User user = userService.loginUser(
                request.email(),
                request.password()
        );

        String token = jwtService.generateToken(user.getEmail());

        Map<String, Object> response = Map.of(
                "message", "Login successful!",
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "token", token
        );

        return ResponseEntity.ok(response);
    }

    public record LoginRequest(
            @NotBlank(message = "Email cannot be empty")
            @Email(message = "Please enter a valid email")
            String email,

            @NotBlank(message = "Password cannot be empty")
            String password
    ) {
    }
}