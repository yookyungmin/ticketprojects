package com.ticketfest.service;

import com.ticketfest.exception.AuthException;
import com.ticketfest.exception.BookingException;
import com.ticketfest.exception.ErrorCode;
import com.ticketfest.exception.TicketException;
import com.ticketfest.model.Booking;
import com.ticketfest.model.Ticket;
import com.ticketfest.model.User;
import com.ticketfest.repository.BookingRepository;
import com.ticketfest.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final UserService userService;

    @Transactional
    public Booking createBooking(Long userId, Long ticketId, int quantity) {
        User user = userService.getUserById(userId);
        if (user == null) {
            throw new AuthException(ErrorCode.UNAUTHORIZED);
        }

        Ticket ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketException(ErrorCode.TICKET_NOT_FOUND));

        if (!"SALE_AVAILABLE".equalsIgnoreCase(ticket.getStatus())) {
            throw new TicketException(ErrorCode.TICKET_NOT_FOR_SALE);
        }

        Integer availableQuantity = ticket.getAvailableQuantity();
        if (availableQuantity == null || availableQuantity < quantity) {
            throw new TicketException(ErrorCode.INSUFFICIENT_TICKET_QUANTITY);
        }

        BigDecimal unitPrice = ticket.getTicketType() == null || ticket.getTicketType().getPrice() == null
                ? BigDecimal.ZERO
                : ticket.getTicketType().getPrice();
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));

        Booking booking = Booking.builder()
                .user(user)
                .ticket(ticket)
                .quantity(quantity)
                .totalPrice(totalPrice)
                .status("PENDING")
                .bookingNumber(generateBookingNumber())
                .build();

        int remaining = availableQuantity - quantity;
        ticket.setAvailableQuantity(remaining);
        if (remaining <= 0) {
            ticket.setStatus("SOLD_OUT");
        }

        ticketRepository.save(ticket);
        return bookingRepository.save(booking);
    }

    @Transactional
    public void cancelBooking(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new BookingException(ErrorCode.BOOKING_NOT_FOUND));

        if (booking.getUser() == null || !userId.equals(booking.getUser().getId())) {
            throw new AuthException(ErrorCode.FORBIDDEN);
        }
        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new BookingException(ErrorCode.BOOKING_ALREADY_CANCELLED);
        }
        if ("PAID".equalsIgnoreCase(booking.getStatus())) {
            throw new BookingException(ErrorCode.PAID_BOOKING_MUST_BE_REFUNDED);
        }
        if (!"PENDING".equalsIgnoreCase(booking.getStatus())) {
            throw new BookingException(ErrorCode.ONLY_PENDING_BOOKINGS_CAN_BE_CANCELLED);
        }

        Ticket bookingTicket = booking.getTicket();
        if (bookingTicket == null || bookingTicket.getId() == null) {
            throw new BookingException(ErrorCode.BOOKING_TICKET_MISSING);
        }

        Ticket ticket = ticketRepository.findByIdForUpdate(bookingTicket.getId())
                .orElseThrow(() -> new TicketException(ErrorCode.TICKET_NOT_FOUND));

        booking.setStatus("CANCELLED");

        int currentAvailable = ticket.getAvailableQuantity() == null ? 0 : ticket.getAvailableQuantity();
        int totalQuantity = ticket.getTotalQuantity() == null ? Integer.MAX_VALUE : ticket.getTotalQuantity();
        int restored = Math.min(totalQuantity, currentAvailable + booking.getQuantity());
        ticket.setAvailableQuantity(restored);
        if (restored > 0) {
            ticket.setStatus("SALE_AVAILABLE");
        }

        ticketRepository.save(ticket);
        bookingRepository.save(booking);
    }

    private String generateBookingNumber() {
        String candidate;
        do {
            candidate = "BK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        } while (bookingRepository.existsByBookingNumber(candidate));
        return candidate;
    }
}
