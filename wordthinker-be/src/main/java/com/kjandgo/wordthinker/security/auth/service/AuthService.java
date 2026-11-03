package com.kjandgo.wordthinker.security.auth.service;

public interface AuthService {
    String issueAccessToken(String refreshToken);
}
