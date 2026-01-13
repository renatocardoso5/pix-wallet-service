package org.com.br.enterprise.pixwallet.interfaces.rest;

import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.dto.command.ProcessPixWebhookCommand;
import org.com.br.enterprise.pixwallet.application.usecase.ProcessPixWebhookEventUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/pix/webhook")
public class PixWebhookController {

    private final ProcessPixWebhookEventUseCase processPixWebhookEventUseCase;

    @PostMapping
    public ResponseEntity<Void> receive(@RequestBody ProcessPixWebhookCommand payload) {
        processPixWebhookEventUseCase.execute(payload);
        return ResponseEntity.ok().build();
    }
}
