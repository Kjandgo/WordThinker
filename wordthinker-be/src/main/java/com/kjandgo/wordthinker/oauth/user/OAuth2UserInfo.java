package com.kjandgo.wordthinker.oauth.user;

import org.springframework.security.oauth2.core.user.OAuth2User;

public interface OAuth2UserInfo extends OAuth2User {    // provider로 부터 받은 정보를 담는 객체
    String getUserName();
    String getEmail();
    String getProfileImg();
}
