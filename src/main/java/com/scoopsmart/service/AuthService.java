package com.scoopsmart.service;

import com.scoopsmart.exception.ApiException;
import com.scoopsmart.model.User;
import com.scoopsmart.repository.UserRepository;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository users) { this.users = users; }

    public User register(String name, String email, String password) {
        String key = normalise(email);
        if (users.findByEmail(key).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "That account exists. Choose Sign in.");
        }
        return users.save(new User(name.trim(), key, encoder.encode(password)));
    }

    public User authenticate(String email, String password) {
        return users.findByEmail(normalise(email))
                .filter(user -> encoder.matches(password, user.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password."));
    }

    public User find(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in."));
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
