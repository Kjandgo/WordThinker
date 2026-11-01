package com.kjandgo.wordthinker.oauth.controller;

import com.kjandgo.wordthinker.oauth.service.OAuth2Service;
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
@RequestMapping("/auth")
@RequiredArgsConstructor
public class OAuth2Controller {
    private final OAuth2Service oAuth2Service;

    @PostMapping("/refresh")
    public ResponseEntity<Map<String,String>> refresh(
            @CookieValue(name="refreshToken",required = false) String refreshToken){
        log.info("refreshToken: {}", refreshToken);
        if(refreshToken==null) return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).build();

        return ResponseEntity.ok(Map.of("accessToken", oAuth2Service.issueAccessToken(refreshToken)));
    }
}
