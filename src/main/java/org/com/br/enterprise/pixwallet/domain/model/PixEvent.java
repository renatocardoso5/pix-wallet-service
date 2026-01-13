package org.com.br.enterprise.pixwallet.domain.model;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixEventType;

import java.time.LocalDateTime;
import java.util.Objects;

public class PixEvent {

    private final String eventId;
    private final String endToEndId;
    private final PixEventType eventType;
    private final LocalDateTime occurredAt;

    public PixEvent(String eventId, String endToEndId, PixEventType eventType, LocalDateTime occurredAt) {
        this.eventId = Objects.requireNonNull(eventId);
        this.endToEndId = Objects.requireNonNull(endToEndId);
        this.eventType = Objects.requireNonNull(eventType);
        this.occurredAt = Objects.requireNonNull(occurredAt);
    }

    public PixEventType getEventType() {
        return eventType;
    }

    public String getEndToEndId() {
        return endToEndId;
    }

    public String getEventId() {
        return eventId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
