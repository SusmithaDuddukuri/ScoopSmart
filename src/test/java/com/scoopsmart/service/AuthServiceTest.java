
package com.scoopsmart.service;

import com.scoopsmart.exception.ApiException;
import com.scoopsmart.model.User;
import com.scoopsmart.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserRepository users;
    private AuthService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        service = new AuthService(users);
    }

    @Test
    void shouldRegisterUserWithNormalizedEmail() {
        when(users.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(users.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User registered = service.register(
                " Test User ",
                "USER@EXAMPLE.COM ",
                "password123"
        );

        assertEquals("Test User", registered.getName());
        assertEquals("user@example.com", registered.getEmail());
        assertNotEquals("password123", registered.getPasswordHash());

        verify(users).save(any(User.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        User existing = new User("Existing User", "user@example.com", "hash");

        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(existing));

        assertThrows(
                ApiException.class,
                () -> service.register("Another User", "USER@example.com", "password123")
        );

        verify(users, never()).save(any(User.class));
    }

    @Test
    void shouldAuthenticateWithCorrectPassword() {
        User user = new User("Test User", "user@example.com", "temporary");
        AuthService registrationService = new AuthService(users);

        when(users.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(users.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User registered = registrationService.register(
                "Test User",
                "user@example.com",
                "password123"
        );

        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(registered));

        User authenticated = service.authenticate(
                " USER@EXAMPLE.COM ",
                "password123"
        );

        assertEquals("user@example.com", authenticated.getEmail());
    }

    @Test
    void shouldRejectIncorrectPassword() {
        User user = new User("Test User", "user@example.com", "$2a$10$invalidhash");

        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThrows(
                ApiException.class,
                () -> service.authenticate("user@example.com", "wrong-password")
        );
    }

    @Test
    void shouldRejectUnknownUserDuringAuthentication() {
        when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(
                ApiException.class,
                () -> service.authenticate("missing@example.com", "password123")
        );
    }

    @Test
    void shouldFindExistingUser() {
        User user = new User("Test User", "user@example.com", "hash");

        when(users.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertEquals(user, service.find("user@example.com"));
    }

    @Test
    void shouldRejectMissingUserDuringFind() {
        when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(
                ApiException.class,
                () -> service.find("missing@example.com")
        );
    }
}
