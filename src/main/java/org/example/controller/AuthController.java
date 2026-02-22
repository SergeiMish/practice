package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.model.dto.JwtResponse;
import org.example.model.dto.LoginRequest;
import org.example.security.service.OurUserDetailedService;
import org.example.security.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final OurUserDetailedService userDetailsService;
    private final JwtUtil jwtUtil;

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            userDetailsService.resetFailedAttempts(request.getUsername());

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            String token = jwtUtil.generateToken(userDetails);

            log.info("✅ Успешный вход: пользователь '{}' с IP: {}", request.getUsername());

            return ResponseEntity.ok(new JwtResponse(token));

        } catch (BadCredentialsException e) {
            userDetailsService.increaseFailedAttempts(request.getUsername());
            log.warn("❌ Неудачная попытка входа: пользователь '{}'", request.getUsername());
            return ResponseEntity.status(401).body("Неверный логин или пароль");
        }
    }

    @PostMapping("/admin/unlock")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<String> unlockUser(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        userDetailsService.unlockUser(username);
        log.info("🔓 Аккаунт разблокирован администратором: '{}'", username);
        return ResponseEntity.ok("Аккаунт разблокирован: " + username);
    }
}