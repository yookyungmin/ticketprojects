package com.ticketfest.repository;

import com.ticketfest.model.Ticket;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 티켓 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    /**
     * 티켓 ID로 배타 락 조회
     *
     * @param id 티켓 ID
     * @return 티켓 정보
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.id = :id")
    Optional<Ticket> findByIdForUpdate(@Param("id") Long id);

    /**
     * 티켓 유형별 티켓 목록 조회
     *
     * @param ticketTypeId 티켓 유형 ID
     * @return 티켓 목록
     */
    List<Ticket> findByTicketTypeId(Long ticketTypeId);

    /**
     * 공연 날짜별 티켓 목록 조회
     *
     * @param performanceDate 공연 날짜
     * @return 티켓 목록
     */
    List<Ticket> findByPerformanceDate(LocalDate performanceDate);

    /**
     * 상태별 티켓 목록 조회
     *
     * @param status 상태
     * @return 티켓 목록
     */
    List<Ticket> findByStatus(String status);

    /**
     * 티켓 유형과 공연 날짜로 티켓 조회
     *
     * @param ticketTypeId 티켓 유형 ID
     * @param performanceDate 공연 날짜
     * @return 티켓 목록
     */
    List<Ticket> findByTicketTypeIdAndPerformanceDate(Long ticketTypeId, LocalDate performanceDate);

    /**
     * 예매 가능한 티켓 목록 조회 (availableQuantity > 0 AND status = 'SALE_AVAILABLE')
     *
     * @return 티켓 목록
     */
    List<Ticket> findByAvailableQuantityGreaterThanAndStatus(Integer availableQuantity, String status);
}
