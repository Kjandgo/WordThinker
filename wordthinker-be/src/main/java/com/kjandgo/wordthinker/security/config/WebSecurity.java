package com.kjandgo.wordthinker.security.config;

import com.kjandgo.wordthinker.security.jwt.JwtFilter;
import com.kjandgo.wordthinker.security.jwt.JwtUtil;
import com.kjandgo.wordthinker.security.oauth.CustomOAuth2UserService;
import com.kjandgo.wordthinker.security.oauth.OAuthFailureHandler;
import com.kjandgo.wordthinker.security.oauth.OAuthSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class WebSecurity {

    private final OAuthSuccessHandler oAuthSuccessHandler;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuthFailureHandler oAuthFailureHandler;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, String> redisTemplate;

    @Bean
    protected SecurityFilterChain configure(HttpSecurity http) throws Exception {
        http
                .cors(withDefaults())   // CORS 처리
                .csrf(AbstractHttpConfigurer::disable);

        http.authorizeHttpRequests(authz ->
                        authz
                                .requestMatchers("/**").permitAll()        // 개발시에는 주석 풀고 진행
                                .anyRequest()
                                .authenticated()
                )
                /* 설명. oauth 로그인 요청 -> OAuth2AuthorizationRequestRedirectFilter(해당 oauth server로 리다이렉트)
                  * -> Authorization Code 발급 -> OAuth2LoginAuthenticationFilter
                  * -> OAuth2LoginAuthenticationProvider(Authorization Code → Access Token 교환)
                  * -> CustomOAuth2UserService(oauth server로 부터 받은 Access Token 으로 사용자 정보 조회)
                  * -> OAuth2LoginAuthenticationProvider(OAuth2AuthenticationToken 생성 및 인증 완료)
                  * -> OAuthSuccessHandler(회원 조회, JWT 발급, Vue 리다이렉트)
                  */
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(customOAuth2UserService)       // OAuth2LoginAuthenticationFilter 이후 OAuth2서버에서 넘어온 응답을 OAuth2User 객체로 변환
                        )
                        .successHandler(oAuthSuccessHandler)                // oauth2 성공 핸들러 추가
                        .failureHandler(oAuthFailureHandler)                // oauth2 실패 핸들러 추가
                ).sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // JwtFilter를 통한 토큰 검증 필터 추가
        http.addFilterBefore(new JwtFilter(jwtUtil,redisTemplate), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
