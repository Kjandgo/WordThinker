package com.kjandgo.wordthinker.oauth.handler;

import com.kjandgo.wordthinker.oauth.dto.OAuth2UserInfo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.lettuce.core.RedisException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {
    private final Environment env;
    private final RedisTemplate<String, String> redisTemplate;

    public OAuthSuccessHandler(Environment env,
                               RedisTemplate<String, String> redisTemplate) {
        this.env = env;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2UserInfo user = (OAuth2UserInfo) authentication.getPrincipal();
        Long accessExpirationTime = env.getRequiredProperty("token.access_expiration_time", Long.class);
        Long refreshExpirationTime = env.getRequiredProperty("token.refresh_expiration_time", Long.class);

        OAuth2AuthenticationToken oAuth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;
        String provider = oAuth2AuthenticationToken.getAuthorizedClientRegistrationId();

        System.out.println("ID: " + user.getName());
        System.out.println("Provider: " + oAuth2AuthenticationToken.getAuthorizedClientRegistrationId());
        System.out.println("UserName: " + user.getUserName());
        System.out.println("Email: " + user.getEmail());

        Claims claims = Jwts.claims()
                .subject(user.getMemberId() + ":" + provider + ":" + user.getName())
                .add("role", user.getRole())
                .add("iss", "wordthinker")
                .build();

        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(env.getRequiredProperty("token.access_secret")));

        // 엑세스 토큰
        String accessToken = Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessExpirationTime))
                .signWith(key, Jwts.SIG.HS512)
                .compact();
        System.out.println("accessToken: " + accessToken);

        // 리프래쉬 토큰
        String refreshToken = Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpirationTime))
                .signWith(key, Jwts.SIG.HS512)
                .compact();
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
                    "http://localhost:5173/oauth/callback"
            );
        } catch (Exception e) {
            log.info("오류 - {}", e.getMessage());
            throw new RedisException("Refresh Token 저장 실패", e);
        }


    }
}
