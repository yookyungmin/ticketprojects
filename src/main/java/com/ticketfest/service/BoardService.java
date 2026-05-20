package com.ticketfest.service;

import com.ticketfest.exception.BoardException;
import com.ticketfest.exception.ErrorCode;
import com.ticketfest.model.Board;
import com.ticketfest.model.User;
import com.ticketfest.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Board 엔티티를 위한 서비스
 * 게시글 CRUD 기능 제공
 *
 * @author TicketFest Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {

    private final BoardRepository boardRepository;
    private final FileStorageService fileStorageService;

    /**
     * 게시글 생성
     */
    @Transactional
    public Board createBoard(Board board, User author) {
        board.setAuthor(author);
        return boardRepository.save(board);
    }

    /**
     * 게시글 수정
     */
    @Transactional
    public Board updateBoard(Long id, Board boardDetails, User currentUser) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new BoardException(ErrorCode.BOARD_NOT_FOUND));

        // 작성자만 수정 가능
        if (!board.getAuthor().getId().equals(currentUser.getId())) {
            throw new BoardException(ErrorCode.BOARD_FORBIDDEN);
        }

        board.setTitle(boardDetails.getTitle());
        board.setContent(boardDetails.getContent());

        return boardRepository.save(board);
    }

    /**
     * 게시글 삭제
     */
    @Transactional
    public void deleteBoard(Long id, User currentUser) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new BoardException(ErrorCode.BOARD_NOT_FOUND));

        // 작성자만 삭제 가능
        if (!board.getAuthor().getId().equals(currentUser.getId())) {
            throw new BoardException(ErrorCode.BOARD_FORBIDDEN);
        }

        // 첨부파일 삭제
        fileStorageService.deleteByBoardId(id);

        boardRepository.delete(board);
    }

    /**
     * 게시글 ID로 조회
     */
    public Board getBoardById(Long id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new BoardException(ErrorCode.BOARD_NOT_FOUND));

        // 조회수 증가
        board.setViewCount(board.getViewCount() + 1);
        boardRepository.save(board);

        return board;
    }

    /**
     * 모든 게시글 조회 (페이지네이션)
     */
    public Page<Board> getAllBoards(Pageable pageable) {
        return boardRepository.findAll(pageable);
    }

    /**
     * 제목으로 게시글 검색 (페이지네이션)
     */
    public Page<Board> searchByTitle(String title, Pageable pageable) {
        return boardRepository.findByTitleContaining(title, pageable);
    }

    /**
     * 내용으로 게시글 검색 (페이지네이션)
     */
    public Page<Board> searchByContent(String content, Pageable pageable) {
        return boardRepository.findByContentContaining(content, pageable);
    }

    /**
     * 제목 또는 내용으로 게시글 검색 (페이지네이션)
     */
    public Page<Board> searchByKeyword(String keyword, Pageable pageable) {
        return boardRepository.findByTitleOrContentContaining(keyword, pageable);
    }

    /**
     * 작성자로 게시글 검색 (페이지네이션)
     */
    public Page<Board> searchByAuthor(String email, Pageable pageable) {
        return boardRepository.findByAuthorEmail(email, pageable);
    }

    /**
     * 파일 첨부
     */
    @Transactional
    public void uploadFile(Long boardId, MultipartFile file) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new BoardException(ErrorCode.BOARD_NOT_FOUND));

        fileStorageService.storeFile(file, boardId);
    }
}
