package org.com.br.enterprise.pixwallet.domain.port.repository;

import org.com.br.enterprise.pixwallet.domain.model.PixKey;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;

import java.util.Optional;

public interface PixKeyRepository {
    void save(PixKey pixKey);
    Optional<PixKey> findByTypeAndKey(PixKeyType type, String key);
}
