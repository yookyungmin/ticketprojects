package com.ticketfest.repository;

import com.ticketfest.model.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 예매 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * 예매 ID로 배타 락 조회
     *
     * @param id 예매 ID
     * @return 예매 정보
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    /**
     * 예매 번호로 예매 조회
     *
     * @param bookingNumber 예매 번호
     * @return 예매 정보
     */
    Optional<Booking> findByBookingNumber(String bookingNumber);

    /**
     * 사용자별 예매 목록 조회
     *
     * @param userId 사용자 ID
     * @return 예매 목록
     */
    List<Booking> findByUserId(Long userId);

    /**
     * 사용자 ID와 상태별 예매 목록 조회
     *
     * @param userId 사용자 ID
     * @param status 상태
     * @return 예매 목록
     */
    List<Booking> findByUserIdAndStatus(Long userId, String status);

    /**
     * 티켓 ID별 예매 목록 조회
     *
     * @param ticketId 티켓 ID
     * @return 예매 목록
     */
    List<Booking> findByTicketId(Long ticketId);

    /**
     * 예매 번호 존재 여부 확인
     *
     * @param bookingNumber 예매 번호
     * @return 존재 여부
     */
    boolean existsByBookingNumber(String bookingNumber);

    /**
     * JPQL을 사용한 사용자별 예매 목록 조회 (User 객체 직접 사용)
     *
     * @param userId 사용자 ID
     * @return 예매 목록
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId ORDER BY b.createdAt DESC")
    List<Booking> findByUserIdWithDetails(@Param("userId") Long userId);
}
