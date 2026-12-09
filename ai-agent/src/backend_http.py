import os
from contextvars import ContextVar, Token

_request_authorization: ContextVar[str | None] = ContextVar(
    "green_move_backend_authorization",
    default=None,
)


def start_backend_auth_context(authorization: str | None) -> Token[str | None]:
    return _request_authorization.set(authorization)


def stop_backend_auth_context(token: Token[str | None]) -> None:
    _request_authorization.reset(token)


def build_backend_url(path: str) -> str:
    base_url = os.getenv("BACKEND_BASE_URL", "").strip().rstrip("/")
    if not base_url:
        raise ValueError("BACKEND_BASE_URL no está configurada.")

    clean_path = path.strip("/")
    if "/api" not in base_url.rstrip("/").lower():
        clean_path = f"api/{clean_path}"

    return f"{base_url}/{clean_path}"


def build_backend_headers() -> dict[str, str]:
    headers = {"Accept": "application/json"}
    authorization = _request_authorization.get()
    if authorization:
        headers["Authorization"] = authorization
    return headers
