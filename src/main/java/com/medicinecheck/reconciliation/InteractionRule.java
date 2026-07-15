package com.medicinecheck.reconciliation;

import java.util.Set;

record InteractionRule(Set<String> ingredients, Severity severity, String summary, String recommendation, String evidence) {
}
