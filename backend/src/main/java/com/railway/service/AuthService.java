package com.railway.service;

import com.railway.domain.AuthToken;
import com.railway.domain.User;
import com.railway.repository.AuthTokenRepository;
import com.railway.repository.UserRepository;
import com.railway.web.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository users;
    private final AuthTokenRepository tokens;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();
    private final long tokenHours;

    public AuthService(UserRepository users, AuthTokenRepository tokens,
                       @Value("${app.token-hours:12}") long tokenHours) {
        this.users = users;
        this.tokens = tokens;
        this.tokenHours = tokenHours;
    }

    @Transactional
    public void register(String username, String password) {
        String name = username.trim();
        if (name.length() < 3) {
            throw ApiException.badRequest("Username must have 3 to 50 characters.");
        }
        if (users.existsByUsername(name)) {
            throw ApiException.conflict("Username already exists.");
        }
        try {
            users.saveAndFlush(new User(name, encoder.encode(password), "USER"));
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("Username already exists.");
        }
    }

    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    /** @return the plain bearer token (shown to the client once, never stored) */
    @Transactional
    public LoginResult login(String username, String password) {
        Optional<User> found = users.findByUsername(username.trim());
        if (found.isEmpty() || !encoder.matches(password, found.get().getPasswordHash())) {
            throw ApiException.unauthorized("Invalid username or password.");
        }
        tokens.deleteExpired(LocalDateTime.now());
        byte[] raw = new byte[32];
        random.nextBytes(raw);
        String token = HexFormat.of().formatHex(raw);
        tokens.save(new AuthToken(sha256(token), found.get(), LocalDateTime.now().plusHours(tokenHours)));
        return new LoginResult(token, found.get());
    }

    public record LoginResult(String token, User user) {
    }

    /** @return the user for a valid, unexpired token */
    @Transactional(readOnly = true)
    public Optional<User> authenticate(String token) {
        return tokens.findById(sha256(token))
                .filter(t -> t.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(AuthToken::getUser);
    }

    @Transactional
    public void logout(String token) {
        tokens.deleteById(sha256(token));
    }

    static String sha256(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
