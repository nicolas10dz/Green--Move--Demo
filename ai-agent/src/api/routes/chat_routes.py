from fastapi import APIRouter, HTTPException, Request

from src.backend_http import start_backend_auth_context, stop_backend_auth_context
from src.flows.mobility_flow import MobilityChatFlow
from src.schemas.chat_schema import ChatRequest, ChatResponse
from src.tool_usage import (
    get_used_tools,
    start_tool_usage_tracking,
    stop_tool_usage_tracking,
)

router = APIRouter(tags=["AI Chat"])


@router.post("/chat", response_model=ChatResponse)
def chat_with_agent(payload: ChatRequest, request: Request) -> ChatResponse:
    """Recibe una consulta desde Angular y responde usando el agente de CrewAI."""
    authorization = request.headers.get("authorization")
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(
            status_code=401,
            detail="Se requiere un JWT Bearer para consultar el agente.",
        )

    usage_token = start_tool_usage_tracking()
    auth_token = start_backend_auth_context(authorization)
    try:
        flow = MobilityChatFlow()
        flow.state.message = payload.message
        flow.state.user_id = payload.user_id
        flow.state.role = payload.role
        reply = flow.kickoff()

        return ChatResponse(
            reply=str(reply),
            sources_used=get_used_tools(),
        )
    except ValueError as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc
    except Exception as exc:
        raise HTTPException(
            status_code=502,
            detail=f"Error al procesar la consulta con el agente de IA: {exc}",
        ) from exc
    finally:
        stop_backend_auth_context(auth_token)
        stop_tool_usage_tracking(usage_token)