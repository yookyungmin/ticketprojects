package com.ticketfest.repository;

import com.ticketfest.model.Payment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 결제 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * 결제 ID로 배타 락 조회
     *
     * @param id 결제 ID
     * @return 결제 정보
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") Long id);

    /**
     * 예매 ID로 결제 조회
     *
     * @param bookingId 예매 ID
     * @return 결제 정보
     */
    Optional<Payment> findByBookingId(Long bookingId);

    /**
     * 사용자별 결제 목록 조회
     *
     * @param userId 사용자 ID
     * @return 결제 목록
     */
    List<Payment> findByUserId(Long userId);

    /**
     * 거래 ID로 결제 조회
     *
     * @param transactionId 거래 ID
     * @return 결제 정보
     */
    Optional<Payment> findByTransactionId(String transactionId);

    /**
     * 상태별 결제 목록 조회
     *
     * @param status 상태
     * @return 결제 목록
     */
    List<Payment> findByStatus(String status);

    /**
     * 거래 ID 존재 여부 확인
     *
     * @param transactionId 거래 ID
     * @return 존재 여부
     */
    boolean existsByTransactionId(String transactionId);

    /**
     * JPQL을 사용한 사용자별 결제 목록 조회 (User 객체 직접 사용)
     *
     * @param userId 사용자 ID
     * @return 결제 목록
     */
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdWithDetails(@Param("userId") Long userId);
}
