package com.ticketfest.controller;

import com.ticketfest.model.Artist;
import com.ticketfest.model.Performance;
import com.ticketfest.repository.ArtistRepository;
import com.ticketfest.repository.PerformanceRepository;
import com.ticketfest.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DB 확인용 컨트롤러
 * 개발자가 직접 데이터를 조회할 수 있게 하는 API 제공
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/db")
@RequiredArgsConstructor
public class DbDebugController {

    private final ArtistRepository artistRepository;
    private final PerformanceRepository performanceRepository;
    private final TicketRepository ticketRepository;

    /**
     * DB 연결 확인
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> checkDbHealth() {
        Map<String, Object> health = new HashMap<>();
        try {
            long artistCount = artistRepository.count();
            long performanceCount = performanceRepository.count();
            long ticketCount = ticketRepository.count();

            health.put("status", "UP");
            health.put("database", "ticketfest");
            health.put("artists", artistCount);
            health.put("performances", performanceCount);
            health.put("tickets", ticketCount);

            return ResponseEntity.ok(health);
        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            return ResponseEntity.status(500).body(health);
        }
    }

    /**
     * 아티스트 목록 조회
     */
    @GetMapping("/artists")
    public ResponseEntity<List<Artist>> getAllArtists() {
        return ResponseEntity.ok(artistRepository.findAll());
    }

    /**
     * 아티스트 ID로 조회
     */
    @GetMapping("/artists/{id}")
    public ResponseEntity<Artist> getArtistById(@PathVariable Long id) {
        return ResponseEntity.ok(artistRepository.findById(id).orElse(null));
    }

    /**
     * 공연 목록 조회
     */
    @GetMapping("/performances")
    public ResponseEntity<List<Performance>> getAllPerformances() {
        return ResponseEntity.ok(performanceRepository.findAll());
    }

    /**
     * 공연 ID로 조회
     */
    @GetMapping("/performances/{id}")
    public ResponseEntity<Performance> getPerformanceById(@PathVariable Long id) {
        return ResponseEntity.ok(performanceRepository.findById(id).orElse(null));
    }

    /**
     * DB 통계 조회
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("artistCount", artistRepository.count());
        stats.put("performanceCount", performanceRepository.count());
        stats.put("ticketCount", ticketRepository.count());
        return ResponseEntity.ok(stats);
    }

    /**
     * 특정 아티스트의 공연만 조회
     */
    @GetMapping("/performances/by-artist/{artistId}")
    public ResponseEntity<List<Performance>> getPerformancesByArtist(@PathVariable Long artistId) {
        return ResponseEntity.ok(performanceRepository.findByArtistId(artistId));
    }
}
