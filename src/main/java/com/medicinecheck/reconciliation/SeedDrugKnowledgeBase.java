package com.medicinecheck.reconciliation;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
class SeedDrugKnowledgeBase {
    List<InteractionRule> interactionRules() {
        return List.of(
                new InteractionRule(Set.of("warfarin", "ibuprofen"), Severity.HIGH,
                        "Warfarin plus ibuprofen can substantially increase bleeding risk.",
                        "Confirm clinical need, consider acetaminophen or prescriber-guided alternatives, and escalate to the anticoagulation prescriber.",
                        "Seed rule based on common anticoagulant and NSAID interaction pattern; verify against a licensed drug database before clinical use."),
                new InteractionRule(Set.of("lisinopril", "spironolactone"), Severity.HIGH,
                        "ACE inhibitor plus potassium-sparing diuretic can increase hyperkalemia risk.",
                        "Check potassium and kidney monitoring plan; reconcile with both prescribers before continuing unsupervised.",
                        "Seed rule based on renal and potassium monitoring risk; verify against a licensed drug database before clinical use."),
                new InteractionRule(Set.of("sertraline", "tramadol"), Severity.MODERATE,
                        "SSRI plus tramadol can increase serotonin syndrome and seizure risk.",
                        "Review pain plan and counsel on urgent symptoms such as agitation, tremor, sweating, fever, or confusion.",
                        "Seed rule based on serotonergic medication risk; verify against a licensed drug database before clinical use.")
        );
    }

    List<SeparationRule> separationRules() {
        return List.of(
                new SeparationRule("levothyroxine", Set.of("calcium carbonate", "ferrous sulfate", "multivitamin with minerals"), 240,
                        "Separate levothyroxine from mineral supplements because absorption can be reduced."),
                new SeparationRule("alendronate", Set.of("calcium carbonate", "ferrous sulfate", "multivitamin with minerals"), 30,
                        "Take alendronate alone with water before food, drinks, or mineral supplements.")
        );
    }
}
