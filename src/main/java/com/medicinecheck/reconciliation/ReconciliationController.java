package com.medicinecheck.reconciliation;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ReconciliationController {
    private final ReconciliationService reconciliationService;

    public ReconciliationController(ReconciliationService reconciliationService) {
        this.reconciliationService = reconciliationService;
    }

    @Operation(summary = "Reconcile a multi-prescriber active medication regimen")
    @PostMapping("/reconciliations")
    public ReconciliationResponse reconcile(@Valid @RequestBody ReconciliationRequest request) {
        List<Finding> findings = reconciliationService.reconcile(request.medications());
        return new ReconciliationResponse(request.patientId(), findings.size(), findings);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
