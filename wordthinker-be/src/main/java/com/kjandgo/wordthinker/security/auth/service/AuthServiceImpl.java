package com.kjandgo.wordthinker.security.auth.service;

import com.kjandgo.wordthinker.member.query.service.MemberQueryService;
import com.kjandgo.wordthinker.security.dto.MemberInfoDTO;
import com.kjandgo.wordthinker.security.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.lettuce.core.RedisException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RedisTemplate<String, String> redisTemplate;
    private final Environment env;
    private final JwtUtil jwtUtil;
    private final MemberQueryService memberQueryService;

    @Override
    public Map<String, Object> issueAccessToken(String refreshToken,
                                                HttpServletResponse response) {
        long refreshExpirationTime = env.getRequiredProperty("token.refresh_expiration_time", Long.class);
        log.info("access token reissue");
        // 토큰에 있는 claims 추출
        Claims refreshClaims = jwtUtil.parseRefreshToken(refreshToken);

        // redis에 저장된 refresh token 비교
        String memberId = refreshClaims.getSubject().split(":")[0];
        String sid = refreshClaims.getSubject().split(":")[3];
        String newRefreshToken = jwtUtil.createRefreshToken(refreshClaims.getSubject());
        if (!rotateRefreshToken(
                "RT:" + memberId + ":" + sid,
                refreshToken,
                newRefreshToken,
                refreshExpirationTime
        )                       // 함수 내에서 redis lua 스크립트를 통해 키값을 조회하여 값이 존재하면 새로운
                                // refresh token 으로 교체 + 만료시간 갱신하는 로직까지 수행
        ) throw new BadCredentialsException("Invalid refresh token");

        MemberInfoDTO memberInfoDTO = memberQueryService.findMemberByMemberId(memberId);

        String accessToken = jwtUtil.createAccessToken(refreshClaims.getSubject());

        // HttpOnly 헤더
        ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", newRefreshToken)
                .httpOnly(true)
                .secure(false) // 개발 환경만 false
                .sameSite("Lax")
                .path("/api/auth")  // 쿠키가 이 경로 및 하위 경로로만 정보가 전송되도록 설정
                .maxAge(Duration.ofMillis(refreshExpirationTime))
                .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshCookie.toString()
        );

        // 엑세스 토큰, 사용자 정보
        return Map.of(
                "accessToken", accessToken,
                "memberInfo", memberInfoDTO
        );
    }

    @Override
    public void logout(String refreshToken) {
        try {
            Claims refreshClaims = jwtUtil.parseRefreshToken(refreshToken);
            String memberId = refreshClaims.getSubject().split(":")[0];
            String sid = refreshClaims.getSubject().split(":")[3];
            String redisRefreshToken = redisTemplate.opsForValue().get("RT:" + memberId + ":" + sid);

            if (redisRefreshToken.equals(refreshToken)) {
                redisTemplate.delete("RT:" + memberId + ":" + sid);
            }
        } catch (JwtException | IllegalArgumentException e) {
            // 유효하지 않은 토큰이어도 쿠키 삭제는 진행
        }
    }

    private boolean rotateRefreshToken(String key, String refreshToken, String newRefreshToken, long refreshExpirationTime) {
        String script = """
        if redis.call('GET', KEYS[1]) == ARGV[1] then
            redis.call(
                'PSETEX',
                KEYS[1],
                ARGV[3],
                ARGV[2]
            )
            return 1
        end
        return 0
        """;

        DefaultRedisScript<Long> redisScript =
                new DefaultRedisScript<>(
                        script,
                        Long.class
                );

        Long result = redisTemplate.execute(
                redisScript,
                Collections.singletonList(key),
                refreshToken,
                newRefreshToken,
                String.valueOf(refreshExpirationTime)
        );

        return Long.valueOf(1L).equals(result);
    }
}
