package org.com.br.enterprise.pixwallet.application.dto.command;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixEventType;

import java.time.LocalDateTime;

public record ProcessPixWebhookCommand(String endToEndId, String eventId, PixEventType eventType,
                                       LocalDateTime occurredAt) {
}
