package com.ticketfest.repository;

import com.ticketfest.model.Performance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 공연 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface PerformanceRepository extends JpaRepository<Performance, Long> {

    /**
     * 아티스트별 공연 목록 조회
     *
     * @param artistId 아티스트 ID
     * @return 공연 목록
     */
    List<Performance> findByArtistId(Long artistId);

    /**
     * 날짜 범위 내 공연 목록 조회
     *
     * @param startDate 시작일
     * @param endDate 종료일
     * @return 공연 목록
     */
    List<Performance> findByPerformanceDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 무대별 공연 목록 조회
     *
     * @param stageName 무대 이름
     * @return 공연 목록
     */
    List<Performance> findByStageName(String stageName);

    /**
     * 특정 날짜 이후의 공연 목록 조회
     *
     * @param performanceDate 공연 날짜
     * @return 공연 목록
     */
    List<Performance> findByPerformanceDateAfterOrderByPerformanceDateAsc(LocalDateTime performanceDate);

    /**
     * JPQL을 사용한 복잡한 쿼리: 아티스트 이름으로 공연 검색
     *
     * @param artistName 아티스트 이름
     * @return 공연 목록
     */
    @Query("SELECT p FROM Performance p JOIN p.artist a WHERE a.name LIKE %:artistName%")
    List<Performance> findByArtistNameContaining(@Param("artistName") String artistName);
}
