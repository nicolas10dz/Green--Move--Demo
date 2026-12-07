from fastapi import APIRouter, HTTPException

from src.flows.mobility_flow import MobilityChatFlow
from src.schemas.chat_schema import ChatRequest, ChatResponse

router = APIRouter(tags=["AI Chat"])


@router.post("/chat", response_model=ChatResponse)
def chat_with_agent(payload: ChatRequest) -> ChatResponse:
    """Recibe una consulta desde Angular y responde usando el agente de CrewAI."""
    try:
        flow = MobilityChatFlow()
        flow.state.message = payload.message
        flow.state.user_id = payload.user_id
        flow.state.role = payload.role
        reply = flow.kickoff()

        return ChatResponse(
            reply=str(reply),
            sources_used=["get_active_tariff", "get_user_trips", "get_metrics"],
        )
    except ValueError as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc
    except Exception as exc:
        raise HTTPException(
            status_code=502,
            detail=f"Error al procesar la consulta con el agente de IA: {exc}",
        ) from exc