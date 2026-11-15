package com.kjandgo.wordthinker.security.exception;

import io.lettuce.core.RedisException;

public class CustomRedisException extends RedisException {
    public CustomRedisException(String message) {
        super(message);
    }
}
