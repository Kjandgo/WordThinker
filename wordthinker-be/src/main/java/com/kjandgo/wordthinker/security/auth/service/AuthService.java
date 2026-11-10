package com.kjandgo.wordthinker.security.auth.service;

import java.util.Map;

public interface AuthService {
    Map<String,Object> issueAccessToken(String refreshToken);

    void logout(String refreshToken);
}
