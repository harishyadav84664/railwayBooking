package com.railway.web;

import com.railway.domain.User;
import com.railway.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Requires "Authorization: Bearer <token>" on every /api request except login, register and health. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USER_ATTR = "currentUser";
    public static final String TOKEN_ATTR = "currentToken";

    private final AuthService auth;

    public AuthInterceptor(AuthService auth) {
        this.auth = auth;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // CORS pre-flight
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw ApiException.unauthorized("Please log in.");
        }
        String token = header.substring(7).trim();
        User user = auth.authenticate(token)
                .orElseThrow(() -> ApiException.unauthorized("Session expired. Please log in again."));
        request.setAttribute(USER_ATTR, user);
        request.setAttribute(TOKEN_ATTR, token);
        return true;
    }
}
