package org.com.br.enterprise.pixwallet.application.dto.command;

import java.util.UUID;

public record DepositCommand(UUID walletId, long amountCents) {
}
