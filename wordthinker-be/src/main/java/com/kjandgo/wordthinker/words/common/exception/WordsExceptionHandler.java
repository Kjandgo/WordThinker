package com.kjandgo.wordthinker.words.common.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.kjandgo.wordthinker.words")
public class WordsExceptionHandler {

    @ExceptionHandler(DuplicateWordException.class)
    public void handleDuplicateWordException(DuplicateWordException e) {
    }
}
