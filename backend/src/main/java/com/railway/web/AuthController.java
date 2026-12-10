package com.railway.web;

import com.railway.domain.User;
import com.railway.service.AuthService;
import com.railway.web.dto.Dtos.LoginRequest;
import com.railway.web.dto.Dtos.LoginResponse;
import com.railway.web.dto.Dtos.MeResponse;
import com.railway.web.dto.Dtos.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest r) {
        auth.register(r.username(), r.password());
        return Map.of("message", "Account created. You can log in now.");
    }

    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest r) {
        AuthService.LoginResult res = auth.login(r.username(), r.password());
        return new LoginResponse(res.token(), res.user().getUsername(), res.user().getRole());
    }

    @PostMapping("/auth/logout")
    public Map<String, String> logout(@RequestAttribute(AuthInterceptor.TOKEN_ATTR) String token) {
        auth.logout(token);
        return Map.of("message", "Logged out.");
    }

    @GetMapping("/auth/me")
    public MeResponse me(@RequestAttribute(AuthInterceptor.USER_ATTR) User user) {
        return new MeResponse(user.getUsername(), user.getRole());
    }
}
