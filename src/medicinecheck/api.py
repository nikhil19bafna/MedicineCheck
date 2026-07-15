from __future__ import annotations

from fastapi import FastAPI
from pydantic import BaseModel, Field

from .models import Medication, ReconciliationResponse
from .rules import reconcile


class MedicationPayload(BaseModel):
    id: str
    name: str
    active_ingredient: str
    therapeutic_class: str
    dose: str
    frequency_per_day: int = Field(ge=1, le=12)
    prescriber: str
    route: str = "oral"
    scheduled_times: list[str] = Field(default_factory=list)
    pharmacy: str | None = None
    last_filled_days_ago: int | None = Field(default=None, ge=0)
    days_supply: int | None = Field(default=None, ge=1)


class ReconciliationPayload(BaseModel):
    patient_id: str
    medications: list[MedicationPayload]


app = FastAPI(
    title="MedicineCheck",
    summary="Medication reconciliation rules engine for multi-prescriber regimens.",
    version="0.1.0",
)


@app.post("/reconcile")
def reconcile_regimen(request: ReconciliationPayload) -> ReconciliationResponse:
    medications = [Medication(**item.model_dump()) for item in request.medications]
    findings = reconcile(medications)
    return ReconciliationResponse(
        patient_id=request.patient_id,
        finding_count=len(findings),
        findings=findings,
    )


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}
