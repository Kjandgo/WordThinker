package com.kjandgo.wordthinker.oauth.exception;

import javax.naming.AuthenticationException;

public class CustomOAuth2AuthenticationException extends AuthenticationException {
    public CustomOAuth2AuthenticationException(String message) {
        super(message);
    }
}
