from typing import Optional
from pydantic import BaseModel, Field, field_validator


class ChatRequest(BaseModel):
    """Datos que envía el frontend (Angular) al endpoint de chat."""

    message: str = Field(
        ...,
        min_length=1,
        description="Pregunta o consulta del usuario sobre viajes, tarifas o métricas.",
    )
    user_id: Optional[int] = Field(
        default=None,
        description="ID del usuario autenticado (necesario para consultar sus viajes).",
    )
    role: Optional[str] = Field(
        default=None,
        description="Rol del usuario autenticado: PASAJERO, CONDUCTOR o ADMINISTRADOR.",
    )

    @field_validator("message")
    @classmethod
    def validate_message(cls, value: str) -> str:
        if not value.strip():
            raise ValueError("El mensaje no puede estar vacío.")
        return value.strip()

    @field_validator("user_id")
    @classmethod
    def validate_user_id(cls, value: Optional[int]) -> Optional[int]:
        if value is not None and value <= 0:
            raise ValueError("El user_id debe ser mayor que 0.")
        return value


class ChatResponse(BaseModel):
    """Respuesta que devuelve el agente de IA al frontend (Angular)."""

    reply: str = Field(
        ...,
        description="Respuesta generada por el agente basada en datos reales del backend.",
    )
    sources_used: list[str] = Field(
        default_factory=list,
        description="Lista de herramientas GET consultadas para construir la respuesta.",
    )