package com.medicinecheck.reconciliation;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReconciliationServiceTest {
    private final ReconciliationService service = new ReconciliationService(new SeedDrugKnowledgeBase());

    @Test
    void flagsSeededHighRiskInteraction() {
        List<Finding> findings = service.reconcile(List.of(
                medication("rx-1", "Warfarin", "warfarin", "anticoagulant", "Dr A", List.of("08:00"), null, null),
                medication("rx-2", "Ibuprofen", "ibuprofen", "NSAID", "Dr B", List.of("08:00"), null, null)
        ));

        assertThat(findings).anySatisfy(finding -> {
            assertThat(finding.type()).isEqualTo(FindingType.INTERACTION);
            assertThat(finding.severity()).isEqualTo(Severity.HIGH);
            assertThat(finding.medications()).containsExactlyInAnyOrder("Warfarin", "Ibuprofen");
        });
    }

    @Test
    void flagsDuplicateTherapyAcrossPrescribers() {
        List<Finding> findings = service.reconcile(List.of(
                medication("rx-1", "Atorvastatin", "atorvastatin", "statin", "Dr A", List.of("20:00"), null, null),
                medication("rx-2", "Rosuvastatin", "rosuvastatin", "statin", "Dr B", List.of("20:00"), null, null)
        ));

        assertThat(findings).anyMatch(finding -> finding.type() == FindingType.DUPLICATE_THERAPY && finding.severity() == Severity.MODERATE);
    }

    @Test
    void flagsTimingConflictForLevothyroxineAndCalcium() {
        List<Finding> findings = service.reconcile(List.of(
                medication("rx-1", "Levothyroxine", "levothyroxine", "thyroid hormone", "Dr A", List.of("07:00"), null, null),
                medication("rx-2", "Calcium", "calcium carbonate", "mineral supplement", "Dr B", List.of("08:00"), null, null)
        ));

        assertThat(findings).anyMatch(finding -> finding.type() == FindingType.TIMING_CONFLICT);
    }

    @Test
    void flagsRefillAdherenceGap() {
        List<Finding> findings = service.reconcile(List.of(
                medication("rx-1", "Warfarin", "warfarin", "anticoagulant", "Dr A", List.of("08:00"), 40, 30)
        ));

        assertThat(findings).anyMatch(finding -> finding.type() == FindingType.ADHERENCE_GAP);
    }

    private MedicationRequest medication(String id, String name, String ingredient, String therapeuticClass, String prescriber,
                                         List<String> scheduledTimes, Integer lastFilledDaysAgo, Integer daysSupply) {
        return new MedicationRequest(id, name, ingredient, therapeuticClass, "5 mg", 1, prescriber, "oral", scheduledTimes, null,
                lastFilledDaysAgo, daysSupply);
    }
}
