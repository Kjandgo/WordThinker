package com.kjandgo.wordthinker.member.command.service;

import com.kjandgo.wordthinker.member.command.entity.Member;
import com.kjandgo.wordthinker.member.command.repository.MemberCommandRepository;
import com.kjandgo.wordthinker.oauth.user.GoogleOAuth2User;
import com.kjandgo.wordthinker.oauth.user.OAuth2UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Slf4j
@Service
public class MemberCommandServiceImpl implements MemberCommandService{
    private final MemberCommandRepository memberCommandRepository;
    private final Environment env;

    public MemberCommandServiceImpl(MemberCommandRepository memberCommandRepository
                                    ,Environment env){
        this.memberCommandRepository = memberCommandRepository;
        this.env = env;
    }

    @Override
    @Transactional
    public OAuth2UserInfo findUserByMemberId(String provider, OAuth2UserInfo user) {
        String providerUserId = user.getName();
        Member member = memberCommandRepository.findByProviderAndProviderUserId(provider,providerUserId).orElseGet(()->{
            Member newMember = Member.builder()
                    .provider(provider)
                    .providerUserId(providerUserId)
                    .email(user.getEmail())
                    .name(user.getUserName())
                    .imgUrl(user.getProfileImg())
                    .role("USER")
                    .createdAt(LocalDateTime.now())
                    .build();
            return memberCommandRepository.save(newMember);
        });
        member.setLastLoginAt(LocalDateTime.now());

        return user;
    }
}
