package com.kjandgo.wordthinker.words.query.controller;

import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.query.service.WordsQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordsQueryController {
    private final WordsQueryService wordsQueryService;

    @GetMapping("/select")
    public ResponseEntity<List<WordDTO>> select(@AuthenticationPrincipal JwtPrincipal principal) {
        try {
            return ResponseEntity.ok().body(wordsQueryService.getWords(principal.getMemberId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }
}
