import sys
import unittest
from pathlib import Path
from unittest.mock import MagicMock, patch

from fastapi import HTTPException
from fastapi.testclient import TestClient

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from src.api.routes.chat_routes import chat_with_agent
from src.backend_http import build_backend_headers
from src.flows.mobility_flow import MobilityChatFlow
from src.main import app
from src.schemas.chat_schema import ChatRequest
from src.tasks.mobility_task import build_mobility_task
from src.tool_usage import record_tool_usage


class ChatRouteTests(unittest.TestCase):
    def test_http_health_is_public_and_chat_requires_bearer(self):
        client = TestClient(app)

        health_response = client.get("/health")
        chat_response = client.post("/chat", json={"message": "Dame las métricas"})

        self.assertEqual(health_response.status_code, 200)
        self.assertEqual(health_response.json(), {"status": "ok"})
        self.assertEqual(chat_response.status_code, 401)

    def test_route_rejects_missing_bearer_before_running_agent(self):
        request = MagicMock()
        request.headers.get.return_value = None

        with patch("src.api.routes.chat_routes.MobilityChatFlow") as flow_class:
            with self.assertRaises(HTTPException) as error:
                chat_with_agent(ChatRequest(message="Dame las métricas"), request)

        self.assertEqual(error.exception.status_code, 401)
        flow_class.assert_not_called()

    def test_route_returns_only_tools_recorded_during_request(self):
        fake_flow = MagicMock()
        fake_flow.state = MagicMock()
        request = MagicMock()
        request.headers.get.return_value = "Bearer user-jwt"
        observed_authorization = []

        def kickoff():
            observed_authorization.append(build_backend_headers().get("Authorization"))
            record_tool_usage("get_metrics")
            return "Respuesta real"

        fake_flow.kickoff.side_effect = kickoff
        with patch(
            "src.api.routes.chat_routes.MobilityChatFlow",
            return_value=fake_flow,
        ):
            response = chat_with_agent(
                ChatRequest(message="Dame las métricas", user_id=1, role="ADMINISTRADOR"),
                request,
            )

        self.assertEqual(response.reply, "Respuesta real")
        self.assertEqual(response.sources_used, ["get_metrics"])
        self.assertEqual(observed_authorization, ["Bearer user-jwt"])


class MobilityFlowTests(unittest.TestCase):
    def test_run_crew_executes_agent_task_and_returns_reply(self):
        flow = MobilityChatFlow()
        flow.state.message = "¿Cuál es la tarifa activa?"
        flow.state.user_id = None
        flow.state.role = "PASAJERO"

        agent = MagicMock()
        task = MagicMock()
        crew = MagicMock()
        crew.kickoff.return_value = "Tarifa: $3500"

        with (
            patch("src.flows.mobility_flow.build_mobility_agent", return_value=agent),
            patch(
                "src.flows.mobility_flow.build_mobility_task",
                return_value=task,
            ) as task_builder,
            patch("src.flows.mobility_flow.Crew", return_value=crew) as crew_class,
        ):
            result = flow.run_crew("¿Cuál es la tarifa activa?")

        self.assertEqual(result, "Tarifa: $3500")
        self.assertEqual(flow.state.reply, "Tarifa: $3500")
        task_builder.assert_called_once_with(
            agent=agent,
            message="¿Cuál es la tarifa activa?",
            user_id=None,
            role="PASAJERO",
        )
        crew_class.assert_called_once()
        crew.kickoff.assert_called_once()

    def test_task_allows_general_conversation_without_system_tools(self):
        with patch("src.tasks.mobility_task.Task") as task_class:
            build_mobility_task(
                agent=MagicMock(),
                message="¿Cómo puedo organizar mejor mi día?",
            )
        description = task_class.call_args.kwargs["description"]
        expected_output = task_class.call_args.kwargs["expected_output"]

        self.assertIn("no llames herramientas innecesarias", description)
        self.assertIn("conversación general", expected_output)
        self.assertNotIn("Llama a la herramienta correspondiente antes de responder", description)

    def test_task_requires_real_sources_for_green_move_data(self):
        with patch("src.tasks.mobility_task.Task") as task_class:
            build_mobility_task(
                agent=MagicMock(),
                message="¿Cuál es mi tarifa activa?",
                user_id=1,
                role="PASAJERO",
            )
        description = task_class.call_args.kwargs["description"]

        self.assertIn("consulta la herramienta antes de responder", description)
        self.assertIn("Nunca inventes tarifas", description)


if __name__ == "__main__":
    unittest.main()
