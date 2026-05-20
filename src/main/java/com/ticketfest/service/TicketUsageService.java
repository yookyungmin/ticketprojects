package com.ticketfest.service;

import com.ticketfest.exception.ErrorCode;
import com.ticketfest.exception.TicketException;
import com.ticketfest.model.IssuedTicket;
import com.ticketfest.repository.IssuedTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TicketUsageService {

    private final IssuedTicketRepository issuedTicketRepository;

    @Transactional
    public void useTicket(String qrCode) {
        IssuedTicket issuedTicket = issuedTicketRepository.findByQrCodeForUpdate(qrCode)
                .orElseThrow(() -> new TicketException(ErrorCode.ISSUED_TICKET_NOT_FOUND));

        if (Boolean.TRUE.equals(issuedTicket.getIsUsed())) {
            throw new TicketException(ErrorCode.TICKET_ALREADY_USED);
        }

        issuedTicket.setIsUsed(true);
        issuedTicket.setUsedAt(LocalDateTime.now());
        issuedTicketRepository.save(issuedTicket);
    }
}
