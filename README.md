# MedicineCheck

MedicineCheck is a backend-first medication reconciliation prototype for patients or caregivers who need to combine active prescriptions from multiple prescribers. It is intentionally a rules engine and API, not a chatbot.

## What it flags

- Seeded high-risk drug interaction pairs.
- Duplicate therapy by identical active ingredient or cross-prescriber therapeutic class overlap.
- Timing conflicts where medications or supplements should be separated.
- Refill-based adherence gaps when fill age exceeds days supply plus a grace period.

The bundled interaction data is deliberately small and must be replaced or supplemented with a licensed drug knowledge base before clinical use.

## Run

```bash
python -m pip install -e '.[test]'
uvicorn medicinecheck.api:app --reload
```

## Example request

```bash
curl -X POST http://localhost:8000/reconcile \
  -H 'content-type: application/json' \
  -d '{
    "patient_id": "patient-1",
    "medications": [
      {
        "id": "rx-1",
        "name": "Warfarin",
        "active_ingredient": "warfarin",
        "therapeutic_class": "anticoagulant",
        "dose": "5 mg",
        "frequency_per_day": 1,
        "scheduled_times": ["08:00"],
        "prescriber": "Dr A"
      },
      {
        "id": "rx-2",
        "name": "Ibuprofen",
        "active_ingredient": "ibuprofen",
        "therapeutic_class": "NSAID",
        "dose": "200 mg",
        "frequency_per_day": 3,
        "scheduled_times": ["08:00", "14:00", "20:00"],
        "prescriber": "Dr B"
      }
    ]
  }'
```
