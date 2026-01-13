package org.com.br.enterprise.pixwallet.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.exception.ConflictException;
import org.com.br.enterprise.pixwallet.application.exception.NotFoundException;
import org.com.br.enterprise.pixwallet.domain.model.PixKey;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;
import org.com.br.enterprise.pixwallet.domain.port.repository.PixKeyRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletRepository;
import org.com.br.enterprise.pixwallet.domain.port.service.ClockPort;
import org.com.br.enterprise.pixwallet.domain.port.service.IdGeneratorPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegisterPixKeyUseCase {

    private final WalletRepository walletRepository;
    private final PixKeyRepository pixKeyRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;

    @Transactional
    public void execute(UUID walletId, PixKeyType type, String key) {

        walletRepository.findById(walletId).orElseThrow(() -> new NotFoundException("Wallet not found"));

        pixKeyRepository.findByTypeAndKey(type, key)
                .ifPresent(k -> {throw new ConflictException("Pix key already registered");});

        PixKey pixKey = new PixKey(idGenerator.newId(), walletId, type, key, clock.now());

        pixKeyRepository.save(pixKey);
    }
}
