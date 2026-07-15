# MedicineCheck

MedicineCheck is a backend-first medication reconciliation prototype for patients or caregivers who need to combine active prescriptions from multiple prescribers. It is intentionally a rules engine and API, not a chatbot.

## What it flags

- Seeded high-risk drug interaction pairs.
- Duplicate therapy by identical active ingredient or cross-prescriber therapeutic class overlap.
- Timing conflicts where medications or supplements should be separated.
- Refill-based adherence gaps when fill age exceeds days supply plus a grace period.

The bundled interaction data is deliberately small and must be replaced or supplemented with a licensed drug knowledge base before clinical use.

## Run the Java backend

```bash
mvn spring-boot:run
```

Swagger UI is available at `http://localhost:8080/swagger-ui.html`. Actuator health is exposed at `/actuator/health`.

## Run the legacy Python prototype

```bash
python -m pip install -e '.[test]'
uvicorn medicinecheck.api:app --reload
```

## Example request

```bash
curl -X POST http://localhost:8080/api/v1/reconciliations \
  -H 'content-type: application/json' \
  -d '{
    "patientId": "patient-1",
    "medications": [
      {
        "id": "rx-1",
        "name": "Warfarin",
        "activeIngredient": "warfarin",
        "therapeuticClass": "anticoagulant",
        "dose": "5 mg",
        "frequencyPerDay": 1,
        "scheduledTimes": ["08:00"],
        "prescriber": "Dr A"
      },
      {
        "id": "rx-2",
        "name": "Ibuprofen",
        "activeIngredient": "ibuprofen",
        "therapeuticClass": "NSAID",
        "dose": "200 mg",
        "frequencyPerDay": 3,
        "scheduledTimes": ["08:00", "14:00", "20:00"],
        "prescriber": "Dr B"
      }
    ]
  }'
```
