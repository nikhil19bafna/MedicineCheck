package com.medicinecheck.reconciliation;

import java.util.Set;

record SeparationRule(String anchorIngredient, Set<String> blockedIngredients, int minimumMinutes, String summary) {
}
