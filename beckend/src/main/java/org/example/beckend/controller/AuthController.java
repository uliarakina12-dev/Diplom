package org.example.beckend.controller;


import lombok.RequiredArgsConstructor;
import org.example.beckend.dto.AuthResponse;
import org.example.beckend.dto.LoginRequest;
import org.example.beckend.service.TokenService;
import org.example.beckend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final TokenService tokenService;
    private final BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        String username = request.getEmail() != null ? request.getEmail() : request.getLogin();

        var user = userService.findByLogin(username);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).build();
        }

        String token = tokenService.generateToken(username);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("auth-token") String token) {
        tokenService.invalidateToken(token);
        return ResponseEntity.ok().build();
    }
}
