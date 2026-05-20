package com.ticketfest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 티켓 엔티티
 * JPA Entity로 데이터베이스 tickets 테이블 매핑
 *
 * @author TicketFest Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tickets")
public class Ticket {

    /**
     * 티켓 ID (기본키, 자동 생성)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 티켓 유형 (다대일 관계)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_type_id", nullable = false)
    private TicketType ticketType;

    /**
     * 공연 날짜
     */
    @Column(name = "performance_date", nullable = false)
    private LocalDate performanceDate;

    /**
     * 총 티켓 수량
     */
    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity;

    /**
     * 예매 가능 수량
     */
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    /**
     * 상태 (SALE_AVAILABLE, SOLD_OUT, SALE_CLOSED)
     */
    @Column(nullable = false, length = 20)
    private String status = "SALE_AVAILABLE";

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
     * 낙관적 락 버전
     */
    @Version
    private Long version;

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
