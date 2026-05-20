package com.ticketfest.oauth;

import com.ticketfest.model.User;
import com.ticketfest.service.UserService;
import com.ticketfest.util.JwtTokenUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * OAuth2 로그인 성공 핸들러
 * 네이버 OAuth2 로그인 성공 시 사용자 정보를 처리하고 JWT 토큰을 발급
 *
 * @author TicketFest Team
 */
@Component
@RequiredArgsConstructor
public class CustomOAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final JwtTokenUtil jwtTokenUtil;

    /**
     * OAuth2 로그인 성공 시 호출
     *
     * @param request HTTP 요청
     * @param response HTTP 응답
     * @param authentication 인증 정보
     * @throws IOException 입출력 예외
     * @throws ServletException 서블릿 예외
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        // 네이버 사용자 정보 추출
        Map<String, Object> attributes = oAuth2User.getAttributes();
        Map<String, Object> responseMap = (Map<String, Object>) attributes.get("response");

        String email = (String) responseMap.get("email");
        String name = (String) responseMap.get("name");
        String profileImage = (String) responseMap.get("profile_image");
        String providerId = (String) attributes.get("id");
        String provider = "naver";

        // 기존 사용자 확인
        User user = userService.getUserByProvider(provider, providerId).orElse(null);

        // 신규 사용자인 경우 등록
        if (user == null) {
            user = userService.createOrGetOAuthUser(provider, providerId, email, name, profileImage);
        }

        // JWT 토큰 생성
        String accessToken = jwtTokenUtil.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshToken = jwtTokenUtil.generateRefreshToken(user.getEmail());

        // 프론트엔드로 리다이렉트 (토큰 포함)
        String redirectUrl = "http://localhost:5173/auth/callback?access_token=" +
                URLEncoder.encode(accessToken, StandardCharsets.UTF_8) +
                "&refresh_token=" +
                URLEncoder.encode(refreshToken, StandardCharsets.UTF_8);

        response.sendRedirect(redirectUrl);
    }
}
