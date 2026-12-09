import sys
import unittest
from pathlib import Path
from unittest.mock import MagicMock, patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from src.backend_http import start_backend_auth_context, stop_backend_auth_context
from src.tool_usage import (
    get_used_tools,
    start_tool_usage_tracking,
    stop_tool_usage_tracking,
)
from src.tools.metrics_tool import get_metrics_impl
from src.tools.tariffs_tool import get_active_tariff_impl
from src.tools.trips_tool import get_user_trips_impl


class BackendToolTests(unittest.TestCase):
    def setUp(self):
        self.env = patch.dict(
            "os.environ",
            {
                "BACKEND_BASE_URL": "http://localhost:8080",
            },
            clear=False,
        )
        self.env.start()

    def tearDown(self):
        self.env.stop()

    def _mock_client(self, response_text: str):
        response = MagicMock()
        response.text = response_text
        response.raise_for_status.return_value = None

        client = MagicMock()
        client.__enter__.return_value = client
        client.get.return_value = response
        return client

    def test_active_tariff_uses_api_route_and_records_usage(self):
        client = self._mock_client('{"tarifaBase":3500}')
        token = start_tool_usage_tracking()
        try:
            with patch("src.tools.tariffs_tool.httpx.Client", return_value=client):
                result = get_active_tariff_impl()
        finally:
            stop_tool_usage_tracking(token)

        self.assertIn("tarifaBase", result)
        client.get.assert_called_once()
        self.assertEqual(client.get.call_args.args[0], "http://localhost:8080/api/tarifas/activa")
        self.assertNotIn("Authorization", client.get.call_args.kwargs["headers"])

    def test_user_trips_uses_api_route_and_authenticated_identity(self):
        client = self._mock_client('[{"id":1}]')
        token = start_tool_usage_tracking()
        try:
            with patch("src.tools.trips_tool.httpx.Client", return_value=client):
                result = get_user_trips_impl(7, "PASAJERO")
            used_tools = get_used_tools()
        finally:
            stop_tool_usage_tracking(token)

        self.assertIn('"id":1', result)
        self.assertEqual(client.get.call_args.args[0], "http://localhost:8080/api/viajes")
        self.assertNotIn("params", client.get.call_args.kwargs)
        self.assertEqual(used_tools, ["get_user_trips"])

    def test_admin_trip_filter_uses_backend_parameter(self):
        client = self._mock_client('[{"id":1}]')
        with patch("src.tools.trips_tool.httpx.Client", return_value=client):
            get_user_trips_impl(7, "ADMINISTRADOR")

        self.assertEqual(client.get.call_args.kwargs["params"], {"idUsuario": 7})

    def test_own_trips_do_not_require_user_id(self):
        client = self._mock_client('[{"id":1}]')
        token = start_tool_usage_tracking()
        try:
            with patch("src.tools.trips_tool.httpx.Client", return_value=client):
                result = get_user_trips_impl(role="PASAJERO")
            used_tools = get_used_tools()
        finally:
            stop_tool_usage_tracking(token)

        self.assertIn('"id":1', result)
        self.assertNotIn("params", client.get.call_args.kwargs)
        self.assertEqual(used_tools, ["get_user_trips"])

    def test_backend_tools_forward_request_jwt(self):
        client = self._mock_client('{"tarifaBase":3500}')
        token = start_backend_auth_context("Bearer user-jwt")
        try:
            with patch("src.tools.tariffs_tool.httpx.Client", return_value=client):
                get_active_tariff_impl()
        finally:
            stop_backend_auth_context(token)

        self.assertEqual(
            client.get.call_args.kwargs["headers"]["Authorization"],
            "Bearer user-jwt",
        )

    def test_metrics_uses_api_route_without_registration_if_request_fails(self):
        client = MagicMock()
        client.__enter__.return_value = client
        client.get.side_effect = __import__("httpx").RequestError("backend caído")

        token = start_tool_usage_tracking()
        try:
            with patch("src.tools.metrics_tool.httpx.Client", return_value=client):
                result = get_metrics_impl()
            used_tools = get_used_tools()
        finally:
            stop_tool_usage_tracking(token)

        self.assertIn("Error de conexión", result)
        self.assertEqual(used_tools, [])

    def test_base_url_with_api_is_not_duplicated(self):
        with patch.dict("os.environ", {"BACKEND_BASE_URL": "http://localhost:8080/api"}):
            client = self._mock_client('{"viajesPorEstado":{}}')
            with patch("src.tools.metrics_tool.httpx.Client", return_value=client):
                get_metrics_impl()

        self.assertEqual(client.get.call_args.args[0], "http://localhost:8080/api/metricas")


if __name__ == "__main__":
    unittest.main()
