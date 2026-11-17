package com.kjandgo.wordthinker.security.auth.controller;

import com.kjandgo.wordthinker.security.auth.service.AuthService;
import io.lettuce.core.RedisException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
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
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response) {
        try {
            if (refreshToken == null || refreshToken.isEmpty())
                return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body(Map.of(
                        "errorCode", "REFRESH_TOKEN_NOT_EXISTS",
                        "message", "Refresh token does not exist"
                ));

            return ResponseEntity.ok(authService.issueAccessToken(refreshToken, response));

        } catch (BadCredentialsException | RedisException e) {
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body(Map.of(
                    "errorCode", "INVALID_REFRESH_TOKEN",
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletResponse response) {

        if (refreshToken == null || refreshToken.isEmpty())
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).body(null);
        authService.logout(refreshToken);

        ResponseCookie cookie = ResponseCookie
                .from("refreshToken", "")
                .httpOnly(true)
                .secure(false)
                .path("/api/auth")
                .maxAge(0)
                .sameSite("Lax")
                .build();
        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString()
        );

        return ResponseEntity.noContent().build();
    }
}
