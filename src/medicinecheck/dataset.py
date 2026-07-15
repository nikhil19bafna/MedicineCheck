from __future__ import annotations

from dataclasses import dataclass

from .models import Severity


@dataclass(frozen=True)
class InteractionRule:
    ingredients: frozenset[str]
    severity: Severity
    summary: str
    recommendation: str
    evidence: str


INTERACTION_RULES: tuple[InteractionRule, ...] = (
    InteractionRule(
        ingredients=frozenset({"warfarin", "ibuprofen"}),
        severity=Severity.high,
        summary="Warfarin plus ibuprofen can substantially increase bleeding risk.",
        recommendation="Confirm clinical need, consider acetaminophen or prescriber-guided alternatives, and escalate to the anticoagulation prescriber.",
        evidence="Seed rule based on common anticoagulant and NSAID interaction pattern; verify against a licensed drug database before clinical use.",
    ),
    InteractionRule(
        ingredients=frozenset({"lisinopril", "spironolactone"}),
        severity=Severity.high,
        summary="ACE inhibitor plus potassium-sparing diuretic can increase hyperkalemia risk.",
        recommendation="Check potassium and kidney monitoring plan; reconcile with both prescribers before continuing unsupervised.",
        evidence="Seed rule based on renal and potassium monitoring risk; verify against a licensed drug database before clinical use.",
    ),
    InteractionRule(
        ingredients=frozenset({"sertraline", "tramadol"}),
        severity=Severity.moderate,
        summary="SSRI plus tramadol can increase serotonin syndrome and seizure risk.",
        recommendation="Review pain plan and counsel on urgent symptoms such as agitation, tremor, sweating, fever, or confusion.",
        evidence="Seed rule based on serotonergic medication risk; verify against a licensed drug database before clinical use.",
    ),
)

SEPARATION_RULES: dict[str, tuple[set[str], int, str]] = {
    "levothyroxine": (
        {"calcium carbonate", "ferrous sulfate", "multivitamin with minerals"},
        240,
        "Separate levothyroxine from mineral supplements because absorption can be reduced.",
    ),
    "alendronate": (
        {"calcium carbonate", "ferrous sulfate", "multivitamin with minerals"},
        30,
        "Take alendronate alone with water before food, drinks, or mineral supplements.",
    ),
}
