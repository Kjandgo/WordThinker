package com.kjandgo.wordthinker.member.query.service;

import com.kjandgo.wordthinker.member.command.entity.Member;
import com.kjandgo.wordthinker.member.query.repository.MemberQueryRepository;
import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.security.dto.MemberInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberQueryServiceImpl implements MemberQueryService{
    private final MemberQueryRepository memberQueryRepository;

    @Override
    @Transactional(readOnly = true)
    public MemberInfoDTO findMemberByMemberId(String memberId) {
        Member member = memberQueryRepository.findById(Long.parseLong(memberId)).orElse(null);
        return new MemberInfoDTO(member.getId(), member.getEmail(), member.getName(), member.getImgUrl(), member.getRole());
    }

    @Override
    @Transactional(readOnly = true)
    public JwtPrincipal findPrincipalByMemberId(String memberId) {
        Member member = memberQueryRepository.findById(Long.parseLong(memberId)).orElse(null);
        return new JwtPrincipal(member.getId(),member.getRole());
    }
}
