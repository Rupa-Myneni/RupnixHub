package com.ecommerce.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    // Test 1: Register a new user
    @Test
    void testRegisterUser() {

        User user = new User();

        user.setName("Test User");
        user.setEmail("testuser@example.com");
        user.setPassword("password123");

        when(userRepository.existsByEmail("testuser@example.com"))
                .thenReturn(false);

        when(userRepository.save(user))
                .thenReturn(user);

        User registeredUser = userService.registerUser(user);

        assertEquals("Test User", registeredUser.getName());
        assertEquals("testuser@example.com", registeredUser.getEmail());
        assertEquals("CUSTOMER", registeredUser.getRole());

        assertTrue(
                new BCryptPasswordEncoder().matches(
                        "password123",
                        registeredUser.getPassword()
                )
        );
    }

    // Test 2: Login with correct email and password
    @Test
    void testLoginUser() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        User user = new User();

        user.setName("Test User");
        user.setEmail("testuser@example.com");
        user.setPassword(encoder.encode("password123"));

        when(userRepository.findByEmail("testuser@example.com"))
                .thenReturn(Optional.of(user));

        User loggedInUser = userService.loginUser(
                "testuser@example.com",
                "password123"
        );

        assertSame(user, loggedInUser);
        assertEquals("testuser@example.com", loggedInUser.getEmail());
        assertEquals("Test User", loggedInUser.getName());
    }

    // Test 3: Reject incorrect password
    @Test
    void testLoginWithIncorrectPassword() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        User user = new User();

        user.setName("Test User");
        user.setEmail("testuser@example.com");
        user.setPassword(encoder.encode("password123"));

        when(userRepository.findByEmail("testuser@example.com"))
                .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.loginUser(
                        "testuser@example.com",
                        "wrongpassword"
                )
        );

        assertEquals(401, exception.getStatusCode().value());
    }

    // Test 4: Reject login when email does not exist
    @Test
    void testLoginWithNonExistingEmail() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.loginUser(
                        "unknown@example.com",
                        "password123"
                )
        );

        assertEquals(401, exception.getStatusCode().value());
    }
}