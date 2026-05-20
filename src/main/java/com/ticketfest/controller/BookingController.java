package com.ticketfest.controller;

import com.ticketfest.model.Booking;
import com.ticketfest.repository.BookingRepository;
import com.ticketfest.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 예매 관련 컨트롤러
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    /**
     * 전체 예매 목록 조회
     */
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingRepository.findAll());
    }

    /**
     * 내 예매 목록 조회
     */
    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(org.springframework.security.core.Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(bookingRepository.findByUserIdWithDetails(userId));
    }

    /**
     * 예매 번호로 조회
     */
    @GetMapping("/number/{bookingNumber}")
    public ResponseEntity<Booking> getBookingByNumber(@PathVariable String bookingNumber) {
        return bookingRepository.findByBookingNumber(bookingNumber)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 예매 ID로 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 예매 생성
     */
    @PostMapping
    public ResponseEntity<?> createBooking(
            @RequestBody Map<String, Object> request,
            org.springframework.security.core.Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();

        Object ticketIdRaw = request.get("ticketId");
        Object quantityRaw = request.get("quantity");
        if (!(ticketIdRaw instanceof Number) || !(quantityRaw instanceof Number)) {
            return ResponseEntity.badRequest().body("ticketId and quantity are required");
        }

        Long ticketId = ((Number) ticketIdRaw).longValue();
        int quantity = ((Number) quantityRaw).intValue();
        if (quantity <= 0) {
            return ResponseEntity.badRequest().body("quantity must be greater than 0");
        }

        return ResponseEntity.ok(bookingService.createBooking(userId, ticketId, quantity));
    }

    /**
     * 예매 취소
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        bookingService.cancelBooking(userId, id);
        return ResponseEntity.ok(Map.of("message", "Booking cancelled"));
    }
}
