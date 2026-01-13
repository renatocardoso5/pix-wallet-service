package org.com.br.enterprise.pixwallet.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.com.br.enterprise.pixwallet.application.exception.ConflictException;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.IdempotencyEntity;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.repository.SpringDataIdempotencyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final SpringDataIdempotencyRepository jpa;
    private final ObjectMapper objectMapper;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public <T> Optional<T> tryStart(String scope, String key, Object request, Class<T> responseType) {
        try {
            IdempotencyEntity e = new IdempotencyEntity();
            e.setId(UUID.randomUUID());
            e.setScope(scope);
            e.setKey(key);
            e.setStatus("IN_PROGRESS");
            e.setCreatedAt(LocalDateTime.now());
            e.setUpdatedAt(LocalDateTime.now());
            jpa.save(e);
            return Optional.empty();
        } catch (DataIntegrityViolationException ex) {
            var existing = jpa.findByScopeAndKey(scope, key).orElseThrow();
            if ("COMPLETED".equals(existing.getStatus())) {
                return Optional.of(read(existing.getResponseBody(), responseType));
            }
            throw new ConflictException("Request already in progress");
        }
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void complete(String scope, String key, Object response) {
        var e = jpa.findByScopeAndKey(scope, key).orElseThrow();
        e.setStatus("COMPLETED");
        e.setResponseBody(write(response));
        e.setUpdatedAt(LocalDateTime.now());
        jpa.save(e);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void fail(String scope, String key) {
        var e = jpa.findByScopeAndKey(scope, key).orElseThrow();
        e.setStatus("FAILED");
        e.setUpdatedAt(LocalDateTime.now());
        jpa.save(e);
    }

    private String write(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize idempotency payload", e);
        }
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize idempotency payload", e);
        }
    }
}
