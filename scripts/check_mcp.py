"""Exercise the stateless MCP protocol against a running Tool Lab endpoint."""
import json
import re
import sys
from urllib.request import Request, urlopen
from uuid import UUID

endpoint = sys.argv[1]
headers = {"Accept": "application/json, text/event-stream", "Content-Type": "application/json"}


def rpc(method, params, request_id):
    payload = {"jsonrpc": "2.0", "method": method, "params": params}
    if request_id is not None:
        payload["id"] = request_id
    with urlopen(Request(endpoint, data=json.dumps(payload).encode(), headers=headers), timeout=25) as response:
        if request_id is None:
            assert response.status in (200, 202, 204)
            return
        envelope = json.load(response)
    assert envelope["jsonrpc"] == "2.0" and envelope["id"] == request_id, method
    assert "error" not in envelope, (method, envelope.get("error"))
    return envelope["result"]


def call(name, args):
    result = rpc("tools/call", {"name": name, "arguments": args}, 3)
    assert not result.get("isError"), name
    return result["content"][0]["text"]


init = rpc("initialize", {"protocolVersion": "2025-11-25", "capabilities": {},
                          "clientInfo": {"name": "release-check", "version": "1"}}, 1)
headers["MCP-Protocol-Version"] = init["protocolVersion"]
rpc("notifications/initialized", {}, None)
tools = rpc("tools/list", {}, 2)["tools"]
names = {tool["name"] for tool in tools}
assert {"about_samar_dash", "health_check", "roll_dice", "draw_palette"} <= names
assert call("health_check", {}) == "Healthy"
assert "Samar" in call("about_samar_dash", {})
dice = json.loads(call("roll_dice", {"count": 3, "sides": 8}))
assert len(dice["rolls"]) == 3 and all(1 <= n <= 8 for n in dice["rolls"])
assert sum(dice["rolls"]) == dice["total"]
palette = json.loads(call("draw_palette", {}))
assert len(palette["colors"]) == 5 and all(re.fullmatch(r"#[0-9A-F]{6}", color) for color in palette["colors"])
for sample in (dice, palette):
    UUID(sample["sampleId"])
print("Negotiated", init["protocolVersion"], "and verified", ", ".join(sorted(names)))
