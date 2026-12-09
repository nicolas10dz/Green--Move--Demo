from contextvars import ContextVar, Token
_used_tools: ContextVar[list[str] | None] = ContextVar(
    "green_move_used_tools",
    default=None,
)


def start_tool_usage_tracking() -> Token[list[str] | None]:
    return _used_tools.set([])


def stop_tool_usage_tracking(token: Token[list[str] | None]) -> None:
    _used_tools.reset(token)


def record_tool_usage(tool_name: str) -> None:
    used_tools = _used_tools.get()
    if used_tools is not None and tool_name not in used_tools:
        used_tools.append(tool_name)


def get_used_tools() -> list[str]:
    used_tools = _used_tools.get()
    return list(used_tools) if used_tools is not None else []
