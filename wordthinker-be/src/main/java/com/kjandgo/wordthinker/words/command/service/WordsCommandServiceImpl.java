package com.kjandgo.wordthinker.words.command.service;

import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import com.kjandgo.wordthinker.words.command.repository.MemberWordsCommandRepository;
import com.kjandgo.wordthinker.words.common.exception.DuplicateWordException;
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
        if(MemberWordsCommandRepository.existsByMemberIdAndWord(memberId, wordDTO.getWord())){
            throw new DuplicateWordException("duplicated word");
        }
        MemberWordsCommandRepository.save(MemberWords.builder()
                .memberId(memberId)
                .word(wordDTO.getWord())
                .meaning(wordDTO.getMeaning())
                .example(wordDTO.getExample())
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public void updateWord(Long memberId, WordDTO wordDTO) {
        if(MemberWordsCommandRepository.existsByMemberIdAndWord(memberId, wordDTO.getWord())){
            throw new DuplicateWordException("duplicated word");
        }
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
