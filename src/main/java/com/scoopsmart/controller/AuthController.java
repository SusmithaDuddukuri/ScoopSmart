package com.scoopsmart.controller;

import com.scoopsmart.dto.Credentials;
import com.scoopsmart.dto.RegisterRequest;
import com.scoopsmart.dto.UserResponse;
import com.scoopsmart.model.User;
import com.scoopsmart.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    public UserResponse register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request) {
        return startSession(auth.register(body.name(), body.email(), body.password()), request);
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody Credentials body, HttpServletRequest request) {
        return startSession(auth.authenticate(body.email(), body.password()), request);
    }

    @GetMapping("/me")
    public UserResponse me(HttpSession session) {
        return UserResponse.from(auth.find(SessionUser.require(session)));
    }

    @PostMapping("/logout")
    public void logout(HttpSession session) { session.invalidate(); }

    private UserResponse startSession(User user, HttpServletRequest request) {
        request.getSession(true);
        request.changeSessionId();
        request.getSession().setAttribute(SessionUser.KEY, user.getEmail());
        return UserResponse.from(user);
    }
}
