package com.kjandgo.wordthinker.oauth;

import com.kjandgo.wordthinker.oauth.user.OAuth2UserInfo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.Date;

@Component
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {
    private final Environment env;

    public OAuthSuccessHandler(Environment env) {
        this.env = env;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2UserInfo user = (OAuth2UserInfo) authentication.getPrincipal();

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

        String accessToken = Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new java.util.Date(System.currentTimeMillis()
                        + Long.parseLong(env.getRequiredProperty(("token.access_expiration_time")))))
                .signWith(key, Jwts.SIG.HS512)
                .compact();
        System.out.println("accessToken: " + accessToken);

        response.sendRedirect(
                "http://localhost:5173"
        );
    }
}
