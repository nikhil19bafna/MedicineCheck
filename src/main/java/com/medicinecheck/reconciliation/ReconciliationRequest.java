package com.medicinecheck.reconciliation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ReconciliationRequest(
        @NotBlank String patientId,
        @NotEmpty List<@Valid MedicationRequest> medications
) {
}
