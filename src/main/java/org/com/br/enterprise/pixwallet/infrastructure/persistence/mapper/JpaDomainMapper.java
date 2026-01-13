package org.com.br.enterprise.pixwallet.infrastructure.persistence.mapper;

import org.com.br.enterprise.pixwallet.domain.model.*;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerDirection;
import org.com.br.enterprise.pixwallet.domain.model.enums.LedgerOperation;
import org.com.br.enterprise.pixwallet.domain.model.enums.PixTransferStatus;
import org.com.br.enterprise.pixwallet.infrastructure.persistence.jpa.entity.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class JpaDomainMapper {

    public Wallet toDomain(WalletEntity e) {
        return new Wallet(e.getId(), e.getUserId(), e.getCreatedAt());
    }

    public WalletBalance toDomain(WalletBalanceEntity e) {
        return new WalletBalance(e.getWalletId(), Money.ofCents(e.getBalanceCents()));
    }

    public WalletBalanceEntity toEntity(WalletBalance d) {
        WalletBalanceEntity e = new WalletBalanceEntity();
        e.setWalletId(d.getWalletId());
        e.setBalanceCents(d.getBalance().toCents());
        e.setUpdatedAt(LocalDateTime.now());
        return e;
    }

    public LedgerEntryEntity toEntity(LedgerEntry d) {
        LedgerEntryEntity e = new LedgerEntryEntity();
        e.setId(d.id());
        e.setWalletId(d.walletId());
        e.setDirection(d.direction().name());
        e.setAmountCents(d.amount().toCents());
        e.setOperation(d.operation().name());
        e.setExternalRef(d.externalRef());
        e.setOccurredAt(d.occurredAt());
        e.setCreatedAt(LocalDateTime.now());
        return e;
    }

    public PixTransfer toDomain(PixTransferEntity e) {
        return new PixTransfer(
                e.getEndToEndId(),
                e.getFromWalletId(),
                e.getToWalletId(),
                e.getToPixKey(),
                Money.ofCents(e.getAmountCents()),
                PixTransferStatus.valueOf(e.getStatus()),
                e.getCreatedAt()
        );
    }

    public PixTransferEntity toEntity(PixTransfer d) {
        PixTransferEntity e = new PixTransferEntity();
        e.setEndToEndId(d.getEndToEndId());
        e.setFromWalletId(d.getFromWalletId());
        e.setToWalletId(d.getToWalletId());
        e.setToPixKey(d.getToPixKey());
        e.setAmountCents(d.getAmount().toCents());
        e.setStatus(d.getStatus().name());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(LocalDateTime.now());
        return e;
    }

    public PixEventEntity toEntity(PixEvent d) {
        PixEventEntity e = new PixEventEntity();
        e.setEventId(d.getEventId());
        e.setEndToEndId(d.getEndToEndId());
        e.setEventType(d.getEventType().name());
        e.setOccurredAt(d.getOccurredAt());
        e.setReceivedAt(LocalDateTime.now());
        e.setApplied(false);
        return e;
    }

    public PixKey toDomain(PixKeyEntity e) {
        return new PixKey(
                e.getId(),
                e.getWalletId(),
                e.getType(),
                e.getKey(),
                e.getCreatedAt()
        );
    }

    public PixKeyEntity toEntity(PixKey d) {
        PixKeyEntity e = new PixKeyEntity();
        e.setId(d.getId());
        e.setWalletId(d.getWalletId());
        e.setType(d.getType());
        e.setKey(d.getKey());
        e.setCreatedAt(d.getCreatedAt());
        return e;
    }

    public WalletEntity toEntity(Wallet d) {
        WalletEntity e = new WalletEntity();
        e.setId(d.getId());
        e.setUserId(d.getUserId());
        e.setCreatedAt(d.getCreatedAt());
        return e;
    }

    public LedgerEntry toDomain(LedgerEntryEntity e) {
        return new LedgerEntry(
                e.getId(),
                e.getWalletId(),
                LedgerDirection.valueOf(e.getDirection()),
                Money.ofCents(e.getAmountCents()),
                LedgerOperation.valueOf(e.getOperation()),
                e.getExternalRef(),
                e.getOccurredAt()
        );
    }
}
