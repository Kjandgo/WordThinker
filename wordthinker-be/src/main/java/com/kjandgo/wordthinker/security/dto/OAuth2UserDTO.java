package com.kjandgo.wordthinker.security.dto;

import lombok.*;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@ToString
@Builder
public class OAuth2UserDTO {
    private String provider;
    private String providerUserId;
    private String email;
    private String name;
    private String imgUrl;
}
