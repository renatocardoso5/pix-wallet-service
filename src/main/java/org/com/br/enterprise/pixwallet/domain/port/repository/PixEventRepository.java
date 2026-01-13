package org.com.br.enterprise.pixwallet.domain.port.repository;

import org.com.br.enterprise.pixwallet.domain.model.PixEvent;

public interface PixEventRepository {
    boolean existsByEventId(String eventId);
    void saveReceivedEvent(PixEvent event);
    void markApplied(String eventId);
}
