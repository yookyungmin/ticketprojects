package com.ticketfest.service;

import com.ticketfest.exception.AuthException;
import com.ticketfest.exception.BookingException;
import com.ticketfest.exception.ErrorCode;
import com.ticketfest.exception.PaymentException;
import com.ticketfest.exception.TicketException;
import com.ticketfest.model.Booking;
import com.ticketfest.model.IssuedTicket;
import com.ticketfest.model.Payment;
import com.ticketfest.model.Ticket;
import com.ticketfest.model.User;
import com.ticketfest.repository.BookingRepository;
import com.ticketfest.repository.IssuedTicketRepository;
import com.ticketfest.repository.PaymentRepository;
import com.ticketfest.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    public record RefundResult(BigDecimal refundAmount, int refundRate, String policyLabel) {}

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final IssuedTicketRepository issuedTicketRepository;
    private final TicketRepository ticketRepository;
    private final UserService userService;

    @Transactional
    public Payment createPayment(Long userId, Long bookingId, String paymentMethod) {
        User user = userService.getUserById(userId);
        if (user == null) {
            throw new AuthException(ErrorCode.UNAUTHORIZED);
        }

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new BookingException(ErrorCode.BOOKING_NOT_FOUND));

        if (booking.getUser() == null || !userId.equals(booking.getUser().getId())) {
            throw new AuthException(ErrorCode.FORBIDDEN);
        }
        if (!"PENDING".equalsIgnoreCase(booking.getStatus())) {
            throw new BookingException(ErrorCode.ONLY_PENDING_BOOKINGS_CAN_BE_PAID);
        }
        if (paymentRepository.findByBookingId(bookingId).isPresent()) {
            throw new PaymentException(ErrorCode.PAYMENT_ALREADY_EXISTS);
        }

        Payment payment = Payment.builder()
                .booking(booking)
                .user(user)
                .paymentMethod(paymentMethod)
                .amount(booking.getTotalPrice())
                .status("SUCCESS")
                .transactionId("TX-" + UUID.randomUUID())
                .build();

        try {
            Payment saved = paymentRepository.save(payment);

            booking.setStatus("PAID");
            bookingRepository.save(booking);

            for (int i = 0; i < booking.getQuantity(); i++) {
                IssuedTicket issuedTicket = IssuedTicket.builder()
                        .booking(booking)
                        .user(user)
                        .qrCode("QR-" + UUID.randomUUID())
                        .isUsed(false)
                        .build();
                issuedTicketRepository.save(issuedTicket);
            }

            return saved;
        } catch (DataIntegrityViolationException exception) {
            throw new PaymentException(ErrorCode.PAYMENT_ALREADY_EXISTS, exception);
        }
    }

    @Transactional
    public RefundResult refundPayment(Long userId, Long paymentId) {
        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new PaymentException(ErrorCode.PAYMENT_NOT_FOUND));

        if (payment.getUser() == null || !userId.equals(payment.getUser().getId())) {
            throw new AuthException(ErrorCode.FORBIDDEN);
        }
        if (!"SUCCESS".equalsIgnoreCase(payment.getStatus())) {
            if ("REFUNDED".equalsIgnoreCase(payment.getStatus())) {
                throw new PaymentException(ErrorCode.PAYMENT_ALREADY_REFUNDED);
            }
            throw new PaymentException(ErrorCode.ONLY_SUCCESSFUL_PAYMENTS_CAN_BE_REFUNDED);
        }

        Booking paymentBooking = payment.getBooking();
        if (paymentBooking == null || paymentBooking.getId() == null) {
            throw new PaymentException(ErrorCode.PAYMENT_BOOKING_MISSING);
        }

        Booking booking = bookingRepository.findByIdForUpdate(paymentBooking.getId())
                .orElseThrow(() -> new BookingException(ErrorCode.BOOKING_NOT_FOUND));
        if (!"PAID".equalsIgnoreCase(booking.getStatus())) {
            throw new BookingException(ErrorCode.ONLY_PAID_BOOKINGS_CAN_BE_REFUNDED);
        }

        RefundPolicy refundPolicy = resolveRefundPolicy(booking);

        Ticket bookingTicket = booking.getTicket();
        if (bookingTicket == null || bookingTicket.getId() == null) {
            throw new BookingException(ErrorCode.BOOKING_TICKET_MISSING);
        }

        Ticket ticket = ticketRepository.findByIdForUpdate(bookingTicket.getId())
                .orElseThrow(() -> new TicketException(ErrorCode.TICKET_NOT_FOUND));

        payment.setStatus("REFUNDED");
        paymentRepository.save(payment);

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        int currentAvailable = ticket.getAvailableQuantity() == null ? 0 : ticket.getAvailableQuantity();
        int totalQuantity = ticket.getTotalQuantity() == null ? Integer.MAX_VALUE : ticket.getTotalQuantity();
        int restored = Math.min(totalQuantity, currentAvailable + booking.getQuantity());
        ticket.setAvailableQuantity(restored);
        if (restored > 0) {
            ticket.setStatus("SALE_AVAILABLE");
        }
        ticketRepository.save(ticket);

        List<IssuedTicket> issuedTickets = issuedTicketRepository.findByBookingId(booking.getId());
        for (IssuedTicket issuedTicket : issuedTickets) {
            if (!Boolean.TRUE.equals(issuedTicket.getIsUsed())) {
                issuedTicket.setIsUsed(true);
                issuedTicket.setUsedAt(LocalDateTime.now());
                issuedTicketRepository.save(issuedTicket);
            }
        }

        BigDecimal refundAmount = payment.getAmount()
                .multiply(BigDecimal.valueOf(refundPolicy.refundRate()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return new RefundResult(refundAmount, refundPolicy.refundRate(), refundPolicy.label());
    }

    private RefundPolicy resolveRefundPolicy(Booking booking) {
        Ticket ticket = booking.getTicket();
        if (ticket == null || ticket.getPerformanceDate() == null) {
            throw new TicketException(ErrorCode.PERFORMANCE_DATE_MISSING);
        }

        LocalDate performanceDate = ticket.getPerformanceDate();
        long daysUntilPerformance = ChronoUnit.DAYS.between(LocalDate.now(), performanceDate);

        if (daysUntilPerformance < 0) {
            throw new PaymentException(ErrorCode.REFUND_AFTER_PERFORMANCE_NOT_ALLOWED);
        }
        if (daysUntilPerformance == 0) {
            throw new PaymentException(ErrorCode.SAME_DAY_CANCELLATION_NOT_ALLOWED);
        }
        if (daysUntilPerformance >= 7) {
            return new RefundPolicy(70, "공연 7일 전까지: 70% 환불");
        }
        if (daysUntilPerformance >= 3) {
            return new RefundPolicy(50, "공연 3~6일 전: 50% 환불");
        }
        return new RefundPolicy(30, "공연 1~2일 전: 30% 환불");
    }

    private record RefundPolicy(int refundRate, String label) {}
}
