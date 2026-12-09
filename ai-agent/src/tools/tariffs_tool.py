import httpx
from crewai.tools import tool

from src.backend_http import build_backend_headers, build_backend_url
from src.tool_usage import record_tool_usage


def get_active_tariff_impl() -> str:
    """Consulta la tarifa activa actual en el backend de Green Move mediante GET /tarifas/activa."""
    try:
        url = build_backend_url("/tarifas/activa")
    except ValueError as exc:
        return f"Error: {exc}"

    try:
        with httpx.Client(timeout=15.0) as client:
            response = client.get(url, headers=build_backend_headers())
            response.raise_for_status()
            record_tool_usage("get_active_tariff")
            return response.text
    except httpx.HTTPStatusError as exc:
        return f"Error HTTP {exc.response.status_code} al consultar tarifa activa: {exc.response.text}"
    except httpx.RequestError as exc:
        return f"Error de conexión al consultar tarifa activa: {exc}"


@tool("get_active_tariff")
def get_active_tariff() -> str:
    """Consulta la tarifa activa actual en el backend de Green Move."""
    return get_active_tariff_impl()