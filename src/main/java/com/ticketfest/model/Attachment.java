package com.ticketfest.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 첨부파일 엔티티
 * JPA Entity로 데이터베이스 attachments 테이블 매핑
 *
 * @author TicketFest Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "attachments")
public class Attachment {

    /**
     * 첨부파일 ID (기본키, 자동 생성)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 원본 파일명
     */
    @Column(name = "original_name", nullable = false, length = 255)
    private String originalName;

    /**
     * 저장된 파일명
     */
    @Column(name = "stored_name", nullable = false, length = 255)
    private String storedName;

    /**
     * 파일 경로
     */
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    /**
     * 파일 크기 (바이트)
     */
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    /**
     * 파일 타입 (MIME)
     */
    @Column(name = "content_type", length = 100)
    private String contentType;

    /**
     * 게시글 (Many-to-One 관계)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;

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
