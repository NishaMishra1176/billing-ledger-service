package com.incomeprotection.billing_ledger_service.repository;

import com.incomeprotection.billing_ledger_service.entity.AccountType;
import com.incomeprotection.billing_ledger_service.entity.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, Long> {

    Optional<LedgerAccount> findByAccountCode(String accountCode);

    boolean existsByAccountCode(String accountCode);

    List<LedgerAccount> findAllByOrderByAccountCodeAsc();

    List<LedgerAccount> findByAccountTypeOrderByAccountCodeAsc(AccountType accountType);

    Optional<LedgerAccount> findByUserId(Long userId);
}
