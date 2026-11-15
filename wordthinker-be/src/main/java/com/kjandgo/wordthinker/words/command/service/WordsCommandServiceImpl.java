package com.kjandgo.wordthinker.words.command.service;

import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import com.kjandgo.wordthinker.words.command.repository.MemberWordsCommandRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class WordsCommandServiceImpl implements WordsCommandService {
    private final MemberWordsCommandRepository MemberWordsCommandRepository;

    @Override
    @Transactional
    public void insertWord(Long memberId, WordDTO wordDTO) {
        log.info("insertWord");
        MemberWordsCommandRepository.save(MemberWords.builder()
                .memberId(memberId)
                .word(wordDTO.getWord())
                .meaning(wordDTO.getMeaning())
                .example(wordDTO.getExample())
                .createdAt(LocalDateTime.now())
                .build());
        log.info("insertWordFinished");
    }

    @Override
    @Transactional
    public void updateWord(Long memberId, WordDTO wordDTO) {
        MemberWords memberWords = MemberWordsCommandRepository.findByMemberIdAndId(memberId, wordDTO.getId());
        memberWords.setWord(wordDTO.getWord());
        memberWords.setMeaning(wordDTO.getMeaning());
        memberWords.setExample(wordDTO.getExample());
    }

    @Override
    @Transactional
    public void deleteWord(Long memberId, WordDTO wordDTO) {
        MemberWordsCommandRepository.delete(MemberWordsCommandRepository.findByMemberIdAndId(memberId, wordDTO.getId()));
    }
}
