package com.ticketfest.controller;

import com.ticketfest.model.Board;
import com.ticketfest.model.User;
import com.ticketfest.service.BoardService;
import com.ticketfest.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Board 엔티티를 위한 REST 컨트롤러
 * 게시글 CRUD API 제공
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;
    private final UserService userService;

    /**
     * 게시글 생성
     * POST /api/boards
     */
    @PostMapping
    public ResponseEntity<Board> createBoard(@RequestBody Board board, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User author = userService.getUserById(userId);
        Board createdBoard = boardService.createBoard(board, author);
        return ResponseEntity.ok(createdBoard);
    }

    /**
     * 게시글 수정
     * PUT /api/boards/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Board> updateBoard(
            @PathVariable Long id,
            @RequestBody Board boardDetails,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User currentUser = userService.getUserById(userId);
        Board updatedBoard = boardService.updateBoard(id, boardDetails, currentUser);
        return ResponseEntity.ok(updatedBoard);
    }

    /**
     * 게시글 삭제
     * DELETE /api/boards/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable Long id, Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        User currentUser = userService.getUserById(userId);
        boardService.deleteBoard(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * 게시글 상세 조회
     * GET /api/boards/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Board> getBoardById(@PathVariable Long id) {
        Board board = boardService.getBoardById(id);
        return ResponseEntity.ok(board);
    }

    /**
     * 모든 게시글 조회 (페이지네이션)
     * GET /api/boards?page=0&size=10&sort=id,desc
     */
    @GetMapping
    public ResponseEntity<Page<Board>> getAllBoards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Board> boards = boardService.getAllBoards(pageable);
        return ResponseEntity.ok(boards);
    }

    /**
     * 제목으로 게시글 검색
     * GET /api/boards/search/title?title={title}&page=0&size=10
     */
    @GetMapping("/search/title")
    public ResponseEntity<Page<Board>> searchByTitle(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Board> boards = boardService.searchByTitle(title, pageable);
        return ResponseEntity.ok(boards);
    }

    /**
     * 내용으로 게시글 검색
     * GET /api/boards/search/content?content={content}&page=0&size=10
     */
    @GetMapping("/search/content")
    public ResponseEntity<Page<Board>> searchByContent(
            @RequestParam String content,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Board> boards = boardService.searchByContent(content, pageable);
        return ResponseEntity.ok(boards);
    }

    /**
     * 키워드로 게시글 검색 (제목 또는 내용)
     * GET /api/boards/search/keyword?keyword={keyword}&page=0&size=10
     */
    @GetMapping("/search/keyword")
    public ResponseEntity<Page<Board>> searchByKeyword(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Board> boards = boardService.searchByKeyword(keyword, pageable);
        return ResponseEntity.ok(boards);
    }

    /**
     * 작성자로 게시글 검색
     * GET /api/boards/search/author?email={email}&page=0&size=10
     */
    @GetMapping("/search/author")
    public ResponseEntity<Page<Board>> searchByAuthor(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Board> boards = boardService.searchByAuthor(email, pageable);
        return ResponseEntity.ok(boards);
    }

    /**
     * 파일 첨부
     * POST /api/boards/{id}/upload
     */
    @PostMapping("/{id}/upload")
    public ResponseEntity<String> uploadFile(
            @PathVariable Long id,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        boardService.uploadFile(id, file);
        return ResponseEntity.ok("File uploaded successfully");
    }
}
