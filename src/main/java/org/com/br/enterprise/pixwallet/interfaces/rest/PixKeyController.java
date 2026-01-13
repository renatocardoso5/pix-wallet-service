package org.com.br.enterprise.pixwallet.interfaces.rest;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.usecase.RegisterPixKeyUseCase;
import org.com.br.enterprise.pixwallet.interfaces.rest.dto.RegisterPixKeyRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/pix-keys")
public class PixKeyController {

    private final RegisterPixKeyUseCase registerPixKeyUseCase;

    @PostMapping
    public ResponseEntity<Void> register(@RequestBody RegisterPixKeyRequest request) {
        registerPixKeyUseCase.execute(
                request.walletId(),
                request.type(),
                request.key()
        );
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}