package org.com.br.enterprise.pixwallet.application.dto.result;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixTransferStatus;

public record PixTransferResult(String endToEndId, PixTransferStatus status) {
}
