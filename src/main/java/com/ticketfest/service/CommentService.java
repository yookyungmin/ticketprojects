package com.ticketfest.service;

import com.ticketfest.exception.CommentException;
import com.ticketfest.exception.ErrorCode;
import com.ticketfest.model.Board;
import com.ticketfest.model.Comment;
import com.ticketfest.model.User;
import com.ticketfest.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Comment 엔티티를 위한 서비스
 * 댓글 CRUD 기능 제공
 *
 * @author TicketFest Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepository commentRepository;
    private final BoardService boardService;

    /**
     * 댓글 생성
     */
    @Transactional
    public Comment createComment(Long boardId, Comment comment, User author) {
        Board board = boardService.getBoardById(boardId);
        comment.setAuthor(author);
        comment.setBoard(board);
        return commentRepository.save(comment);
    }

    /**
     * 대댓글 생성
     */
    @Transactional
    public Comment createReply(Long boardId, Long parentId, Comment comment, User author) {
        Board board = boardService.getBoardById(boardId);
        Comment parentComment = commentRepository.findById(parentId)
                .orElseThrow(() -> new CommentException(ErrorCode.PARENT_COMMENT_NOT_FOUND));

        comment.setAuthor(author);
        comment.setBoard(board);
        comment.setParentId(parentId);

        return commentRepository.save(comment);
    }

    /**
     * 댓글 수정
     */
    @Transactional
    public Comment updateComment(Long id, Comment commentDetails, User currentUser) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentException(ErrorCode.COMMENT_NOT_FOUND));

        // 작성자만 수정 가능
        if (!comment.getAuthor().getId().equals(currentUser.getId())) {
            throw new CommentException(ErrorCode.COMMENT_FORBIDDEN);
        }

        comment.setContent(commentDetails.getContent());

        return commentRepository.save(comment);
    }

    /**
     * 댓글 삭제
     */
    @Transactional
    public void deleteComment(Long id, User currentUser) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentException(ErrorCode.COMMENT_NOT_FOUND));

        // 작성자만 삭제 가능
        if (!comment.getAuthor().getId().equals(currentUser.getId())) {
            throw new CommentException(ErrorCode.COMMENT_FORBIDDEN);
        }

        commentRepository.delete(comment);
    }

    /**
     * 댓글 ID로 조회
     */
    public Comment getCommentById(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new CommentException(ErrorCode.COMMENT_NOT_FOUND));
    }

    /**
     * 게시글 ID로 댓글 목록 조회
     */
    public List<Comment> getCommentsByBoardId(Long boardId) {
        return commentRepository.findByBoardIdOrderByCreatedAtAsc(boardId);
    }

    /**
     * 부모 댓글 ID로 대댓글 목록 조회
     */
    public List<Comment> getRepliesByParentId(Long parentId) {
        return commentRepository.findByParentIdOrderByCreatedAtAsc(parentId);
    }
}
