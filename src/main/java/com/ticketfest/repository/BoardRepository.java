package com.ticketfest.repository;

import com.ticketfest.model.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Board 엔티티를 위한 JPA Repository
 *
 * @author TicketFest Team
 */
@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {

    /**
     * 제목으로 게시글 검색 (페이지네이션)
     */
    Page<Board> findByTitleContaining(String title, Pageable pageable);

    /**
     * 내용으로 게시글 검색 (페이지네이션)
     */
    Page<Board> findByContentContaining(String content, Pageable pageable);

    /**
     * 제목 또는 내용으로 게시글 검색 (페이지네이션)
     */
    @Query("SELECT b FROM Board b WHERE b.title LIKE %:keyword% OR b.content LIKE %:keyword%")
    Page<Board> findByTitleOrContentContaining(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 작성자로 게시글 검색 (페이지네이션)
     */
    @Query("SELECT b FROM Board b WHERE b.author.email = :email")
    Page<Board> findByAuthorEmail(@Param("email") String email, Pageable pageable);
}
