package com.ticketfest.security;

import com.ticketfest.oauth.CustomOAuth2AuthenticationSuccessHandler;
import com.ticketfest.security.jwt.JwtAuthenticationEntryPoint;
import com.ticketfest.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security 설정 클래스
 *
 * @author TicketFest Team
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomOAuth2AuthenticationSuccessHandler customOAuth2AuthenticationSuccessHandler;

    /**
     * Security 필터체인 설정
     *
     * @param http HttpSecurity 객체
     * @return SecurityFilterChain
     * @throws Exception 예외 발생 시
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)  // CSRF 비활성화 (JWT 사용)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))  // CORS 설정
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint))  // 인증 실패 시 처리
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // 세션 사용 안함 (JWT)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/", "/api/auth/**", "/oauth2/**", "/api/public/**", "/api/artists/**", "/api/performances/**").permitAll()  // 인증 없이 접근 가능
                        .requestMatchers("/api/boards", "/api/boards/**").permitAll()  // 게시판 공개 (개발용)
                        .requestMatchers("/api/comments", "/api/comments/**").permitAll()  // 댓글 공개 (개발용)
                        .requestMatchers("/api/files/**").permitAll()  // 파일 공개 (개발용)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")  // ADMIN 권한만 접근 가능
                        .anyRequest().authenticated())  // 나머지는 인증 필요
                // .oauth2Login(oauth2 -> oauth2
                //         .successHandler(customOAuth2AuthenticationSuccessHandler))  // OAuth2 로그인 성공 핸들러 (비활성화)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);  // JWT 필터 추가

        return http.build();
    }

    /**
     * CORS 설정
     *
     * @return CorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://localhost:5174"));  // 프론트엔드 주소
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));  // 허용할 HTTP 메서드
        configuration.setAllowedHeaders(Arrays.asList("*"));  // 허용할 헤더
        configuration.setAllowCredentials(true);  // 자격 증명 허용
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
