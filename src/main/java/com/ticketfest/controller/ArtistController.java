package com.ticketfest.controller;

import com.ticketfest.model.Artist;
import com.ticketfest.service.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 아티스트 컨트롤러
 * 아티스트 관련 API 엔드포인트 제공
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    /**
     * 전체 아티스트 목록 조회
     *
     * @return 아티스트 목록
     */
    @GetMapping
    public ResponseEntity<List<Artist>> getAllArtists() {
        return ResponseEntity.ok(artistService.getAllArtists());
    }

    /**
     * ID로 아티스트 조회
     *
     * @param id 아티스트 ID
     * @return 아티스트 정보
     */
    @GetMapping("/{id}")
    public ResponseEntity<Artist> getArtistById(@PathVariable Long id) {
        Artist artist = artistService.getArtistById(id);
        if (artist == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(artist);
    }

    /**
     * 아티스트 이름 검색
     *
     * @param name 아티스트 이름
     * @return 아티스트 목록
     */
    @GetMapping("/search")
    public ResponseEntity<List<Artist>> searchArtists(@RequestParam String name) {
        return ResponseEntity.ok(artistService.searchArtistsByName(name));
    }

    /**
     * 아티스트 등록
     *
     * @param artist 아티스트 정보
     * @return 등록된 아티스트 정보
     */
    @PostMapping
    public ResponseEntity<Artist> createArtist(@RequestBody Artist artist) {
        return ResponseEntity.ok(artistService.createArtist(artist));
    }

    /**
     * 아티스트 수정
     *
     * @param id 아티스트 ID
     * @param artist 수정할 아티스트 정보
     * @return 수정된 아티스트 정보
     */
    @PutMapping("/{id}")
    public ResponseEntity<Artist> updateArtist(
            @PathVariable Long id,
            @RequestBody Artist artist) {
        return ResponseEntity.ok(artistService.updateArtist(id, artist));
    }

    /**
     * 아티스트 삭제
     *
     * @param id 아티스트 ID
     * @return 응답 메시지
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArtist(@PathVariable Long id) {
        artistService.deleteArtist(id);
        return ResponseEntity.noContent().build();
    }
}
