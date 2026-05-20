package com.ticketfest.repository;

import com.ticketfest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 사용자 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 이메일로 사용자 조회
     *
     * @param email 사용자 이메일
     * @return 사용자 정보
     */
    Optional<User> findByEmail(String email);

    /**
     * 제공자 ID로 사용자 조회
     *
     * @param provider OAuth 제공자 (naver, kakao, google 등)
     * @param providerId 제공자의 사용자 ID
     * @return 사용자 정보
     */
    Optional<User> findByProviderAndProviderId(String provider, String providerId);

    /**
     * 이메일 존재 여부 확인
     *
     * @param email 사용자 이메일
     * @return 존재 여부
     */
    boolean existsByEmail(String email);
}
