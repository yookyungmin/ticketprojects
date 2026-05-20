package com.ticketfest.service;

import com.ticketfest.exception.BookingException;
import com.ticketfest.exception.ErrorCode;
import com.ticketfest.exception.PaymentException;
import com.ticketfest.exception.TicketException;
import com.ticketfest.model.Booking;
import com.ticketfest.model.IssuedTicket;
import com.ticketfest.model.Payment;
import com.ticketfest.model.Ticket;
import com.ticketfest.model.TicketType;
import com.ticketfest.model.User;
import com.ticketfest.repository.BookingRepository;
import com.ticketfest.repository.IssuedTicketRepository;
import com.ticketfest.repository.PaymentRepository;
import com.ticketfest.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConcurrencyGuardServiceTests {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private BookingService bookingService;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private IssuedTicketRepository issuedTicketRepository;

    @InjectMocks
    private PaymentService paymentService;

    @InjectMocks
    private TicketUsageService ticketUsageService;

    @Test
    void createBookingDecrementsAvailableQuantity() {
        User user = User.builder().id(1L).build();
        TicketType ticketType = TicketType.builder().price(BigDecimal.valueOf(10000)).build();
        Ticket ticket = Ticket.builder()
                .id(10L)
                .ticketType(ticketType)
                .performanceDate(LocalDate.now())
                .totalQuantity(10)
                .availableQuantity(5)
                .status("SALE_AVAILABLE")
                .build();
        Booking savedBooking = Booking.builder().id(100L).build();

        when(userService.getUserById(1L)).thenReturn(user);
        when(ticketRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(ticket));
        when(bookingRepository.existsByBookingNumber(any())).thenReturn(false);
        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        Booking result = bookingService.createBooking(1L, 10L, 2);

        assertEquals(savedBooking, result);
        assertEquals(3, ticket.getAvailableQuantity());
        verify(ticketRepository).save(ticket);
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void cancelBookingRejectsPaidBooking() {
        User user = User.builder().id(1L).build();
        Booking booking = Booking.builder().id(10L).user(user).status("PAID").build();

        when(bookingRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(booking));

        BookingException exception = assertThrows(
                BookingException.class,
                () -> bookingService.cancelBooking(1L, 10L)
        );

        assertEquals(ErrorCode.PAID_BOOKING_MUST_BE_REFUNDED, exception.getErrorCode());
        verify(ticketRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void createPaymentRequiresPendingBooking() {
        User user = User.builder().id(1L).build();
        Booking booking = Booking.builder().id(20L).user(user).status("CANCELLED").build();

        when(userService.getUserById(1L)).thenReturn(user);
        when(bookingRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(booking));

        BookingException exception = assertThrows(
                BookingException.class,
                () -> paymentService.createPayment(1L, 20L, "CARD")
        );

        assertEquals(ErrorCode.ONLY_PENDING_BOOKINGS_CAN_BE_PAID, exception.getErrorCode());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void useTicketRejectsAlreadyUsedTicket() {
        IssuedTicket issuedTicket = IssuedTicket.builder()
                .id(30L)
                .qrCode("QR-USED")
                .isUsed(true)
                .build();

        when(issuedTicketRepository.findByQrCodeForUpdate("QR-USED")).thenReturn(Optional.of(issuedTicket));

        TicketException exception = assertThrows(
                TicketException.class,
                () -> ticketUsageService.useTicket("QR-USED")
        );

        assertEquals(ErrorCode.TICKET_ALREADY_USED, exception.getErrorCode());
        verify(issuedTicketRepository, never()).save(any(IssuedTicket.class));
    }

    @Test
    void refundPaymentReturnsSeventyPercentWhenPerformanceIsAtLeastOneWeekAway() {
        User user = User.builder().id(1L).build();
        Ticket ticket = Ticket.builder()
                .id(40L)
                .performanceDate(LocalDate.now().plusDays(10))
                .totalQuantity(100)
                .availableQuantity(20)
                .status("SOLD_OUT")
                .build();
        Booking booking = Booking.builder()
                .id(50L)
                .user(user)
                .ticket(ticket)
                .quantity(2)
                .status("PAID")
                .build();
        Payment payment = Payment.builder()
                .id(60L)
                .user(user)
                .booking(booking)
                .amount(new BigDecimal("100000.00"))
                .status("SUCCESS")
                .build();

        when(paymentRepository.findByIdForUpdate(60L)).thenReturn(Optional.of(payment));
        when(bookingRepository.findByIdForUpdate(50L)).thenReturn(Optional.of(booking));
        when(ticketRepository.findByIdForUpdate(40L)).thenReturn(Optional.of(ticket));
        when(issuedTicketRepository.findByBookingId(50L)).thenReturn(java.util.List.of());

        PaymentService.RefundResult result = paymentService.refundPayment(1L, 60L);

        assertEquals(new BigDecimal("70000.00"), result.refundAmount());
        assertEquals(70, result.refundRate());
        assertTrue(result.policyLabel().contains("70%"));
        assertEquals("REFUNDED", payment.getStatus());
        assertEquals("CANCELLED", booking.getStatus());
    }

    @Test
    void refundPaymentRejectsSameDayCancellation() {
        User user = User.builder().id(1L).build();
        Ticket ticket = Ticket.builder()
                .id(41L)
                .performanceDate(LocalDate.now())
                .totalQuantity(100)
                .availableQuantity(20)
                .status("SALE_AVAILABLE")
                .build();
        Booking booking = Booking.builder()
                .id(51L)
                .user(user)
                .ticket(ticket)
                .quantity(1)
                .status("PAID")
                .build();
        Payment payment = Payment.builder()
                .id(61L)
                .user(user)
                .booking(booking)
                .amount(new BigDecimal("50000.00"))
                .status("SUCCESS")
                .build();

        when(paymentRepository.findByIdForUpdate(61L)).thenReturn(Optional.of(payment));
        when(bookingRepository.findByIdForUpdate(51L)).thenReturn(Optional.of(booking));

        PaymentException exception = assertThrows(
                PaymentException.class,
                () -> paymentService.refundPayment(1L, 61L)
        );

        assertEquals(ErrorCode.SAME_DAY_CANCELLATION_NOT_ALLOWED, exception.getErrorCode());
        verify(ticketRepository, never()).findByIdForUpdate(any());
    }
}
