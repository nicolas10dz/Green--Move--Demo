from typing import Optional
from crewai import Crew, Process
from crewai.flow.flow import Flow, listen, start
from pydantic import BaseModel

from src.agents.mobility_agent import build_mobility_agent
from src.tasks.mobility_task import build_mobility_task


class MobilityFlowState(BaseModel):
    message: str = ""
    user_id: Optional[int] = None
    role: Optional[str] = None
    reply: str = ""


class MobilityChatFlow(Flow[MobilityFlowState]):
    """Flujo de CrewAI que ejecuta la consulta del usuario contra el backend real."""

    @start()
    def receive_query(self):
        return self.state.message

    @listen(receive_query)
    def run_crew(self, _query: str):
        agent = build_mobility_agent()
        task = build_mobility_task(
            agent=agent,
            message=self.state.message,
            user_id=self.state.user_id,
            role=self.state.role,
        )
        crew = Crew(
            agents=[agent],
            tasks=[task],
            process=Process.sequential,
            verbose=False,
        )
        result = crew.kickoff()
        self.state.reply = str(result)
        return self.state.reply