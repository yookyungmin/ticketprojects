package com.ticketfest.controller;

import com.ticketfest.model.IssuedTicket;
import com.ticketfest.model.Ticket;
import com.ticketfest.model.TicketType;
import com.ticketfest.repository.IssuedTicketRepository;
import com.ticketfest.repository.TicketRepository;
import com.ticketfest.repository.TicketTypeRepository;
import com.ticketfest.service.TicketUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 티켓 관련 컨트롤러
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketRepository ticketRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final IssuedTicketRepository issuedTicketRepository;
    private final TicketUsageService ticketUsageService;

    /**
     * 전체 티켓 목록 조회
     */
    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketRepository.findAll());
    }

    /**
     * 예매 가능한 티켓 목록 조회
     */
    @GetMapping("/available")
    public ResponseEntity<List<Ticket>> getAvailableTickets() {
        return ResponseEntity.ok(ticketRepository.findByAvailableQuantityGreaterThanAndStatus(0, "SALE_AVAILABLE"));
    }

    /**
     * 티켓 ID로 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ticketRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 공연 날짜별 티켓 목록 조회
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<List<Ticket>> getTicketsByDate(@PathVariable String date) {
        LocalDate parsed = LocalDate.parse(date);
        return ResponseEntity.ok(ticketRepository.findByPerformanceDate(parsed));
    }

    /**
     * 티켓 유형별 티켓 목록 조회
     */
    @GetMapping("/type/{ticketTypeId}")
    public ResponseEntity<List<Ticket>> getTicketsByType(@PathVariable Long ticketTypeId) {
        return ResponseEntity.ok(ticketRepository.findByTicketTypeId(ticketTypeId));
    }

    /**
     * 전체 티켓 유형 목록 조회
     */
    @GetMapping("/types")
    public ResponseEntity<List<TicketType>> getAllTicketTypes() {
        return ResponseEntity.ok(ticketTypeRepository.findAll());
    }

    /**
     * 티켓 유형 ID로 조회
     */
    @GetMapping("/types/{id}")
    public ResponseEntity<TicketType> getTicketTypeById(@PathVariable Long id) {
        return ticketTypeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 내 발행 티켓 목록 조회
     */
    @GetMapping("/issued/my")
    public ResponseEntity<List<IssuedTicket>> getMyIssuedTickets(org.springframework.security.core.Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(issuedTicketRepository.findByUserIdWithDetails(userId));
    }

    /**
     * QR 코드로 발행 티켓 조회
     */
    @GetMapping("/issued/qr/{qrCode}")
    public ResponseEntity<IssuedTicket> getIssuedTicketByQrCode(@PathVariable String qrCode) {
        return issuedTicketRepository.findByQrCode(qrCode)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 티켓 사용 처리
     */
    @PostMapping("/issued/use")
    public ResponseEntity<?> useTicket(@RequestBody Map<String, String> request) {
        String qrCode = request.get("qrCode");
        if (qrCode == null || qrCode.isBlank()) {
            return ResponseEntity.badRequest().body("qrCode is required");
        }

        ticketUsageService.useTicket(qrCode);
        return ResponseEntity.ok(Map.of("message", "Ticket used"));
    }
}
