package com.kjandgo.wordthinker.words.query.service;

import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import com.kjandgo.wordthinker.words.query.repository.MemberWordsQueryRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WordsQueryServiceImpl implements WordsQueryService {
    private final MemberWordsQueryRepository memberWordsQueryRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<WordDTO> getWords(Long memberId, Pageable pageable, String keyword) {
        Page<MemberWords> words;

        if (keyword == null || keyword.isBlank()) words = memberWordsQueryRepository
                    .findByMemberId(memberId, pageable);
         else words = memberWordsQueryRepository
                    .searchWords(memberId, keyword.trim(), pageable);

        return words
                .map(memberWords -> new WordDTO(
                        memberWords.getId(),
                        memberWords.getWord(),
                        memberWords.getMeaning(),
                        memberWords.getExample()
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WordDTO> getTestWords(Long memberId, int testRange) {
        if(testRange<=0 || testRange > 100) throw new IllegalArgumentException("testRange must be between 1 and 100");
        return memberWordsQueryRepository.findByMemberIdForTest(memberId,testRange).stream().map(memberWords -> new WordDTO(
                memberWords.getId(),
                memberWords.getWord(),
                memberWords.getMeaning(),
                memberWords.getExample()
        )).toList();
    }
}
