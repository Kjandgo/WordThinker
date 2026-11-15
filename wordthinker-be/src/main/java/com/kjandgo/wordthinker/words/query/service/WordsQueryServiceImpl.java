package com.kjandgo.wordthinker.words.query.service;

import com.kjandgo.wordthinker.words.common.dto.WordDTO;
import com.kjandgo.wordthinker.words.common.entity.MemberWords;
import com.kjandgo.wordthinker.words.query.repository.MemberWordsQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WordsQueryServiceImpl implements WordsQueryService{
    private final MemberWordsQueryRepository memberWordsQueryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<WordDTO> getWords(Long memberId) {
        List<MemberWords> memberWordsList = memberWordsQueryRepository.findByMemberId(memberId);
        return memberWordsList.stream()
                .map(memberWords -> new WordDTO(
                        memberWords.getId(),
                        memberWords.getWord(),
                        memberWords.getMeaning(),
                        memberWords.getExample()
                )).toList();
    }
}
