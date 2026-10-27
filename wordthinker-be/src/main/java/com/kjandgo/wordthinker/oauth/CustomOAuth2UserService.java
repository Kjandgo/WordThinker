package com.kjandgo.wordthinker.oauth;

import com.kjandgo.wordthinker.member.command.service.MemberCommandService;
import com.kjandgo.wordthinker.oauth.user.GoogleOAuth2User;
import com.kjandgo.wordthinker.oauth.user.OAuth2UserInfo;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {     // Authorization code를 보내서 받은 Access Token을 다시 OAuth 서버로 전송해서 사용자 정보를 받는 객체
    private final MemberCommandService memberCommandService;

    public CustomOAuth2UserService(MemberCommandService memberCommandService){
        this.memberCommandService = memberCommandService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User user = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId();
        OAuth2UserInfo oAuth2UserInfo = switch(provider){
            case "google" -> new GoogleOAuth2User(user.getAttributes(),user.getAuthorities());
            //case "kakao" ->
            default -> throw new OAuth2AuthenticationException(
                    new OAuth2Error("unsupported_provider")
            );
        };
        return memberCommandService.findUserByMemberId(provider,oAuth2UserInfo);
    }
}
