package com.ticketfest.service;

import com.ticketfest.model.Artist;
import com.ticketfest.repository.ArtistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 아티스트 서비스 클래스
 * 아티스트 관련 비즈니스 로직 처리
 *
 * @author TicketFest Team
 */
@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;

    /**
     * 전체 아티스트 목록 조회
     *
     * @return 아티스트 목록
     */
    public List<Artist> getAllArtists() {
        return artistRepository.findAll();
    }

    /**
     * ID로 아티스트 조회
     *
     * @param id 아티스트 ID
     * @return 아티스트 정보
     */
    public Artist getArtistById(Long id) {
        return artistRepository.findById(id).orElse(null);
    }

    /**
     * 이름으로 아티스트 검색
     *
     * @param name 아티스트 이름
     * @return 아티스트 목록
     */
    public List<Artist> searchArtistsByName(String name) {
        return artistRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * 장르별 아티스트 목록 조회
     *
     * @param genre 장르
     * @return 아티스트 목록
     */
    public List<Artist> getArtistsByGenre(String genre) {
        return artistRepository.findByGenre(genre);
    }

    /**
     * 아티스트 등록
     *
     * @param artist 아티스트 정보
     * @return 등록된 아티스트 정보
     */
    @Transactional
    public Artist createArtist(Artist artist) {
        return artistRepository.save(artist);
    }

    /**
     * 아티스트 수정
     *
     * @param id 아티스트 ID
     * @param artist 수정할 아티스트 정보
     * @return 수정된 아티스트 정보
     */
    @Transactional
    public Artist updateArtist(Long id, Artist artist) {
        Optional<Artist> existingArtist = artistRepository.findById(id);
        if (existingArtist.isEmpty()) {
            return null;
        }

        Artist updatedArtist = existingArtist.get();
        updatedArtist.setName(artist.getName());
        updatedArtist.setDescription(artist.getDescription());
        updatedArtist.setImageUrl(artist.getImageUrl());
        updatedArtist.setGenre(artist.getGenre());
        updatedArtist.setCountry(artist.getCountry());

        return artistRepository.save(updatedArtist);
    }

    /**
     * 아티스트 삭제
     *
     * @param id 아티스트 ID
     */
    @Transactional
    public void deleteArtist(Long id) {
        artistRepository.deleteById(id);
    }
}
