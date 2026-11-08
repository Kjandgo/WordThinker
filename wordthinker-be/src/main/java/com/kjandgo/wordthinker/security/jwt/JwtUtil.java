package com.kjandgo.wordthinker.security.jwt;

import com.kjandgo.wordthinker.member.command.service.MemberCommandService;
import com.kjandgo.wordthinker.member.query.service.MemberQueryService;
import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.security.dto.OAuth2UserDTO;
import com.kjandgo.wordthinker.security.dto.OAuth2UserInfo;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {
    private final Environment env;
    private final SecretKey accessKey;
    private final SecretKey refreshKey;
    private final MemberCommandService memberCommandService;
    private final MemberQueryService memberqueryService;

    public JwtUtil(Environment env,
                   @Value("${token.access_secret}")String accessSecret,
                   @Value("${token.refresh_secret}")String refreshSecret,
                   MemberCommandService memberCommandService, MemberQueryService memberqueryService) {
        this.env = env;
        this.accessKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(accessSecret));
        this.refreshKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(refreshSecret));
        this.memberCommandService = memberCommandService;
        this.memberqueryService = memberqueryService;
    }

    public Authentication getAuthentication(String token) throws io.jsonwebtoken.security.SecurityException, MalformedJwtException, ExpiredJwtException, UnsupportedJwtException, IllegalArgumentException {
        Claims claims = parseAccessToken(token);
        JwtPrincipal jwtPrincipal = memberqueryService.findPrincipalByMemberId(claims.getSubject().split(":")[0]);

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + jwtPrincipal.getRole())
        );
        return new UsernamePasswordAuthenticationToken(jwtPrincipal.getMemberId(), "", authorities);
    }

    public Claims parseAccessToken(String token){
        Claims claims = Jwts.parser()
                .verifyWith(accessKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (!"access".equals(claims.get("type", String.class))
                || !"wordthinker".equals(claims.get("iss", String.class))) {
            throw new BadCredentialsException("Invalid access token");
        }
        return claims;
    }

    public Claims parseRefreshToken(String token){
                Claims claims = Jwts.parser()
                .verifyWith(refreshKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        if (!"refresh".equals(claims.get("type", String.class))
                || !"wordthinker".equals(claims.get("iss", String.class))) {
            throw new BadCredentialsException("Invalid refresh token");
        }
        return claims;
    }

    public String createAccessToken(String subject) {
        Claims accessClaims = Jwts.claims()
                .subject(subject)
                .add("iss", "wordthinker")
                .add("role", "USER")
                .add("type","access")
                .build();

        return Jwts.builder().claims(accessClaims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()
                        + env.getRequiredProperty("token.access_expiration_time", Long.class)))
                .signWith(accessKey, Jwts.SIG.HS512)
                .compact();
    }

    public String createRefreshToken(String subject) {
        Claims refreshClaims = Jwts.claims()
                .subject(subject)
                .add("iss", "wordthinker")
                .add("type","refresh")
                .build();

        return Jwts.builder().claims(refreshClaims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()
                        + env.getRequiredProperty("token.refresh_expiration_time", Long.class)))
                .signWith(refreshKey, Jwts.SIG.HS512)
                .compact();
    }
}
