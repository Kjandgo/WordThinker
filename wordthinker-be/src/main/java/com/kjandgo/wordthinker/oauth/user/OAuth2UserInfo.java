package com.kjandgo.wordthinker.oauth.user;

import com.kjandgo.wordthinker.oauth.dto.MemberInfoDTO;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class OAuth2UserInfo implements OAuth2User {
    private final OAuth2User oAuth2User;
    private final MemberInfoDTO memberInfoDTO;

    public OAuth2UserInfo(OAuth2User oAuth2User,
                          MemberInfoDTO memberInfoDTO) {
        this.oAuth2User = oAuth2User;
        this.memberInfoDTO = memberInfoDTO;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return oAuth2User.getAttributes();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + memberInfoDTO.getRole()
                )
        );
    }

    @Override
    public String getName() {
        return oAuth2User.getAttribute("sub");
    }

    public Long getMemberId() {
        return memberInfoDTO.getMemberId();
    }

    public String getUserName() {
        return memberInfoDTO.getName();
    }

    public String getEmail() {
        return memberInfoDTO.getEmail();
    }

    public String getImgUrl() {
        return memberInfoDTO.getImgUrl();
    }

    public String getRole() {
        return memberInfoDTO.getRole();
    }
}
