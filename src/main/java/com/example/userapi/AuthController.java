package com.example.userapi;

import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    // DTO: the client sends a raw password, never a hash
    public record Credentials(String username, String password) {}

    private final UserRepository users;

    public AuthController(UserRepository users) {
        this.users = users;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody Credentials c) {
        if (c.username() == null || c.username().isBlank() || !PasswordUtil.isValid(c.password())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Username required; password must be 8 to 72 bytes"));
        }
        if (users.existsByUsername(c.username())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Username already taken"));
        }
        users.save(new User(c.username(), PasswordUtil.hash(c.password())));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Registered"));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Credentials c) {
        boolean ok = c.username() != null && c.password() != null
                && users.findByUsername(c.username())
                        .map(u -> PasswordUtil.matches(c.password(), u.getPasswordHash()))
                        .orElse(false);
        if (!ok) {
            // same message for unknown user and wrong password
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }
        // placeholder only, not a real JWT
        return ResponseEntity.ok(Map.of("token", "jwt-placeholder-" + UUID.randomUUID()));
    }
}
