package org.com.br.enterprise.pixwallet.application.dto.command;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;

import java.util.UUID;

public record CreatePixTransferCommand(UUID fromWalletId, PixKeyType toPixKeyType,
                                       String toPixKey, long amountCents) {
}
