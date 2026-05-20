package com.ticketfest.repository;

import com.ticketfest.model.IssuedTicket;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 발행 티켓 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface IssuedTicketRepository extends JpaRepository<IssuedTicket, Long> {

    /**
     * QR코드로 배타 락 조회
     *
     * @param qrCode QR코드
     * @return 발행 티켓 정보
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT it FROM IssuedTicket it WHERE it.qrCode = :qrCode")
    Optional<IssuedTicket> findByQrCodeForUpdate(@Param("qrCode") String qrCode);

    /**
     * QR코드로 발행 티켓 조회
     *
     * @param qrCode QR코드
     * @return 발행 티켓 정보
     */
    Optional<IssuedTicket> findByQrCode(String qrCode);

    /**
     * 사용자별 발행 티켓 목록 조회
     *
     * @param userId 사용자 ID
     * @return 발행 티켓 목록
     */
    List<IssuedTicket> findByUserId(Long userId);

    /**
     * 예매별 발행 티켓 목록 조회
     *
     * @param bookingId 예매 ID
     * @return 발행 티켓 목록
     */
    List<IssuedTicket> findByBookingId(Long bookingId);

    /**
     * QR코드 존재 여부 확인
     *
     * @param qrCode QR코드
     * @return 존재 여부
     */
    boolean existsByQrCode(String qrCode);

    /**
     * 미사용 티켓 목록 조회
     *
     * @param isUsed 사용 여부
     * @return 발행 티켓 목록
     */
    List<IssuedTicket> findByIsUsed(Boolean isUsed);

    /**
     * JPQL을 사용한 사용자별 발행 티켓 목록 조회 (User 객체 직접 사용)
     *
     * @param userId 사용자 ID
     * @return 발행 티켓 목록
     */
    @Query("SELECT it FROM IssuedTicket it WHERE it.user.id = :userId ORDER BY it.createdAt DESC")
    List<IssuedTicket> findByUserIdWithDetails(@Param("userId") Long userId);

    /**
     * JPQL을 사용한 사용자별 미사용 티켓 목록 조회
     *
     * @param userId 사용자 ID
     * @return 미사용 발행 티켓 목록
     */
    @Query("SELECT it FROM IssuedTicket it WHERE it.user.id = :userId AND it.isUsed = false")
    List<IssuedTicket> findUnusedTicketsByUserId(@Param("userId") Long userId);
}
