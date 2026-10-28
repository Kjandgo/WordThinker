package com.kjandgo.wordthinker.oauth.dto;

import lombok.*;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
public class OAuth2UserDTO {
    private String provider;
    private String providerUserId;
    private String email;
    private String name;
    private String imgUrl;
}
