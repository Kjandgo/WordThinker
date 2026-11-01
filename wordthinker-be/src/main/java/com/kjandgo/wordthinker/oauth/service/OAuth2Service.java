package com.kjandgo.wordthinker.oauth.service;

public interface OAuth2Service {
    String issueAccessToken(String refreshToken);
}
