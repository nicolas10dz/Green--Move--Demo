import os
import httpx
from crewai.tools import tool


def _build_headers() -> dict[str, str]:
    headers: dict[str, str] = {"Accept": "application/json"}
    service_token = os.getenv("BACKEND_SERVICE_TOKEN", "").strip()
    if service_token:
        headers["Authorization"] = f"Bearer {service_token}"
    return headers


@tool("get_metrics")
def get_metrics() -> str:
    """Consulta las métricas generales del sistema (viajes por estado, ingresos y calificación promedio) mediante GET /metricas."""
    base_url = os.getenv("BACKEND_BASE_URL", "").strip().rstrip("/")
    if not base_url:
        return "Error: BACKEND_BASE_URL no está configurada."

    url = f"{base_url}/metricas"
    try:
        with httpx.Client(timeout=15.0) as client:
            response = client.get(url, headers=_build_headers())
            response.raise_for_status()
            return response.text
    except httpx.HTTPStatusError as exc:
        return f"Error HTTP {exc.response.status_code} al consultar métricas: {exc.response.text}"
    except httpx.RequestError as exc:
        return f"Error de conexión al consultar métricas: {exc}"