package com.medicinecheck.reconciliation;

import java.util.List;

public record Finding(
        FindingType type,
        Severity severity,
        List<String> medications,
        String summary,
        String recommendation,
        String evidence
) {
}
