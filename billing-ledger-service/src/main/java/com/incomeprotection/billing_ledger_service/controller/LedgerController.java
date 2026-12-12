package com.incomeprotection.billing_ledger_service.controller;

import com.incomeprotection.billing_ledger_service.dto.request.CreateJournalRequest;
import com.incomeprotection.billing_ledger_service.dto.response.*;
import com.incomeprotection.billing_ledger_service.security.UserPrincipal;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ledger")
@Tag(name = "Financial Ledger Management", description = "Endpoints for immutable double-entry ledger audits, chart of accounts, balanced journals, trial balance, and user balance queries")
@SecurityRequirement(name = "bearerAuth")
public class LedgerController {

    private static final Logger log = LoggerFactory.getLogger(LedgerController.class);

    private final LedgerService ledgerService;

    @Autowired
    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/user/{userId}")
    @Operation(
            summary = "Get financial ledger entries by User ID",
            description = "Retrieves all immutable financial ledger entries for a user ordered newest to oldest, including running balance."
    )
    public ResponseEntity<ApiResponse<List<LedgerEntryResponse>>> getLedgerByUserId(
            @PathVariable Long userId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/ledger/user/{}", userId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        List<LedgerEntryResponse> response = ledgerService.getLedgerEntriesByUserId(userId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " ledger entries", response));
    }

    @GetMapping("/user/{userId}/summary")
    @Operation(
            summary = "Get user ledger balance summary",
            description = "Retrieves the user's current balance, total credits, total debits, and statement entries."
    )
    public ResponseEntity<ApiResponse<UserLedgerSummaryResponse>> getUserLedgerSummary(
            @PathVariable Long userId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/ledger/user/{}/summary", userId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        UserLedgerSummaryResponse response = ledgerService.getUserLedgerSummary(userId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved user ledger summary", response));
    }

    @GetMapping("/{transactionId}")
    @Operation(
            summary = "Get ledger entry by Transaction ID",
            description = "Retrieves the primary financial ledger audit record linked to a specific payment transaction ID."
    )
    public ResponseEntity<ApiResponse<LedgerEntryResponse>> getLedgerByTransactionId(
            @PathVariable String transactionId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/ledger/{}", transactionId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        LedgerEntryResponse response = ledgerService.getLedgerEntryByTransactionId(transactionId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/entry/{entryId}")
    @Operation(
            summary = "Get ledger entry by Entry ID",
            description = "Retrieves a specific ledger record using its unique ledger entry ID (e.g., LED-12345678)."
    )
    public ResponseEntity<ApiResponse<LedgerEntryResponse>> getLedgerByEntryId(
            @PathVariable String entryId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/ledger/entry/{}", entryId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        LedgerEntryResponse response = ledgerService.getLedgerEntryByEntryId(entryId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/journal/transaction/{transactionId}")
    @Operation(
            summary = "Get balanced double-entry journal by Transaction ID",
            description = "Retrieves the complete double-entry journal (all DEBIT and CREDIT legs) for a transaction."
    )
    public ResponseEntity<ApiResponse<JournalEntryResponse>> getJournalByTransactionId(
            @PathVariable String transactionId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/ledger/journal/transaction/{}", transactionId);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        JournalEntryResponse response = ledgerService.getJournalByTransactionId(transactionId, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved double-entry journal", response));
    }

    @GetMapping("/journals/{journalNumber}")
    @Operation(
            summary = "Get balanced double-entry journal by Journal Number",
            description = "Retrieves a double-entry journal and all its DEBIT/CREDIT legs by journal number (e.g., JRN-...)."
    )
    public ResponseEntity<ApiResponse<JournalEntryResponse>> getJournalByNumber(
            @PathVariable String journalNumber,
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {

        log.info("REST GET /api/v1/ledger/journals/{}", journalNumber);
        Long authUserId = userPrincipal != null ? userPrincipal.getId() : null;
        boolean isAdmin = userPrincipal != null && userPrincipal.isAdmin();

        JournalEntryResponse response = ledgerService.getJournalByNumber(journalNumber, authUserId, isAdmin);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved double-entry journal", response));
    }

    @PostMapping("/journals")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ADMIN')")
    @Operation(
            summary = "Admin: Post a balanced double-entry journal",
            description = "Posts a multi-leg double-entry journal entry. Enforces SUM(DEBIT) == SUM(CREDIT) and updates account balances atomically."
    )
    public ResponseEntity<ApiResponse<JournalEntryResponse>> postJournal(
            @Valid @RequestBody CreateJournalRequest request) {

        log.info("REST POST /api/v1/ledger/journals - {}", request.getDescription());
        JournalEntryResponse response = ledgerService.postJournal(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Double-entry journal posted successfully", response));
    }

    @GetMapping("/journals")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ADMIN')")
    @Operation(
            summary = "Admin: View all double-entry journals",
            description = "Lists all double-entry journal headers and their debit/credit legs."
    )
    public ResponseEntity<ApiResponse<List<JournalEntryResponse>>> getAllJournals() {
        log.info("REST GET /api/v1/ledger/journals (Admin)");
        List<JournalEntryResponse> response = ledgerService.getAllJournals();
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " journals", response));
    }

    @GetMapping("/accounts")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ADMIN')")
    @Operation(
            summary = "Admin: View Chart of Accounts",
            description = "Lists all system and policyholder ledger accounts with their current balances."
    )
    public ResponseEntity<ApiResponse<List<LedgerAccountResponse>>> getAllAccounts() {
        log.info("REST GET /api/v1/ledger/accounts (Admin)");
        List<LedgerAccountResponse> response = ledgerService.getAllAccounts();
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " ledger accounts", response));
    }

    @GetMapping("/accounts/{accountCode}/statement")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ADMIN')")
    @Operation(
            summary = "Admin: View account statement",
            description = "Retrieves all debit and credit postings for a specific ledger account code."
    )
    public ResponseEntity<ApiResponse<List<LedgerEntryResponse>>> getAccountStatement(
            @PathVariable String accountCode) {
        log.info("REST GET /api/v1/ledger/accounts/{}/statement (Admin)", accountCode);
        List<LedgerEntryResponse> response = ledgerService.getAccountStatement(accountCode);
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " entries for account " + accountCode, response));
    }

    @GetMapping("/trial-balance")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ADMIN')")
    @Operation(
            summary = "Admin: Generate Double-Entry Trial Balance",
            description = "Computes total debits, total credits, and net balances across all accounts to verify accounting integrity (Total Debits == Total Credits)."
    )
    public ResponseEntity<ApiResponse<TrialBalanceResponse>> getTrialBalance() {
        log.info("REST GET /api/v1/ledger/trial-balance (Admin)");
        TrialBalanceResponse response = ledgerService.getTrialBalance();
        return ResponseEntity.ok(ApiResponse.ok("Trial balance generated successfully", response));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ADMIN')")
    @Operation(
            summary = "Admin: View all financial ledger records",
            description = "Admin-only endpoint to inspect all platform financial ledger entries for auditing and reconciliation."
    )
    public ResponseEntity<ApiResponse<List<LedgerEntryResponse>>> getAllLedgerEntries() {
        log.info("REST GET /api/v1/ledger/all (Admin)");
        List<LedgerEntryResponse> response = ledgerService.getAllLedgerEntries();
        return ResponseEntity.ok(ApiResponse.ok("Retrieved " + response.size() + " total ledger entries", response));
    }
}
