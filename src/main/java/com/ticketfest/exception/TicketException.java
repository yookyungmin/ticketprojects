package com.ticketfest.exception;

public class TicketException extends BusinessException {
    public TicketException(ErrorCode errorCode) {
        super(errorCode);
    }
}
