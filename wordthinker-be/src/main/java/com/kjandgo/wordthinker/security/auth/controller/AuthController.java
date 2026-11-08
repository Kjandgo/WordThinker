package com.kjandgo.wordthinker.security.auth.controller;

import com.kjandgo.wordthinker.security.auth.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {

        if (refreshToken == null || refreshToken.isEmpty())
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body(Map.of(
                    "errorCode", "REFRESH_TOKEN_NOT_EXISTS",
                    "message", "Refresh token does not exist"
            ));

        return ResponseEntity.ok(authService.issueAccessToken(refreshToken));
    }
}
