from medicinecheck.models import Medication, Severity
from medicinecheck.rules import reconcile


def med(**overrides):
    base = {
        "id": "m1",
        "name": "Warfarin",
        "active_ingredient": "warfarin",
        "therapeutic_class": "anticoagulant",
        "dose": "5 mg",
        "frequency_per_day": 1,
        "scheduled_times": ["08:00"],
        "prescriber": "Dr A",
    }
    base.update(overrides)
    return Medication(**base)


def test_flags_seeded_high_risk_interaction():
    findings = reconcile([
        med(),
        med(id="m2", name="Ibuprofen", active_ingredient="ibuprofen", therapeutic_class="NSAID", dose="200 mg", prescriber="Dr B"),
    ])

    interaction = next(item for item in findings if item.type == "interaction")
    assert interaction.severity == Severity.high
    assert set(interaction.medications) == {"Warfarin", "Ibuprofen"}


def test_flags_duplicate_therapy_across_prescribers():
    findings = reconcile([
        med(id="m1", name="Atorvastatin", active_ingredient="atorvastatin", therapeutic_class="statin", dose="20 mg", prescriber="Dr A"),
        med(id="m2", name="Rosuvastatin", active_ingredient="rosuvastatin", therapeutic_class="statin", dose="10 mg", prescriber="Dr B"),
    ])

    assert any(item.type == "duplicate_therapy" and item.severity == Severity.moderate for item in findings)


def test_flags_timing_conflict_for_levothyroxine_and_calcium():
    findings = reconcile([
        med(id="m1", name="Levothyroxine", active_ingredient="levothyroxine", therapeutic_class="thyroid hormone", dose="50 mcg", scheduled_times=["07:00"]),
        med(id="m2", name="Calcium", active_ingredient="calcium carbonate", therapeutic_class="mineral supplement", dose="500 mg", scheduled_times=["08:00"]),
    ])

    assert any(item.type == "timing_conflict" for item in findings)


def test_flags_refill_adherence_gap():
    findings = reconcile([
        med(last_filled_days_ago=40, days_supply=30),
    ])

    assert any(item.type == "adherence_gap" for item in findings)
