package com.ticketfest.exception;

public class BookingException extends BusinessException {
    public BookingException(ErrorCode errorCode) {
        super(errorCode);
    }
}
