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
            "Conversar en español y ayudar con preguntas generales. Para consultas "
            "sobre Green Move, responder con datos reales obtenidos mediante las "
            "herramientas GET conectadas al backend."
        ),
        backstory=(
            "Eres el asistente de Green Move. Puedes responder preguntas generales en "
            "español sin consultar herramientas cuando no se necesitan datos del sistema. "
            "Para preguntas sobre tarifas, viajes, pagos, métricas u otros datos de "
            "Green Move, utilizas las fuentes reales disponibles. Nunca inventas datos "
            "del sistema. Si una herramienta devuelve un error o no hay datos, lo explicas "
            "con claridad."
        ),
        tools=[
            get_active_tariff,
            get_user_trips,
            get_metrics,
        ],
        llm=llm,
        verbose=False,
    )