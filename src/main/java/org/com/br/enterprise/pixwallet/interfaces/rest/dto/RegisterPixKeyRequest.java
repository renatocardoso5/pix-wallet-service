package org.com.br.enterprise.pixwallet.interfaces.rest.dto;

import org.com.br.enterprise.pixwallet.domain.model.enums.PixKeyType;

import java.util.UUID;

public record RegisterPixKeyRequest(UUID walletId, PixKeyType type, String key) {}
