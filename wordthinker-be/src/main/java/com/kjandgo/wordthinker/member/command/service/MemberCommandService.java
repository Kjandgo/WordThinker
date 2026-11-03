package com.kjandgo.wordthinker.member.command.service;

import com.kjandgo.wordthinker.security.dto.OAuth2UserDTO;
import com.kjandgo.wordthinker.security.dto.OAuth2UserInfo;
import org.springframework.security.oauth2.core.user.OAuth2User;

public interface MemberCommandService {
    OAuth2UserInfo findUser(OAuth2UserDTO oAuth2UserDTO,OAuth2User user);
}
