package com.kjandgo.wordthinker.oauth.service;

import com.kjandgo.wordthinker.member.command.service.MemberCommandService;
import com.kjandgo.wordthinker.oauth.dto.OAuth2UserDTO;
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

        // 추후 각 provider 별로 데이터 담는 방식에 따라 oAuth2UserDTO 생성 할 것
        OAuth2UserDTO oAuth2UserDTO = switchProvider(provider, user);
        return memberCommandService.findUserByMemberId(oAuth2UserDTO,user);
    }

    private static OAuth2UserDTO switchProvider(String provider, OAuth2User user) {
        return switch (provider) {
            case "google" -> new OAuth2UserDTO(provider,
                    user.getAttribute("sub"),
                    user.getAttribute("email"),
                    user.getAttribute("name"),
                    user.getAttribute("picture"));
            //case "kakao" ->
            default -> throw new OAuth2AuthenticationException(
                    new OAuth2Error("unsupported_provider")
            );
        };
    }
}
