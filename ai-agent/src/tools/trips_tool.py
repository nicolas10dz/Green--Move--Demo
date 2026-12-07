import os
import httpx
from crewai.tools import tool


def _build_headers() -> dict[str, str]:
    headers: dict[str, str] = {"Accept": "application/json"}
    service_token = os.getenv("BACKEND_SERVICE_TOKEN", "").strip()
    if service_token:
        headers["Authorization"] = f"Bearer {service_token}"
    return headers


@tool("get_user_trips")
def get_user_trips(user_id: int) -> str:
    """Consulta el historial y estado de viajes de un usuario mediante GET /viajes?usuario={user_id}."""
    base_url = os.getenv("BACKEND_BASE_URL", "").strip().rstrip("/")
    if not base_url:
        return "Error: BACKEND_BASE_URL no está configurada."

    if user_id <= 0:
        return "Error: se requiere un user_id válido mayor que 0 para consultar viajes."

    url = f"{base_url}/viajes"
    try:
        with httpx.Client(timeout=15.0) as client:
            response = client.get(url, params={"usuario": user_id}, headers=_build_headers())
            response.raise_for_status()
            return response.text
    except httpx.HTTPStatusError as exc:
        return f"Error HTTP {exc.response.status_code} al consultar viajes del usuario {user_id}: {exc.response.text}"
    except httpx.RequestError as exc:
        return f"Error de conexión al consultar viajes del usuario {user_id}: {exc}"