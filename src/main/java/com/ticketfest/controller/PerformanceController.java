package com.ticketfest.controller;

import com.ticketfest.model.Performance;
import com.ticketfest.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 공연 컨트롤러
 * 공연 관련 API 엔드포인트 제공
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/performances")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService performanceService;

    /**
     * 전체 공연 목록 조회
     *
     * @return 공연 목록
     */
    @GetMapping
    public ResponseEntity<List<Performance>> getAllPerformances() {
        return ResponseEntity.ok(performanceService.getAllPerformances());
    }

    /**
     * ID로 공연 조회
     *
     * @param id 공연 ID
     * @return 공연 정보
     */
    @GetMapping("/{id}")
    public ResponseEntity<Performance> getPerformanceById(@PathVariable Long id) {
        Performance performance = performanceService.getPerformanceById(id);
        if (performance == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(performance);
    }

    /**
     * 아티스트별 공연 목록 조회
     *
     * @param artistId 아티스트 ID
     * @return 공연 목록
     */
    @GetMapping("/artist/{artistId}")
    public ResponseEntity<List<Performance>> getPerformancesByArtist(@PathVariable Long artistId) {
        return ResponseEntity.ok(performanceService.getPerformancesByArtistId(artistId));
    }

    /**
     * 예정된 공연 목록 조회
     *
     * @return 공연 목록
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<Performance>> getUpcomingPerformances() {
        return ResponseEntity.ok(performanceService.getUpcomingPerformances());
    }

    /**
     * 공연 등록 (관리자용)
     *
     * @param performance 공연 정보
     * @return 등록된 공연 정보
     */
    @PostMapping
    public ResponseEntity<Performance> createPerformance(@RequestBody Performance performance) {
        return ResponseEntity.ok(performanceService.createPerformance(performance));
    }

    /**
     * 공연 수정 (관리자용)
     *
     * @param id 공연 ID
     * @param performance 수정할 공연 정보
     * @return 수정된 공연 정보
     */
    @PutMapping("/{id}")
    public ResponseEntity<Performance> updatePerformance(
            @PathVariable Long id,
            @RequestBody Performance performance) {
        return ResponseEntity.ok(performanceService.updatePerformance(id, performance));
    }

    /**
     * 공연 삭제 (관리자용)
     *
     * @param id 공연 ID
     * @return 응답 메시지
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerformance(@PathVariable Long id) {
        performanceService.deletePerformance(id);
        return ResponseEntity.noContent().build();
    }
}
