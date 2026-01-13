package org.com.br.enterprise.pixwallet.application.service;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixEventType;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixTransferStatus;
import org.springframework.stereotype.Component;

@Component
public class PixStateMachine {

    public PixTransferStatus apply(PixTransferStatus current, PixEventType eventType) {
        if (current == PixTransferStatus.PENDING) {
            return (eventType == PixEventType.CONFIRMED)
                    ? PixTransferStatus.CONFIRMED
                    : PixTransferStatus.REJECTED;
        }
        return current;
    }

    public boolean isTerminal(PixTransferStatus status) {
        return status == PixTransferStatus.CONFIRMED || status == PixTransferStatus.REJECTED;
    }
}
