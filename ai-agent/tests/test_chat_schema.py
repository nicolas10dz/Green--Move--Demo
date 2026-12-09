import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from pydantic import ValidationError

from src.schemas.chat_schema import ChatRequest


class ChatRequestTests(unittest.TestCase):
    def test_accepts_valid_message(self):
        payload = ChatRequest(message="¿Cuál es la tarifa activa?", user_id=1, role="PASAJERO")

        self.assertEqual(payload.message, "¿Cuál es la tarifa activa?")
        self.assertEqual(payload.user_id, 1)

    def test_rejects_blank_message(self):
        with self.assertRaises(ValidationError):
            ChatRequest(message="   ")

    def test_rejects_non_positive_user_id(self):
        with self.assertRaises(ValidationError):
            ChatRequest(message="Mis viajes", user_id=0)


if __name__ == "__main__":
    unittest.main()
