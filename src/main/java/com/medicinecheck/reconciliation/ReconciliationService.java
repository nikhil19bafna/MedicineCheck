package com.medicinecheck.reconciliation;

import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReconciliationService {
    private final SeedDrugKnowledgeBase knowledgeBase;

    public ReconciliationService(SeedDrugKnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    public List<Finding> reconcile(List<MedicationRequest> medications) {
        List<Finding> findings = new ArrayList<>();
        findings.addAll(findInteractions(medications));
        findings.addAll(findDuplicateTherapy(medications));
        findings.addAll(findTimingConflicts(medications));
        findings.addAll(findAdherenceGaps(medications));
        findings.sort(Comparator.comparing(Finding::severity).reversed());
        return List.copyOf(findings);
    }

    private List<Finding> findInteractions(List<MedicationRequest> medications) {
        Map<String, MedicationRequest> byIngredient = medications.stream()
                .collect(Collectors.toMap(medication -> key(medication.activeIngredient()), Function.identity(), (first, ignored) -> first));
        return knowledgeBase.interactionRules().stream()
                .filter(rule -> byIngredient.keySet().containsAll(rule.ingredients()))
                .map(rule -> new Finding(FindingType.INTERACTION, rule.severity(),
                        rule.ingredients().stream().sorted().map(byIngredient::get).map(MedicationRequest::name).toList(),
                        rule.summary(), rule.recommendation(), rule.evidence()))
                .toList();
    }

    private List<Finding> findDuplicateTherapy(List<MedicationRequest> medications) {
        List<Finding> findings = new ArrayList<>();
        for (int i = 0; i < medications.size(); i++) {
            for (int j = i + 1; j < medications.size(); j++) {
                MedicationRequest left = medications.get(i);
                MedicationRequest right = medications.get(j);
                boolean sameIngredient = key(left.activeIngredient()).equals(key(right.activeIngredient()));
                boolean sameClassAcrossPrescribers = key(left.therapeuticClass()).equals(key(right.therapeuticClass()))
                        && !key(left.prescriber()).equals(key(right.prescriber()));
                if (sameIngredient || sameClassAcrossPrescribers) {
                    findings.add(new Finding(FindingType.DUPLICATE_THERAPY, sameIngredient ? Severity.HIGH : Severity.MODERATE,
                            List.of(left.name(), right.name()),
                            "Possible duplicate therapy across the active medication list.",
                            "Ask the prescribers or pharmacist to confirm whether both therapies should remain active.",
                            "Detected matching active ingredient or therapeutic class, with cross-prescriber duplicates prioritized."));
                }
            }
        }
        return findings;
    }

    private List<Finding> findTimingConflicts(List<MedicationRequest> medications) {
        Map<String, MedicationRequest> byIngredient = medications.stream()
                .collect(Collectors.toMap(medication -> key(medication.activeIngredient()), Function.identity(), (first, ignored) -> first));
        List<Finding> findings = new ArrayList<>();
        for (SeparationRule rule : knowledgeBase.separationRules()) {
            MedicationRequest anchor = byIngredient.get(rule.anchorIngredient());
            if (anchor == null) continue;
            for (String blockedIngredient : rule.blockedIngredients()) {
                MedicationRequest blocked = byIngredient.get(blockedIngredient);
                if (blocked != null && hasCloseSchedule(anchor, blocked, rule.minimumMinutes())) {
                    findings.add(new Finding(FindingType.TIMING_CONFLICT, Severity.MODERATE, List.of(anchor.name(), blocked.name()),
                            rule.summary(), "Move doses at least " + rule.minimumMinutes() + " minutes apart unless the prescriber gave different instructions.",
                            "Detected scheduled administration times closer than the configured separation window."));
                }
            }
        }
        return findings;
    }

    private List<Finding> findAdherenceGaps(List<MedicationRequest> medications) {
        return medications.stream()
                .filter(medication -> medication.lastFilledDaysAgo() != null && medication.daysSupply() != null)
                .filter(medication -> medication.lastFilledDaysAgo() > medication.daysSupply() + 3)
                .map(medication -> new Finding(FindingType.ADHERENCE_GAP, Severity.MODERATE, List.of(medication.name()),
                        "Refill history suggests the patient may have run out of medication.",
                        "Confirm whether the medication was stopped, filled elsewhere, or missed; update the active list accordingly.",
                        "Last fill age exceeds days supply plus a three-day grace period."))
                .toList();
    }

    private boolean hasCloseSchedule(MedicationRequest left, MedicationRequest right, int minimumMinutes) {
        return left.scheduledTimes().stream().anyMatch(leftTime -> right.scheduledTimes().stream()
                .anyMatch(rightTime -> Math.abs(LocalTime.parse(leftTime).toSecondOfDay() / 60 - LocalTime.parse(rightTime).toSecondOfDay() / 60) < minimumMinutes));
    }

    private String key(String value) {
        return value.toLowerCase().trim().replaceAll("\\s+", " ");
    }
}
