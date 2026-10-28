package com.kjandgo.wordthinker.member.command.service;

import com.kjandgo.wordthinker.oauth.dto.OAuth2UserDTO;
import com.kjandgo.wordthinker.oauth.user.OAuth2UserInfo;
import org.springframework.security.oauth2.core.user.OAuth2User;

public interface MemberCommandService {
    OAuth2UserInfo findUserByMemberId(OAuth2UserDTO oAuth2UserDTO,OAuth2User user);
}
