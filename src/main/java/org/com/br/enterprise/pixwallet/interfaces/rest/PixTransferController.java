package org.com.br.enterprise.pixwallet.interfaces.rest;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.command.CreatePixTransferCommand;
import org.com.br.enterprise.pixwallet.application.dto.command.DepositCommand;
import org.com.br.enterprise.pixwallet.application.dto.command.WithdrawCommand;
import org.com.br.enterprise.pixwallet.application.dto.result.BalanceResult;
import org.com.br.enterprise.pixwallet.application.dto.result.PixTransferResult;
import org.com.br.enterprise.pixwallet.application.usecase.CreatePixTransferUseCase;
import org.com.br.enterprise.pixwallet.application.usecase.DepositUseCase;
import org.com.br.enterprise.pixwallet.application.usecase.WithdrawUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/pix")
public class PixTransferController {

    private final DepositUseCase depositUseCase;
    private final WithdrawUseCase withdrawUseCase;
    private final CreatePixTransferUseCase createPixTransferUseCase;

    @PostMapping("/deposit")
    public BalanceResult deposit(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                 @RequestBody DepositCommand command) {
        return depositUseCase.execute(command, idempotencyKey);
    }

    @PostMapping("/withdraw")
    public BalanceResult withdraw(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                  @RequestBody WithdrawCommand command) {
        return withdrawUseCase.execute(command, idempotencyKey);
    }

    @PostMapping("/transfers")
    public ResponseEntity<PixTransferResult> transfer(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                                      @RequestBody CreatePixTransferCommand command) {
        PixTransferResult result = createPixTransferUseCase.execute(command, idempotencyKey);

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
}
