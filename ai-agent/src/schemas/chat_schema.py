from typing import Optional
from pydantic import BaseModel, Field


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