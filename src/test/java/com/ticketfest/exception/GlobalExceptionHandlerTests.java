package com.ticketfest.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTests {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBusinessExceptionBuildsStandardResponse() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/payments/1/refund");

        ResponseEntity<ApiErrorResponse> response = handler.handleBusinessException(
                new PaymentException(ErrorCode.SAME_DAY_CANCELLATION_NOT_ALLOWED),
                request
        );

        assertEquals(400, response.getStatusCode().value());
        assertEquals("PAYMENT_007", response.getBody().code());
        assertEquals("공연 당일은 취소 및 환불이 불가합니다.", response.getBody().message());
        assertEquals("/api/payments/1/refund", response.getBody().path());
    }
}
