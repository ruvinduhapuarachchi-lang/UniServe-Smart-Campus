package com.uniserve.auth;

import com.uniserve.audit.AuditService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final JdbcTemplate db;
    private final JwtService jwt;
    private final AuditService audit;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    public AuthService(JdbcTemplate db, JwtService jwt, AuditService audit) {
        this.db = db;
        this.jwt = jwt;
        this.audit = audit;
    }

    public Map<String, Object> login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }

        // the ? keeps user input separate from the SQL
        List<Map<String, Object>> rows = db.queryForList("SELECT * FROM users WHERE email = ?", email.trim());
        Map<String, Object> row = rows.isEmpty() ? null : rows.get(0);

        if (row == null || !passwords.matches(password, (String) row.get("password_hash"))) {
            Integer userId = row == null ? null : number(row.get("user_id"));
            audit.log(userId, "LOGIN_FAILED", email.trim());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "The email or password is not correct.");
        }

        User user = toUser(row);
        if (!user.active()) {
            audit.log(user.userId(), "LOGIN_FAILED", user.email());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This account is switched off. Contact the system administrator.");
        }

        String token = jwt.createToken(user.userId(), number(row.get("token_version")));
        audit.log(user.userId(), "LOGIN", user.email());

        return Map.of("token", token, "user", user);
    }

    // Older tokens stop working because the version number changes
    public void logout(String header) {
        User user = requireLogin(header);
        db.update("UPDATE users SET token_version = token_version + 1 WHERE user_id = ?", user.userId());
        audit.log(user.userId(), "LOGOUT", user.email());
    }

    // Returns the logged-in user, or stops the request with 401
    public User requireLogin(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");
        }

        Claims claims;
        try {
            claims = jwt.readToken(header.substring(7));
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }

        List<Map<String, Object>> rows = db.queryForList(
                "SELECT * FROM users WHERE user_id = ?", Integer.parseInt(claims.getSubject()));

        if (rows.isEmpty()
                || !toUser(rows.get(0)).active()
                || number(rows.get(0).get("token_version")) != claims.get("version", Integer.class)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session ended. Please log in again");
        }

        return toUser(rows.get(0));
    }

    // Returns the user only if they have one of the given roles, or stops with 403
    public User requireRole(String header, String... roles) {
        User user = requireLogin(header);

        if (!Arrays.asList(roles).contains(user.role())) {
            audit.log(user.userId(), "ACCESS_DENIED", user.email());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to do this");
        }

        return user;
    }

    private User toUser(Map<String, Object> row) {
        return new User(
                number(row.get("user_id")),
                (String) row.get("full_name"),
                (String) row.get("email"),
                (String) row.get("role"),
                "ACTIVE".equals(row.get("account_status")));
    }

    private int number(Object value) {
        return ((Number) value).intValue();
    }
}
