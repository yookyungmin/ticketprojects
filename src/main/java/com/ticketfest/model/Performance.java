package com.ticketfest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import java.time.LocalDateTime;

/**
 * 공연 엔티티
 * JPA Entity로 데이터베이스 performances 테이블 매핑
 *
 * @author TicketFest Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "performances")
public class Performance {

    /**
     * 공연 ID (기본키, 자동 생성)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 아티스트 (Many-to-One 관계)
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "artist_id", nullable = true)
    @NotFound(action = NotFoundAction.IGNORE)
    private Artist artist;

    /**
     * 무대 이름
     */
    @Column(name = "stage_name", nullable = false, length = 100)
    private String stageName;

    /**
     * 공연 일시
     */
    @Column(name = "performance_date", nullable = false)
    private LocalDateTime performanceDate;

    /**
     * 공연 시간 (분)
     */
    @Column(nullable = false)
    private Integer duration;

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
