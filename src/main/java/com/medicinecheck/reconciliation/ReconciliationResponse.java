package com.medicinecheck.reconciliation;

import java.util.List;

public record ReconciliationResponse(
        String patientId,
        int findingCount,
        List<Finding> findings
) {
}
