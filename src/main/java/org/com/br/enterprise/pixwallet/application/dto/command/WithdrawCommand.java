package org.com.br.enterprise.pixwallet.application.dto.command;

import java.util.UUID;

public record WithdrawCommand(UUID walletId, long amountCents) {
}
