package com.kjandgo.wordthinker.words.query.controller;

import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import com.kjandgo.wordthinker.words.query.service.WordsQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
public class WordsQueryController {
    private final WordsQueryService wordsQueryService;

    @GetMapping("/select")
    public ResponseEntity<Page<WordDTO>> select(@AuthenticationPrincipal JwtPrincipal principal,
                                                @PageableDefault(size=20,
                                                        sort="id",
                                                        direction=Sort.Direction.DESC
                                                ) Pageable pageable,
                                                @RequestParam(required = false) String keyword) {
        try {
            return ResponseEntity.ok().body(wordsQueryService.getWords(principal.getMemberId(), pageable, keyword));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }

    @GetMapping("/wordtest")
    public ResponseEntity<List<WordDTO>> wordTest(@AuthenticationPrincipal JwtPrincipal principal,
                                                      @RequestParam int testRange){
        try {
            return ResponseEntity.ok().body(wordsQueryService.getTestWords(principal.getMemberId(), testRange));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }
}
