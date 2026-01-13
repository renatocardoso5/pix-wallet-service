package org.com.br.enterprise.pixwallet;

import org.com.br.enterprise.pixwallet.application.dto.command.DepositCommand;
import org.com.br.enterprise.pixwallet.application.dto.command.WithdrawCommand;
import org.com.br.enterprise.pixwallet.application.usecase.CreateWalletUseCase;
import org.com.br.enterprise.pixwallet.application.usecase.DepositUseCase;
import org.com.br.enterprise.pixwallet.application.usecase.WithdrawUseCase;
import org.com.br.enterprise.pixwallet.domain.model.WalletBalance;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;
import org.com.br.enterprise.pixwallet.domain.port.repository.LedgerRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletBalanceRepository;
import org.com.br.enterprise.pixwallet.domain.port.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class WithdrawConcurrencyTest {

    @Autowired
    DepositUseCase depositUseCase;

    @Autowired
    WithdrawUseCase withdrawUseCase;

    @Autowired
    WalletRepository walletRepository;

    @Autowired
    WalletBalanceRepository walletBalanceRepository;

    @Autowired
    LedgerRepository ledgerRepository;

    @Autowired
    CreateWalletUseCase createWalletUseCase;

    @Test
    void onlyOneWithdrawShouldSucceedUnderConcurrency() throws Exception {

        // Arrange: create wallet
        UUID walletId = createWalletUseCase.execute("user-test");

        // Deposit 100
        String depKey = "dep-" + UUID.randomUUID();
        depositUseCase.execute(new DepositCommand(walletId, 10000), depKey);

        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(2);

        ExecutorService pool = Executors.newFixedThreadPool(2);

        Runnable withdraw = () -> {
            try {
                start.await();
                withdrawUseCase.execute(new WithdrawCommand(walletId, 10000), UUID.randomUUID().toString());
            } catch (Exception ignored) {
            } finally {
                done.countDown();
            }
        };

        pool.submit(withdraw);
        pool.submit(withdraw);

        start.countDown();
        done.await();

        WalletBalance finalBalance = walletBalanceRepository.findByWalletId(walletId).get();
        assertThat(finalBalance.getBalance().toCents()).isEqualTo(0);

        long withdraws = ledgerRepository.countByWalletIdAndOperation(walletId, LedgerOperation.WITHDRAW);

        assertThat(withdraws).isEqualTo(1);
    }
}
