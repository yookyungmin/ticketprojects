package com.ticketfest.repository;

import com.ticketfest.model.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 티켓 유형 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface TicketTypeRepository extends JpaRepository<TicketType, Long> {

    /**
     * 이름으로 티켓 유형 조회
     *
     * @param name 티켓 유형 이름
     * @return 티켓 유형 정보
     */
    Optional<TicketType> findByName(String name);

    /**
     * 이름으로 티켓 유형 존재 여부 확인
     *
     * @param name 티켓 유형 이름
     * @return 존재 여부
     */
    boolean existsByName(String name);
}
