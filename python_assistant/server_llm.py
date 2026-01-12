# server_llm.py
# Mic server FastAPI + Pydantic pentru validarea citirilor de senzori
# și generarea unui sumar (pentru punctul cu LLM / Pydantic)

from fastapi import FastAPI
from pydantic import BaseModel, field_validator
from typing import List, Literal
from datetime import datetime

app = FastAPI(title="Sensor LLM / Pydantic Assistant")


# ---------- MODELE PYDANTIC ----------

class SensorReading(BaseModel):
    sensorId: str
    sensorType: Literal["PRESSURE", "TEMPERATURE", "HUMIDITY"]
    unit: str
    value: float
    timestamp: datetime
    mode: Literal["PERIODIC", "MANUAL"]

    @field_validator("value")
    @classmethod
    def validate_value(cls, v, info):
        sensor_type = info.data.get("sensorType")

        # 1) Presiune nu poate fi negativă
        if sensor_type == "PRESSURE" and v < 0:
            # asta apare în răspunsul de eroare al FastAPI -> senzor defect
            raise ValueError(f"Valoare invalidă pentru PRESIUNE: {v} (senzor defect)")

        # 2) Umiditatea trebuie să fie între 0 și 100
        if sensor_type == "HUMIDITY" and not (0 <= v <= 100):
            raise ValueError(f"Umiditatea trebuie să fie între 0 și 100, nu {v}")

        # 3) Temperatura poate fi și negativă, deci nu o limităm aici
        return v


class HistoryRequest(BaseModel):
    readings: List[SensorReading]


class AnalysisResponse(BaseModel):
    summary: str
    count: int
    avg_by_type: dict
    earliest_timestamp: datetime | None
    latest_timestamp: datetime | None


# ---------- ENDPOINT PRINCIPAL ----------

@app.post("/analyze", response_model=AnalysisResponse)
def analyze_history(req: HistoryRequest):
    """
    Primește o listă de citiri de senzori, validează cu Pydantic
    și întoarce un mic rezumat.
    Dacă o valoare este invalidă (ex. presiune negativă), FastAPI va răspunde
    automat cu eroare 422 și mesaj de tip 'senzor defect'.
    """
    if not req.readings:
        return AnalysisResponse(
            summary="Nu au fost primite citiri.",
            count=0,
            avg_by_type={},
            earliest_timestamp=None,
            latest_timestamp=None,
        )

    # medii pe tip de senzor
    sums = {}
    counts = {}
    earliest = req.readings[0].timestamp
    latest = req.readings[0].timestamp

    for r in req.readings:
        key = r.sensorType
        sums[key] = sums.get(key, 0.0) + r.value
        counts[key] = counts.get(key, 0) + 1

        if r.timestamp < earliest:
            earliest = r.timestamp
        if r.timestamp > latest:
            latest = r.timestamp

    avg_by_type = {k: sums[k] / counts[k] for k in sums}

    # compunem un sumar text simplu
    parts = []
    for sensor_type, avg in avg_by_type.items():
        parts.append(f"Media pentru {sensor_type} este {avg:.2f}.")
    summary = " ".join(parts)

    return AnalysisResponse(
        summary=summary,
        count=len(req.readings),
        avg_by_type=avg_by_type,
        earliest_timestamp=earliest,
        latest_timestamp=latest,
    )


# ---------- RULARE DIRECTĂ CU `python server_llm.py` ----------

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("server_llm:app", host="127.0.0.1", port=8000, reload=True)
