package com.kjandgo.wordthinker.security.oauth;

import com.kjandgo.wordthinker.security.dto.OAuth2UserInfo;
import com.kjandgo.wordthinker.security.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.lettuce.core.RedisException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.time.Duration;
import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {
    private final Environment env;
    private final RedisTemplate<String, String> redisTemplate;
    private final JwtUtil jwtUtil;


    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2UserInfo user = (OAuth2UserInfo) authentication.getPrincipal();
        Long refreshExpirationTime = env.getRequiredProperty("token.refresh_expiration_time", Long.class);

        OAuth2AuthenticationToken oAuth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;
        String provider = oAuth2AuthenticationToken.getAuthorizedClientRegistrationId();

        System.out.println("ID: " + user.getName());
        System.out.println("Provider: " + oAuth2AuthenticationToken.getAuthorizedClientRegistrationId());
        System.out.println("UserName: " + user.getUserName());
        System.out.println("Email: " + user.getEmail());

        // 리프래쉬 토큰
        String refreshToken = jwtUtil.createRefreshToken(user.getMemberId() + ":" + provider + ":" + user.getName());
        System.out.println("refreshToken: " + refreshToken);

        try {
            // HttpOnly 헤더
            ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken)
                    .httpOnly(true)
                    .secure(false) // 개발 환경만
                    .sameSite("Lax")
                    .path("/auth/refresh")  // 쿠키가 이 경로 및 하위 경로로만 정보가 전송되도록 설정
                    .maxAge(Duration.ofMillis(refreshExpirationTime))
                    .build();

            redisTemplate.opsForValue().set(    // (key, value, TTL)
                    "RT:" + user.getMemberId(),
                    refreshToken,
                    Duration.ofMillis(refreshExpirationTime));

            log.info("redis 저장 완료");

            response.addHeader(
                    HttpHeaders.SET_COOKIE,
                    refreshCookie.toString()
            );

            response.sendRedirect(
                    env.getRequiredProperty("front.domain")+"/oauth/callback"
            );
        } catch (Exception e) {
            log.info("오류 - {}", e.getMessage());
            throw new RedisException("Refresh Token 저장 실패", e);
        }


    }
}
