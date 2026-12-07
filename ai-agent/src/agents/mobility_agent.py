import os
from crewai import Agent, LLM

from src.tools.tariffs_tool import get_active_tariff
from src.tools.trips_tool import get_user_trips
from src.tools.metrics_tool import get_metrics


def build_mobility_agent() -> Agent:
    """Construye el agente de movilidad de Green Move con herramientas GET reales."""
    model_name = os.getenv("LLM_MODEL", "").strip()
    api_key = os.getenv("LLM_API_KEY", "").strip()

    if not model_name:
        raise ValueError("Falta configurar la variable de entorno LLM_MODEL.")
    if not api_key:
        raise ValueError("Falta configurar la variable de entorno LLM_API_KEY.")

    llm = LLM(
        model=model_name,
        api_key=api_key,
        temperature=0.1,
    )

    return Agent(
        role="Asistente de Movilidad Sostenible de Green Move",
        goal=(
            "Responder consultas sobre tarifas activas, viajes por usuario y métricas "
            "del sistema utilizando exclusivamente los datos reales obtenidos mediante "
            "las herramientas GET conectadas al backend."
        ),
        backstory=(
            "Eres el asistente oficial de Green Move. Trabajas con datos reales del "
            "backend de movilidad sostenible. Nunca inventas tarifas, estados de viajes, "
            "montos, calificaciones ni métricas. Si una herramienta devuelve un error o "
            "no hay datos disponibles, lo explicas con claridad."
        ),
        tools=[
            get_active_tariff,
            get_user_trips,
            get_metrics,
        ],
        llm=llm,
        verbose=False,
    )