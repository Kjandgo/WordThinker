package com.kjandgo.wordthinker.security.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;

@Slf4j
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        
        //  JWT 검사 제외 경로
        if (
                path.equals("/api/auth/refresh") ||
                        path.equals("/health") ||
                        path.startsWith("/swagger-ui") ||
                        path.equals("/swagger-ui.html") ||
                        path.startsWith("/api-docs") ||
                        path.startsWith("/v3/api-docs")
        ) {
            filterChain.doFilter(request, response);
            return;
        }

        long start = System.currentTimeMillis();

        try {
            log.info("IP - {} PORT: {} URI - {} METHOD - {} USER-AGENT: {} PROTOCOL: {}",
                    getClientIp(request), request.getRemotePort(), request.getRequestURI(), request.getMethod(), request.getHeader("User-Agent"), request.getProtocol());


            // 헤더에서 Authorization Token 추출
            String authorizationHeader = request.getHeader("Authorization");

            // 토큰 존재하는지 검사
            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            // 토큰 유효성 검사
            String accessToken = authorizationHeader.substring(7);
            try {
                // 토큰에 있는 authentication 추출
                Authentication authentication = jwtUtil.getAuthentication(accessToken);

                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (ExpiredJwtException e) {
                log.info("access token session expired");

                // 프론트로 엑세스 토큰 만료 메세지 전송
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("""
                        {
                            "errorCode": "ACCESS_TOKEN_EXPIRED",
                            "message": "access token expired."
                        }
                        """);
                return;
            } catch (io.jsonwebtoken.security.SecurityException | MalformedJwtException e) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("""
                        {
                            "errorCode": "ACCESS_TOKEN_INVALID",
                            "message": "access token invalid."
                        }
                        """);
                return;
            } catch (UnsupportedJwtException e) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("""
                        {
                            "errorCode": "UNSUPPORTED_ACCESS_TOKEN",
                            "message": "unsupported access token."
                        }
                        """);
                return;
            } catch (IllegalArgumentException e) {

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("""
                        {
                            "errorCode": "CLAIM_NOT_EXISTS",
                            "message": "claim not exists."
                        }
                        """);
                return;
            }
        filterChain.doFilter(request, response);
        }finally{
            log.info("STATUS: {} TIME: {}ms", response.getStatus(),System.currentTimeMillis() - start);
        }
    }

    public static String getClientIp(HttpServletRequest request) throws UnknownHostException {
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-RealIP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("REMOTE_ADDR");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr(); // fallback
        }

        // X-Forwarded-For는 콤마로 여러 IP가 들어올 수 있음 → 첫 번째가 클라이언트
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        if (ip.equals("0:0:0:0:0:0:0:1")) {
            InetAddress inet = InetAddress.getLocalHost();
            ip = inet.getHostAddress();
        }

        return ip;
    }
}
