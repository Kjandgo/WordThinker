package com.kjandgo.wordthinker.member.command.service;

import com.kjandgo.wordthinker.oauth.user.OAuth2UserInfo;
import org.springframework.security.oauth2.core.user.OAuth2User;

public interface MemberCommandService {
    OAuth2UserInfo findUserByMemberId(String provider, OAuth2UserInfo user);
}
