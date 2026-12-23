package com.scoopsmart.controller;

import com.scoopsmart.exception.ApiException;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;

final class SessionUser {
    static final String KEY = "email";

    private SessionUser() {}

    static String require(HttpSession session) {
        if (session.getAttribute(KEY) instanceof String email) {
            return email;
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Please sign in.");
    }
}
