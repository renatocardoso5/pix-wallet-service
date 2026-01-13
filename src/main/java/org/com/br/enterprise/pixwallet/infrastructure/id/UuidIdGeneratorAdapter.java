package org.com.br.enterprise.pixwallet.infrastructure.id;

import org.com.br.enterprise.pixwallet.domain.port.service.IdGeneratorPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UuidIdGeneratorAdapter implements IdGeneratorPort {

    @Override
    public UUID newId() {
        return UUID.randomUUID();
    }

    @Override
    public String newEndToEndId() {
        return "E2E-" + UUID.randomUUID();
    }
}