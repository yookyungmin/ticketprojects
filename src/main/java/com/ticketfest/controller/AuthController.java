package com.ticketfest.controller;

import com.ticketfest.model.User;
import com.ticketfest.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 인증 관련 컨트롤러
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final com.ticketfest.util.JwtTokenUtil jwtTokenUtil;

    /**
     * 현재 로그인된 사용자 정보 조회
     *
     * @param authentication 인증 정보
     * @return 사용자 정보
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Long userId = (Long) authentication.getPrincipal();
        User user = userService.getUserById(userId);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        return ResponseEntity.ok(user);
    }

    /**
     * 리프레시 토큰으로 액세스 토큰 갱신
     *
     * @param request 리프레시 토큰
     * @return 새로운 액세스 토큰
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAccessToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refresh_token");
        if (refreshToken == null || refreshToken.isBlank()) {
            refreshToken = request.get("refreshToken");
        }

        if (refreshToken == null || jwtTokenUtil.isTokenExpired(refreshToken)) {
            return ResponseEntity.status(401).body("Invalid or expired refresh token");
        }

        String email = jwtTokenUtil.getEmailFromToken(refreshToken);
        User user = userService.getUserByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        String newAccessToken = jwtTokenUtil.generateAccessToken(user.getId(), user.getEmail(), user.getRole());

        Map<String, String> response = new HashMap<>();
        response.put("access_token", newAccessToken);
        response.put("accessToken", newAccessToken);

        return ResponseEntity.ok(response);
    }

    /**
     * 로그아웃
     *
     * @return 성공 응답
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Logged out");
        return ResponseEntity.ok(response);
    }

    /**
     * 프론트엔드 OAuth 콜백 호환 엔드포인트
     * 실제 OAuth2 로그인은 Spring Security OAuth2 설정에서 처리됩니다.
     *
     * @param code OAuth 인가 코드
     * @param state OAuth state
     * @return 에러 메시지
     */
    @GetMapping("/oauth/naver/callback")
    public ResponseEntity<Map<String, String>> oauthNaverCallback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "OAuth callback endpoint is not configured in controller. Use /oauth2/authorization/naver flow.");
        response.put("code", code == null ? "" : code);
        response.put("state", state == null ? "" : state);
        return ResponseEntity.status(501).body(response);
    }

    /**
     * 네이버 로그인 안내
     *
     * @return 안내 메시지
     */
    @GetMapping("/login/naver")
    public String naverLogin() {
        // 이 메서드는 Spring Security OAuth2가 처리합니다.
        // 실제 로그인은 /oauth2/authorization/naver 엔드포인트를 통해 진행됩니다.
        return "네이버 로그인을 진행하려면 /oauth2/authorization/naver 로 이동하세요.";
    }
}
