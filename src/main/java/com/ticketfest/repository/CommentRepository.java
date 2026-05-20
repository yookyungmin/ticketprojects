package com.ticketfest.repository;

import com.ticketfest.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Comment 엔티티를 위한 JPA Repository
 *
 * @author TicketFest Team
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * 게시글 ID로 댓글 목록 조회 (생성일시 오름차순)
     */
    List<Comment> findByBoardIdOrderByCreatedAtAsc(Long boardId);

    /**
     * 부모 댓글 ID로 대댓글 목록 조회
     */
    List<Comment> findByParentIdOrderByCreatedAtAsc(Long parentId);

    /**
     * 게시글 ID로 댓글 삭제
     */
    void deleteByBoardId(Long boardId);
}
