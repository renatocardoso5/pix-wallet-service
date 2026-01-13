package org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.adapter;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.exception.NotFoundException;
import org.com.br.enterprise.pixwallet.domain.model.PixEvent;
import org.com.br.enterprise.pixwallet.domain.port.repository.PixEventRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.PixEventEntity;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository.SpringDataPixEventRepository;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.mapper.JpaDomainMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PixEventRepositoryAdapter implements PixEventRepository {

    private final SpringDataPixEventRepository jpa;
    private final JpaDomainMapper mapper;

    @Override
    public boolean existsByEventId(String eventId) {
        return jpa.existsById(eventId);
    }

    @Override
    public void saveReceivedEvent(PixEvent event) {
        PixEventEntity entity = mapper.toEntity(event);
        entity.setApplied(false);
        jpa.save(entity);
    }

    @Override
    public void markApplied(String eventId) {
        PixEventEntity entity = jpa.findById(eventId).orElseThrow(() -> new NotFoundException("Pix event not found"));
        entity.setApplied(true);
        jpa.save(entity);
    }
}
