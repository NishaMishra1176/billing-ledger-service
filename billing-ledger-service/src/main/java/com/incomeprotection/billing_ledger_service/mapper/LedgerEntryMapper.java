package com.incomeprotection.billing_ledger_service.mapper;

import com.incomeprotection.billing_ledger_service.dto.response.LedgerAccountResponse;
import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.entity.LedgerAccount;
import com.incomeprotection.billing_ledger_service.entity.LedgerEntry;
import org.springframework.stereotype.Component;

@Component
public class LedgerEntryMapper {

    public LedgerEntryResponse toResponse(LedgerEntry entity) {
        if (entity == null) {
            return null;
        }

        LedgerEntryResponse response = new LedgerEntryResponse(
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
        response.setJournalId(entity.getJournalId());
        response.setJournalNumber(entity.getJournalNumber());
        response.setAccountCode(entity.getAccountCode());
        response.setAccountName(entity.getAccountName());
        response.setAccountType(entity.getAccountType() != null ? entity.getAccountType().name() : null);
        response.setReferenceType(entity.getReferenceType() != null ? entity.getReferenceType().name() : null);
        return response;
    }

    public LedgerAccountResponse toAccountResponse(LedgerAccount account) {
        if (account == null) {
            return null;
        }
        return new LedgerAccountResponse(
                account.getId(),
                account.getAccountCode(),
                account.getAccountName(),
                account.getAccountType() != null ? account.getAccountType().name() : null,
                account.getNormalBalance() != null ? account.getNormalBalance().name() : null,
                account.getUserId(),
                account.getCurrency(),
                account.getBalance(),
                account.isActive(),
                account.getDescription(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
