package com.kjandgo.wordthinker.oauth;

import com.kjandgo.wordthinker.member.command.service.MemberCommandService;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.security.Key;

@Slf4j
@Component
public class JwtUtil {
    private final Key key;
    private final Key refreshKey;
    private final Environment env;
    private final MemberCommandService memberCommandService;

    public JwtUtil(@Value("${token.access_secret}")String key,
                   @Value("${token.refresh_secret}")String refreshToken,
                   MemberCommandService memberCommandService,
                   Environment env){
        byte[] keyBytes = Decoders.BASE64.decode(key);
        byte[] refreshKeyBytes = Decoders.BASE64.decode(refreshToken);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.refreshKey = Keys.hmacShaKeyFor(refreshKeyBytes);
        this.memberCommandService = memberCommandService;
        this.env = env;
    }
}
