package com.kjandgo.wordthinker.security.auth.service;

import com.kjandgo.wordthinker.member.query.service.MemberQueryService;
import com.kjandgo.wordthinker.security.dto.MemberInfoDTO;
import com.kjandgo.wordthinker.security.jwt.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.time.Duration;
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
    public Map<String, Object> issueAccessToken(String refreshToken) {
        // 토큰에 있는 claims 추출
        Claims refreshClaims = jwtUtil.parseRefreshToken(refreshToken);

        // redis에 저장된 refresh token 비교
        String memberId = refreshClaims.getSubject().split(":")[0];
        String sid = refreshClaims.getSubject().split(":")[3];
        String redisRefreshToken = redisTemplate.opsForValue().get("RT:" + memberId + ":" + sid);
        if (!refreshToken.equals(redisRefreshToken)) throw new BadCredentialsException("Invalid refresh token");

        MemberInfoDTO memberInfoDTO = memberQueryService.findMemberByMemberId(memberId);

        String accessToken = jwtUtil.createAccessToken(refreshClaims.getSubject());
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
}
