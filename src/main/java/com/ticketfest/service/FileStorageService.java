package com.ticketfest.service;

import com.ticketfest.exception.BoardException;
import com.ticketfest.exception.ErrorCode;
import com.ticketfest.exception.FileStorageException;
import com.ticketfest.model.Attachment;
import com.ticketfest.model.Board;
import com.ticketfest.repository.AttachmentRepository;
import com.ticketfest.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * 파일 저장소 서비스
 * 파일 업로드, 다운로드, 삭제 기능 제공
 *
 * @author TicketFest Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    private final AttachmentRepository attachmentRepository;
    private final BoardRepository boardRepository;

    /**
     * 파일 저장 경로 초기화
     */
    public void init() {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Upload directory created: {}", uploadPath.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to create upload directory", e);
            throw new FileStorageException(ErrorCode.FILE_UPLOAD_INIT_FAILED, e);
        }
    }

    /**
     * 파일 저장
     */
    public String storeFile(MultipartFile file, Long boardId) {
        init();

        try {
            // 고유한 파일명 생성
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String storedFilename = UUID.randomUUID() + fileExtension;

            // 파일 저장
            Path targetLocation = Paths.get(uploadDir).resolve(storedFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Board 엔티티 조회
            Board board = boardRepository.findById(boardId)
                    .orElseThrow(() -> new BoardException(ErrorCode.BOARD_NOT_FOUND));

            // Attachment 엔티티 생성 및 저장
            Attachment attachment = Attachment.builder()
                    .originalName(originalFilename)
                    .storedName(storedFilename)
                    .filePath(targetLocation.toString())
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .board(board)
                    .build();

            attachmentRepository.save(attachment);
            log.info("File stored successfully: {}", storedFilename);

            return storedFilename;
        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new FileStorageException(ErrorCode.FILE_STORE_FAILED, e);
        }
    }

    /**
     * 파일 불러오기
     */
    public Path loadFile(String storedFilename) {
        return Paths.get(uploadDir).resolve(storedFilename).normalize();
    }

    /**
     * 파일 삭제
     */
    public void deleteFile(String storedFilename) {
        try {
            Path filePath = loadFile(storedFilename);
            Files.deleteIfExists(filePath);
            log.info("File deleted successfully: {}", storedFilename);
        } catch (IOException e) {
            log.error("Failed to delete file", e);
            throw new FileStorageException(ErrorCode.FILE_DELETE_FAILED, e);
        }
    }

    /**
     * Attachment 엔티티 삭제 (파일도 함께 삭제)
     */
    public void deleteAttachment(Long attachmentId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new FileStorageException(ErrorCode.ATTACHMENT_NOT_FOUND));

        deleteFile(attachment.getStoredName());
        attachmentRepository.delete(attachment);
    }

    /**
     * 게시글 ID로 모든 첨부파일 삭제
     */
    public void deleteByBoardId(Long boardId) {
        var attachments = attachmentRepository.findByBoardId(boardId);
        for (Attachment attachment : attachments) {
            deleteFile(attachment.getStoredName());
        }
        attachmentRepository.deleteByBoardId(boardId);
    }
}
