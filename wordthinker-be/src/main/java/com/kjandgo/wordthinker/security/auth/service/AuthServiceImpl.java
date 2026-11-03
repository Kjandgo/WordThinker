package com.kjandgo.wordthinker.security.auth.service;

import com.kjandgo.wordthinker.security.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RedisTemplate<String, String> redisTemplate;
    private final Environment env;
    private final JwtUtil jwtUtil;

    @Override
    public String issueAccessToken(String refreshToken) {
        // 토큰에 있는 claims 추출
        Claims refreshClaims = jwtUtil.parseRefreshToken(refreshToken);

        // refresh token이 아닐 경우 예외 발생
        if (!"refresh".equals(refreshClaims.get("type", String.class))) throw new BadCredentialsException("Invalid refresh token");

        // redis에 저장된 refresh token 비교
        String memberId = refreshClaims.getSubject().split(":")[0];
        String redisRefreshToken = redisTemplate.opsForValue().get("RT:" + memberId);
        if(!refreshToken.equals(redisRefreshToken)) throw new BadCredentialsException("Invalid refresh token");

        // 엑세스 토큰
        return jwtUtil.createAccessToken(refreshClaims.getSubject());
    }
}
