package com.ticketfest.service;

import com.ticketfest.model.Performance;
import com.ticketfest.repository.PerformanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 공연 서비스 클래스
 * 공연 관련 비즈니스 로직 처리
 *
 * @author TicketFest Team
 */
@Service
@RequiredArgsConstructor
public class PerformanceService {

    private final PerformanceRepository performanceRepository;

    /**
     * 전체 공연 목록 조회
     *
     * @return 공연 목록
     */
    public List<Performance> getAllPerformances() {
        return performanceRepository.findAll();
    }

    /**
     * ID로 공연 조회
     *
     * @param id 공연 ID
     * @return 공연 정보
     */
    public Performance getPerformanceById(Long id) {
        return performanceRepository.findById(id).orElse(null);
    }

    /**
     * 아티스트별 공연 목록 조회
     *
     * @param artistId 아티스트 ID
     * @return 공연 목록
     */
    public List<Performance> getPerformancesByArtistId(Long artistId) {
        return performanceRepository.findByArtistId(artistId);
    }

    /**
     * 날짜별 공연 목록 조회
     *
     * @param startDate 시작일
     * @param endDate 종료일
     * @return 공연 목록
     */
    public List<Performance> getPerformancesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return performanceRepository.findByPerformanceDateBetween(startDate, endDate);
    }

    /**
     * 무대별 공연 목록 조회
     *
     * @param stageName 무대 이름
     * @return 공연 목록
     */
    public List<Performance> getPerformancesByStage(String stageName) {
        return performanceRepository.findByStageName(stageName);
    }

    /**
     * 예정된 공연 목록 조회 (현재 날짜 이후)
     *
     * @return 공연 목록
     */
    public List<Performance> getUpcomingPerformances() {
        return performanceRepository.findByPerformanceDateAfterOrderByPerformanceDateAsc(LocalDateTime.now());
    }

    /**
     * 아티스트 이름으로 공연 검색
     *
     * @param artistName 아티스트 이름
     * @return 공연 목록
     */
    public List<Performance> searchPerformancesByArtistName(String artistName) {
        return performanceRepository.findByArtistNameContaining(artistName);
    }

    /**
     * 공연 등록
     *
     * @param performance 공연 정보
     * @return 등록된 공연 정보
     */
    @Transactional
    public Performance createPerformance(Performance performance) {
        return performanceRepository.save(performance);
    }

    /**
     * 공연 수정
     *
     * @param id 공연 ID
     * @param performance 수정할 공연 정보
     * @return 수정된 공연 정보
     */
    @Transactional
    public Performance updatePerformance(Long id, Performance performance) {
        var existingPerformance = performanceRepository.findById(id);
        if (existingPerformance.isEmpty()) {
            return null;
        }

        Performance updatedPerformance = existingPerformance.get();
        updatedPerformance.setArtist(performance.getArtist());
        updatedPerformance.setStageName(performance.getStageName());
        updatedPerformance.setPerformanceDate(performance.getPerformanceDate());
        updatedPerformance.setDuration(performance.getDuration());

        return performanceRepository.save(updatedPerformance);
    }

    /**
     * 공연 삭제
     *
     * @param id 공연 ID
     */
    @Transactional
    public void deletePerformance(Long id) {
        performanceRepository.deleteById(id);
    }
}
