package com.ticketfest.controller;

import com.ticketfest.model.Comment;
import com.ticketfest.model.User;
import com.ticketfest.service.CommentService;
import com.ticketfest.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Comment 엔티티를 위한 REST 컨트롤러
 * 댓글 CRUD API 제공
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final UserService userService;

    /**
     * 댓글 생성
     * POST /api/comments?boardId={boardId}
     */
    @PostMapping
    public ResponseEntity<Comment> createComment(
            @RequestParam Long boardId,
            @RequestBody Comment comment,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User author = userService.getUserById(userId);
        Comment createdComment = commentService.createComment(boardId, comment, author);
        return ResponseEntity.ok(createdComment);
    }

    /**
     * 대댓글 생성
     * POST /api/comments/reply?boardId={boardId}&parentId={parentId}
     */
    @PostMapping("/reply")
    public ResponseEntity<Comment> createReply(
            @RequestParam Long boardId,
            @RequestParam Long parentId,
            @RequestBody Comment comment,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User author = userService.getUserById(userId);
        Comment createdComment = commentService.createReply(boardId, parentId, comment, author);
        return ResponseEntity.ok(createdComment);
    }

    /**
     * 댓글 수정
     * PUT /api/comments/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Comment> updateComment(
            @PathVariable Long id,
            @RequestBody Comment commentDetails,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User currentUser = userService.getUserById(userId);
        Comment updatedComment = commentService.updateComment(id, commentDetails, currentUser);
        return ResponseEntity.ok(updatedComment);
    }

    /**
     * 댓글 삭제
     * DELETE /api/comments/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User currentUser = userService.getUserById(userId);
        commentService.deleteComment(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * 댓글 상세 조회
     * GET /api/comments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Comment> getCommentById(@PathVariable Long id) {
        Comment comment = commentService.getCommentById(id);
        return ResponseEntity.ok(comment);
    }

    /**
     * 게시글 ID로 댓글 목록 조회
     * GET /api/comments/board/{boardId}
     */
    @GetMapping("/board/{boardId}")
    public ResponseEntity<List<Comment>> getCommentsByBoardId(@PathVariable Long boardId) {
        List<Comment> comments = commentService.getCommentsByBoardId(boardId);
        return ResponseEntity.ok(comments);
    }

    /**
     * 부모 댓글 ID로 대댓글 목록 조회
     * GET /api/comments/reply/{parentId}
     */
    @GetMapping("/reply/{parentId}")
    public ResponseEntity<List<Comment>> getRepliesByParentId(@PathVariable Long parentId) {
        List<Comment> replies = commentService.getRepliesByParentId(parentId);
        return ResponseEntity.ok(replies);
    }
}
