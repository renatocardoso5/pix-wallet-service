package org.com.br.enterprise.pixwallet.interfaces.rest;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.result.BalanceResult;
import org.com.br.enterprise.pixwallet.application.usecase.CreateWalletUseCase;
import org.com.br.enterprise.pixwallet.application.usecase.GetBalanceUseCase;
import org.com.br.enterprise.pixwallet.application.usecase.GetHistoricalBalanceUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/wallets")
public class WalletController {

    private final CreateWalletUseCase createWalletUseCase;
    private final GetBalanceUseCase getBalanceUseCase;
    private final GetHistoricalBalanceUseCase getHistoricalBalanceUseCase;

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestHeader("X-User-Id") String userId) {
        UUID walletId = createWalletUseCase.execute(userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("walletId", walletId));
    }

    @GetMapping("/{walletId}/balance")
    public BalanceResult getBalance(@PathVariable UUID walletId) {
        return getBalanceUseCase.execute(walletId);
    }

    @GetMapping("/{walletId}/balance/historical")
    public BalanceResult getHistoricalBalance(@PathVariable UUID walletId) {
        return getHistoricalBalanceUseCase.execute(walletId);
    }
}
