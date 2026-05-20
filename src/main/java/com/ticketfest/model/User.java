package com.ticketfest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 사용자 엔티티
 * JPA Entity로 데이터베이스 users 테이블 매핑
 *
 * @author TicketFest Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {

    /**
     * 사용자 ID (기본키, 자동 생성)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 사용자 이메일 (고유)
     */
    @Column(unique = true, nullable = false, length = 255)
    private String email;

    /**
     * 사용자 이름
     */
    @Column(nullable = false, length = 100)
    private String name;

    /**
     * OAuth 제공자 (naver, kakao, google 등)
     */
    @Column(length = 50)
    private String provider;

    /**
     * OAuth 제공자의 사용자 ID
     */
    @Column(length = 255)
    private String providerId;

    /**
     * 프로필 이미지 URL
     */
    @Column(length = 500)
    private String profileImage;

    /**
     * 사용자 권한 (USER, ADMIN)
     */
    @Column(length = 20)
    private String role = "USER";

    /**
     * 생성일시
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 수정일시
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 생성일시 자동 설정 (PrePersist)
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * 수정일시 자동 갱신 (PreUpdate)
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
