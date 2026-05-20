package com.ticketfest.repository;

import com.ticketfest.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Attachment 엔티티를 위한 JPA Repository
 *
 * @author TicketFest Team
 */
@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    /**
     * 게시글 ID로 첨부파일 목록 조회
     */
    List<Attachment> findByBoardId(Long boardId);

    /**
     * 게시글 ID로 첨부파일 삭제
     */
    void deleteByBoardId(Long boardId);
}
