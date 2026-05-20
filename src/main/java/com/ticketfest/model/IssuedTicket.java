package com.ticketfest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 발행 티켓 엔티티
 * JPA Entity로 데이터베이스 issued_tickets 테이블 매핑
 *
 * @author TicketFest Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "issued_tickets")
public class IssuedTicket {

    /**
     * 발행 티켓 ID (기본키, 자동 생성)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 예매 (다대일 관계)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    /**
     * 사용자 (다대일 관계)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * QR코드 (고유 식별자)
     */
    @Column(name = "qr_code", unique = true, nullable = false, length = 255)
    private String qrCode;

    /**
     * 사용 여부
     */
    @Column(name = "is_used", nullable = false)
    private Boolean isUsed = false;

    /**
     * 사용 일시
     */
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    /**
     * 생성일시
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 생성일시 자동 설정 (PrePersist)
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
