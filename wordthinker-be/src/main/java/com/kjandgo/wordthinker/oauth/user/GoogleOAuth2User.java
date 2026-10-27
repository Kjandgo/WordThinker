package com.kjandgo.wordthinker.oauth.user;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Map;


public class GoogleOAuth2User implements OAuth2UserInfo {
    private final Map<String, Object> attributes;
    private final Collection<? extends GrantedAuthority> authorities;

    public GoogleOAuth2User(
            Map<String, Object> attributes,
            Collection<? extends GrantedAuthority> authorities
    ) {
        this.attributes = attributes;
        this.authorities = authorities;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getName() {
        return (String) attributes.get("sub");
    }

    @Override
    public String getUserName() {
        return (String) attributes.get("name");
    }

    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }

    @Override
    public String getProfileImg() {
        return (String) attributes.get("picture");
    }
}
