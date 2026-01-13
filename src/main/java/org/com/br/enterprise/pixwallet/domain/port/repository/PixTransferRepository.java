package org.com.br.enterprise.pixwallet.domain.port.repository;

import org.com.br.enterprise.pixwallet.domain.model.PixTransfer;

import java.util.Optional;

public interface PixTransferRepository {
    Optional<PixTransfer> findByEndToEndId(String endToEndId);
    void save(PixTransfer transfer);
}
