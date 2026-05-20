package com.ticketfest.repository;

import com.ticketfest.model.Artist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 아티스트 JPA Repository 인터페이스
 * Spring Data JPA를 사용한 데이터베이스 접근 계층
 *
 * @author TicketFest Team
 */
@Repository
public interface ArtistRepository extends JpaRepository<Artist, Long> {

    /**
     * 이름으로 아티스트 조회 (대소문자 구분 없이)
     *
     * @param name 아티스트 이름
     * @return 아티스트 목록
     */
    List<Artist> findByNameContainingIgnoreCase(String name);

    /**
     * 장르별 아티스트 목록 조회
     *
     * @param genre 장르
     * @return 아티스트 목록
     */
    List<Artist> findByGenre(String genre);

    /**
     * 국가별 아티스트 목록 조회
     *
     * @param country 국가
     * @return 아티스트 목록
     */
    List<Artist> findByCountry(String country);
}
