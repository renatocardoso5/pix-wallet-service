package org.com.br.enterprise.pixwallet;

import org.com.br.enterprise.pixwallet.application.service.PixStateMachine;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixEventType;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixTransferStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PixStateMachineTest {

    PixStateMachine stateMachine = new PixStateMachine();

    @Test
    void pending_to_confirmed_is_allowed() {
        PixTransferStatus next = stateMachine.apply(PixTransferStatus.PENDING, PixEventType.CONFIRMED);
        assertThat(next).isEqualTo(PixTransferStatus.CONFIRMED);
    }

    @Test
    void pending_to_rejected_is_allowed() {
        PixTransferStatus next = stateMachine.apply(PixTransferStatus.PENDING, PixEventType.REJECTED);
        assertThat(next).isEqualTo(PixTransferStatus.REJECTED);
    }

    @Test
    void confirmed_cannot_change_state() {
        PixTransferStatus next = stateMachine.apply(PixTransferStatus.CONFIRMED, PixEventType.REJECTED);
        assertThat(next).isEqualTo(PixTransferStatus.CONFIRMED);
    }
}

