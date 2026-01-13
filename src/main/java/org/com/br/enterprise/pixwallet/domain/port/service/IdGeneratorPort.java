package org.com.br.enterprise.pixwallet.domain.port.service;

import java.util.UUID;

public interface IdGeneratorPort {
    UUID newId();
    String newEndToEndId();
}
