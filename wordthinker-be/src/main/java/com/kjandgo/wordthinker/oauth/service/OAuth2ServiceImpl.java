package com.kjandgo.wordthinker.oauth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OAuth2ServiceImpl implements OAuth2Service{
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public String issueAccessToken(String refreshToken) {
        return "This is AccessToken.";
    }
}
