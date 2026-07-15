from __future__ import annotations

from itertools import combinations

from .dataset import INTERACTION_RULES, SEPARATION_RULES
from .models import Finding, FindingType, Medication, Severity


def reconcile(medications: list[Medication]) -> list[Finding]:
    findings: list[Finding] = []
    findings.extend(_find_interactions(medications))
    findings.extend(_find_duplicate_therapy(medications))
    findings.extend(_find_timing_conflicts(medications))
    findings.extend(_find_adherence_gaps(medications))
    return sorted(findings, key=lambda item: _severity_rank(item.severity), reverse=True)


def _find_interactions(medications: list[Medication]) -> list[Finding]:
    ingredients = {_key(med.active_ingredient): med for med in medications}
    findings: list[Finding] = []
    for rule in INTERACTION_RULES:
        if rule.ingredients.issubset(ingredients):
            meds = [ingredients[ingredient].name for ingredient in sorted(rule.ingredients)]
            findings.append(Finding(
                type=FindingType.interaction,
                severity=rule.severity,
                medications=meds,
                summary=rule.summary,
                recommendation=rule.recommendation,
                evidence=rule.evidence,
            ))
    return findings


def _find_duplicate_therapy(medications: list[Medication]) -> list[Finding]:
    findings: list[Finding] = []
    for left, right in combinations(medications, 2):
        same_ingredient = _key(left.active_ingredient) == _key(right.active_ingredient)
        same_class = _key(left.therapeutic_class) == _key(right.therapeutic_class)
        different_prescribers = _key(left.prescriber) != _key(right.prescriber)
        if same_ingredient or (same_class and different_prescribers):
            findings.append(Finding(
                type=FindingType.duplicate_therapy,
                severity=Severity.high if same_ingredient else Severity.moderate,
                medications=[left.name, right.name],
                summary="Possible duplicate therapy across the active medication list.",
                recommendation="Ask the prescribers or pharmacist to confirm whether both therapies should remain active.",
                evidence="Detected matching active ingredient or therapeutic class, with cross-prescriber duplicates prioritized.",
            ))
    return findings


def _find_timing_conflicts(medications: list[Medication]) -> list[Finding]:
    findings: list[Finding] = []
    by_ingredient = {_key(med.active_ingredient): med for med in medications}
    for anchor, (blocked, minimum_minutes, summary) in SEPARATION_RULES.items():
        anchor_med = by_ingredient.get(anchor)
        if not anchor_med:
            continue
        for blocked_ingredient in blocked:
            blocked_med = by_ingredient.get(blocked_ingredient)
            if not blocked_med:
                continue
            if _has_close_schedule(anchor_med, blocked_med, minimum_minutes):
                findings.append(Finding(
                    type=FindingType.timing_conflict,
                    severity=Severity.moderate,
                    medications=[anchor_med.name, blocked_med.name],
                    summary=summary,
                    recommendation=f"Move doses at least {minimum_minutes} minutes apart unless the prescriber gave different instructions.",
                    evidence="Detected scheduled administration times closer than the configured separation window.",
                ))
    return findings


def _find_adherence_gaps(medications: list[Medication]) -> list[Finding]:
    findings: list[Finding] = []
    for med in medications:
        if med.last_filled_days_ago is None or med.days_supply is None:
            continue
        if med.last_filled_days_ago > med.days_supply + 3:
            findings.append(Finding(
                type=FindingType.adherence_gap,
                severity=Severity.moderate,
                medications=[med.name],
                summary="Refill history suggests the patient may have run out of medication.",
                recommendation="Confirm whether the medication was stopped, filled elsewhere, or missed; update the active list accordingly.",
                evidence="Last fill age exceeds days supply plus a three-day grace period.",
            ))
    return findings


def _has_close_schedule(left: Medication, right: Medication, minimum_minutes: int) -> bool:
    return any(
        abs(_minutes(left_time) - _minutes(right_time)) < minimum_minutes
        for left_time in left.scheduled_times
        for right_time in right.scheduled_times
    )


def _minutes(value: str) -> int:
    hour, minute = value.split(":")
    return int(hour) * 60 + int(minute)


def _key(value: str) -> str:
    return " ".join(value.lower().split())


def _severity_rank(severity: Severity) -> int:
    return {Severity.low: 1, Severity.moderate: 2, Severity.high: 3}[severity]
