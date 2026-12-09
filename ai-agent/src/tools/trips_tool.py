import httpx
from crewai.tools import tool

from src.backend_http import build_backend_headers, build_backend_url
from src.tool_usage import record_tool_usage


def get_user_trips_impl(user_id: int | None = None, role: str = "") -> str:
    """Consulta viajes permitidos para el JWT actual mediante GET /viajes."""
    try:
        url = build_backend_url("/viajes")
    except ValueError as exc:
        return f"Error: {exc}"

    try:
        with httpx.Client(timeout=15.0) as client:
            headers = build_backend_headers()
            if role.strip().upper() == "ADMINISTRADOR" and user_id is not None:
                if user_id <= 0:
                    return "Error: el user_id debe ser mayor que 0."
                response = client.get(
                    url,
                    params={"idUsuario": user_id},
                    headers=headers,
                )
            else:
                response = client.get(url, headers=headers)
            response.raise_for_status()
            record_tool_usage("get_user_trips")
            return response.text
    except httpx.HTTPStatusError as exc:
        return f"Error HTTP {exc.response.status_code} al consultar viajes del usuario {user_id}: {exc.response.text}"
    except httpx.RequestError as exc:
        return f"Error de conexión al consultar viajes del usuario {user_id}: {exc}"


@tool("get_user_trips")
def get_user_trips(user_id: int | None = None, role: str = "") -> str:
    """Consulta los viajes del usuario autenticado; el backend aplica los permisos."""
    return get_user_trips_impl(user_id, role)