package org.com.br.enterprise.pixwallet.application.usecase;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.domain.model.Money;
import org.com.br.enterprise.pixwallet.domain.model.Wallet;
import org.com.br.enterprise.pixwallet.domain.model.WalletBalance;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletBalanceRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletRepository;
import org.com.br.enterprise.pixwallet.domain.port.service.ClockPort;
import org.com.br.enterprise.pixwallet.domain.port.service.IdGeneratorPort;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateWalletUseCase {

    private final WalletRepository walletRepository;
    private final WalletBalanceRepository walletBalanceRepository;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;

    @Transactional
    public UUID execute(String userId) {

        UUID walletId = idGenerator.newId();

        Wallet wallet = new Wallet(walletId, userId, clock.now());
        walletRepository.save(wallet);

        WalletBalance balance = new WalletBalance(walletId, Money.ofCents(0));
        walletBalanceRepository.save(balance);

        return walletId;
    }
}
