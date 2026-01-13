package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Table(name = "pix_events")
public class PixEventEntity {

    @Id
    @Column(name = "event_id")
    private String eventId;

    @Column(name = "end_to_end_id")
    private String endToEndId;

    @Column(name = "event_type")
    private String eventType;

    @Column(name = "occurred_at")
    private LocalDateTime occurredAt;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    private Boolean applied;
}
