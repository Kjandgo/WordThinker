package com.kjandgo.wordthinker.security.auth.service;

import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

public interface AuthService {
    Map<String,Object> issueAccessToken(String refreshToken, HttpServletResponse response);

    void logout(String refreshToken);
}
