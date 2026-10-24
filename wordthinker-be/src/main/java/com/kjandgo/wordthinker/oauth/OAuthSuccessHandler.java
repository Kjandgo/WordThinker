package com.kjandgo.wordthinker.oauth;

import com.kjandgo.wordthinker.oauth.user.GoogleOAuth2User;
import com.kjandgo.wordthinker.oauth.user.OAuth2UserInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2UserInfo user =
                (OAuth2UserInfo) authentication.getPrincipal();

        String id = user.getAttribute("sub");
        String email = user.getAttribute("email");

        System.out.println("ID: " + id);
        System.out.println("Email: " + email);

        response.sendRedirect(
                "http://localhost:5173"
        );
    }
}
