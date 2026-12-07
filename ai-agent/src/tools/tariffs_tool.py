import os
import httpx
from crewai.tools import tool


def _build_headers() -> dict[str, str]:
    headers: dict[str, str] = {"Accept": "application/json"}
    service_token = os.getenv("BACKEND_SERVICE_TOKEN", "").strip()
    if service_token:
        headers["Authorization"] = f"Bearer {service_token}"
    return headers


@tool("get_active_tariff")
def get_active_tariff() -> str:
    """Consulta la tarifa activa actual en el backend de Green Move mediante GET /tarifas/activa."""
    base_url = os.getenv("BACKEND_BASE_URL", "").strip().rstrip("/")
    if not base_url:
        return "Error: BACKEND_BASE_URL no está configurada."

    url = f"{base_url}/tarifas/activa"
    try:
        with httpx.Client(timeout=15.0) as client:
            response = client.get(url, headers=_build_headers())
            response.raise_for_status()
            return response.text
    except httpx.HTTPStatusError as exc:
        return f"Error HTTP {exc.response.status_code} al consultar tarifa activa: {exc.response.text}"
    except httpx.RequestError as exc:
        return f"Error de conexión al consultar tarifa activa: {exc}"