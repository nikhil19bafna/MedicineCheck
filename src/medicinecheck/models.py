from __future__ import annotations

from dataclasses import dataclass, field
from enum import Enum


class Severity(str, Enum):
    low = "low"
    moderate = "moderate"
    high = "high"


class FindingType(str, Enum):
    interaction = "interaction"
    duplicate_therapy = "duplicate_therapy"
    timing_conflict = "timing_conflict"
    adherence_gap = "adherence_gap"


@dataclass(frozen=True)
class Medication:
    id: str
    name: str
    active_ingredient: str
    therapeutic_class: str
    dose: str
    frequency_per_day: int
    prescriber: str
    route: str = "oral"
    scheduled_times: list[str] = field(default_factory=list)
    pharmacy: str | None = None
    last_filled_days_ago: int | None = None
    days_supply: int | None = None

    def __post_init__(self) -> None:
        if not 1 <= self.frequency_per_day <= 12:
            raise ValueError("frequency_per_day must be between 1 and 12")
        if self.last_filled_days_ago is not None and self.last_filled_days_ago < 0:
            raise ValueError("last_filled_days_ago must be non-negative")
        if self.days_supply is not None and self.days_supply < 1:
            raise ValueError("days_supply must be at least 1")
        for value in self.scheduled_times:
            hour, sep, minute = value.partition(":")
            if sep != ":" or not hour.isdigit() or not minute.isdigit():
                raise ValueError("scheduled_times must use HH:MM format")
            if not (0 <= int(hour) <= 23 and 0 <= int(minute) <= 59):
                raise ValueError("scheduled_times must use valid 24-hour times")


@dataclass(frozen=True)
class Finding:
    type: FindingType
    severity: Severity
    medications: list[str]
    summary: str
    recommendation: str
    evidence: str


@dataclass(frozen=True)
class ReconciliationRequest:
    patient_id: str
    medications: list[Medication]


@dataclass(frozen=True)
class ReconciliationResponse:
    patient_id: str
    finding_count: int
    findings: list[Finding]
