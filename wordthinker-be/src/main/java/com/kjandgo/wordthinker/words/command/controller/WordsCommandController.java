package com.kjandgo.wordthinker.words.command.controller;

import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.command.service.WordsCommandService;
import com.kjandgo.wordthinker.words.common.exception.DuplicateWordException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/words")
public class WordsCommandController {
    private final WordsCommandService wordsCommandService;

    @PostMapping("/insert")
    public ResponseEntity<?> insertWords(@RequestBody WordDTO wordDTO,
                                         @AuthenticationPrincipal JwtPrincipal principal) {

        try {
            wordsCommandService.insertWord(principal.getMemberId(), wordDTO);
        } catch (DuplicateWordException e) {
            return ResponseEntity.badRequest().body("duplicated word");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("save failure");
        }
        return ResponseEntity.ok().body("save success");
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateWords(@RequestBody WordDTO wordDTO,
                                         @AuthenticationPrincipal JwtPrincipal principal) {
        try {
            wordsCommandService.updateWord(principal.getMemberId(), wordDTO);
        } catch (DuplicateWordException e) {
            return ResponseEntity.badRequest().body("duplicated word");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("update failure");
        }
        return ResponseEntity.ok().body("update success");
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteWords(@RequestBody WordDTO wordDTO,
                                         @AuthenticationPrincipal JwtPrincipal principal) {
        try {
            wordsCommandService.deleteWord(principal.getMemberId(), wordDTO);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("delete failure");
        }
        return ResponseEntity.ok().body("delete success");
    }
}
