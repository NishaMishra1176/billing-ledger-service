package com.incomeprotection.billing_ledger_service.controller;

import com.incomeprotection.billing_ledger_service.dto.response.ApiResponse;
import com.incomeprotection.billing_ledger_service.dto.response.LedgerEntryResponse;
import com.incomeprotection.billing_ledger_service.security.UserPrincipal;
import com.incomeprotection.billing_ledger_service.service.LedgerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ledger")
@Tag(name = "Financial Ledger Management", description = "Endpoints for immutable double-entry ledger audits, credit/debit transaction logs, and user balance queries")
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

    @GetMapping("/{transactionId}")
    @Operation(
            summary = "Get ledger entry by Transaction ID",
            description = "Retrieves the financial ledger audit record linked to a specific payment transaction ID."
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
