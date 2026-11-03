package com.kjandgo.wordthinker.member.command.service;

import com.kjandgo.wordthinker.member.command.entity.Member;
import com.kjandgo.wordthinker.member.command.repository.MemberCommandRepository;
import com.kjandgo.wordthinker.security.dto.MemberInfoDTO;
import com.kjandgo.wordthinker.security.dto.OAuth2UserDTO;
import com.kjandgo.wordthinker.security.dto.OAuth2UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class MemberCommandServiceImpl implements MemberCommandService {
    private final MemberCommandRepository memberCommandRepository;
    private final Environment env;

    public MemberCommandServiceImpl(MemberCommandRepository memberCommandRepository
            , Environment env) {
        this.memberCommandRepository = memberCommandRepository;
        this.env = env;
    }

    @Override
    @Transactional
    public OAuth2UserInfo findUser(OAuth2UserDTO oAuth2UserDTO, OAuth2User user) {
        // Member 엔티티 생성하고 만약 사용자가 없으면 새로운 Member 엔티티 생성하여 db에 저장
        Member member = memberCommandRepository.findByProviderAndProviderUserId(oAuth2UserDTO.getProvider(), oAuth2UserDTO.getProviderUserId()).orElseGet(() -> {
            Member newMember = Member.builder()
                    .provider(oAuth2UserDTO.getProvider())
                    .providerUserId(oAuth2UserDTO.getProviderUserId())
                    .email(oAuth2UserDTO.getEmail())
                    .name(oAuth2UserDTO.getName())
                    .imgUrl(oAuth2UserDTO.getImgUrl())
                    .role("USER")
                    .createdAt(LocalDateTime.now())
                    .build();
            return memberCommandRepository.save(newMember);
        });
        member.setLastLoginAt(LocalDateTime.now());

        // OAuth2User와 MemberInfoDTO를 담은 커스텀 OAuth2User 객체를 생성하여 리턴
        return new OAuth2UserInfo(user, new MemberInfoDTO(
                member.getId(), member.getEmail(), member.getName(),  member.getImgUrl(), member.getRole()
        ));
    }

    @Transactional
    public OAuth2UserInfo findUserByProviderInfo(String provider, String providerUserId) throws UsernameNotFoundException {
        // Member 엔티티 생성하고 만약 사용자가 없으면 새로운 Member 엔티티 생성하여 db에 저장
        Member member = memberCommandRepository.findByProviderAndProviderUserId(provider, providerUserId).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        member.setLastLoginAt(LocalDateTime.now());

        // OAuth2User와 MemberInfoDTO를 담은 커스텀 OAuth2User 객체를 생성하여 리턴

    }
}
