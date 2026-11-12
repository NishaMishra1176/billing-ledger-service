package com.incomeprotection.billing_ledger_service.mapper;

import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import org.springframework.stereotype.Component;

@Component
public class LedgerEntryMapper {

    public LedgerEntryResponse toResponse(LedgerEntry entity) {
        if (entity == null) {
            return null;
        }

        return new LedgerEntryResponse(
                entity.getId(),
                entity.getEntryId(),
                entity.getTransactionId(),
                entity.getPaymentId(),
                entity.getSubscriptionId(),
                entity.getUserId(),
                entity.getEntryType() != null ? entity.getEntryType().name() : null,
                entity.getAmount(),
                entity.getCurrency(),
                entity.getBalanceAfter(),
                entity.getStatus() != null ? entity.getStatus().name() : null,
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }
}
