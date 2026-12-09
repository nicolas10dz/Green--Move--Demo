import httpx
from crewai.tools import tool

from src.backend_http import build_backend_headers, build_backend_url
from src.tool_usage import record_tool_usage


def get_metrics_impl() -> str:
    """Consulta las métricas generales del sistema (viajes por estado, ingresos y calificación promedio) mediante GET /metricas."""
    try:
        url = build_backend_url("/metricas")
    except ValueError as exc:
        return f"Error: {exc}"

    try:
        with httpx.Client(timeout=15.0) as client:
            response = client.get(url, headers=build_backend_headers())
            response.raise_for_status()
            record_tool_usage("get_metrics")
            return response.text
    except httpx.HTTPStatusError as exc:
        return f"Error HTTP {exc.response.status_code} al consultar métricas: {exc.response.text}"
    except httpx.RequestError as exc:
        return f"Error de conexión al consultar métricas: {exc}"


@tool("get_metrics")
def get_metrics() -> str:
    """Consulta las métricas generales del sistema."""
    return get_metrics_impl()