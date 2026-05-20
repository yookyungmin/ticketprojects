package com.ticketfest.controller;

import com.ticketfest.model.Payment;
import com.ticketfest.repository.PaymentRepository;
import com.ticketfest.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 결제 관련 컨트롤러
 *
 * @author TicketFest Team
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;

    /**
     * 전체 결제 목록 조회
     */
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAll());
    }

    /**
     * 내 결제 목록 조회
     */
    @GetMapping("/my")
    public ResponseEntity<List<Payment>> getMyPayments(org.springframework.security.core.Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(paymentRepository.findByUserIdWithDetails(userId));
    }

    /**
     * 결제 ID로 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return paymentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 결제 생성
     */
    @PostMapping
    public ResponseEntity<?> createPayment(
            @RequestBody Map<String, Object> request,
            org.springframework.security.core.Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();

        Object bookingIdRaw = request.get("bookingId");
        if (!(bookingIdRaw instanceof Number)) {
            return ResponseEntity.badRequest().body("bookingId is required");
        }
        Long bookingId = ((Number) bookingIdRaw).longValue();

        String paymentMethod = String.valueOf(request.getOrDefault("paymentMethod", "CARD"));

        return ResponseEntity.ok(paymentService.createPayment(userId, bookingId, paymentMethod));
    }

    /**
     * 결제 환불
     */
    @PostMapping("/{id}/refund")
    public ResponseEntity<?> refundPayment(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        PaymentService.RefundResult result = paymentService.refundPayment(userId, id);
        return ResponseEntity.ok(Map.of(
                "message", "Payment refunded",
                "refundRate", result.refundRate(),
                "refundAmount", result.refundAmount(),
                "policyLabel", result.policyLabel()
        ));
    }
}
