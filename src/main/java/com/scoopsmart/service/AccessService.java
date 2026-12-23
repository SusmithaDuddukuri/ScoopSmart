package com.scoopsmart.service;

import com.scoopsmart.exception.ApiException;
import com.scoopsmart.model.Role;
import com.scoopsmart.model.User;
import com.scoopsmart.repository.UserRepository;
import java.util.Set;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AccessService {
    private final UserRepository users;

    public AccessService(UserRepository users) { this.users = users; }

    /** Reads the role from the database, so role changes apply immediately. */
    public User require(HttpSession session, Role... allowed) {
        User user = session.getAttribute("email") instanceof String email
                ? users.findByEmail(email).orElse(null) : null;
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in.");
        }
        if (!Set.of(allowed).contains(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your role cannot access this.");
        }
        return user;
    }
}
