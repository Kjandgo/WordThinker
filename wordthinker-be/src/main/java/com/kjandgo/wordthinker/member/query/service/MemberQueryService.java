package com.kjandgo.wordthinker.member.query.service;

import com.kjandgo.wordthinker.security.dto.JwtPrincipal;
import com.kjandgo.wordthinker.security.dto.MemberInfoDTO;

public interface MemberQueryService {
    MemberInfoDTO findMemberByMemberId(String memberId);

    JwtPrincipal findPrincipalByMemberId(String s);
}
