#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SOURCE_DIR="$ROOT/vendor/opencode"
USER_CONFIG="$ROOT/opencode-cli/agent.config.json"
ENGINE_CONFIG="$SOURCE_DIR/opencode.json"

if [[ ! -d "$SOURCE_DIR" ]]; then
  echo "OpenCode source is missing. Run: bash opencode-cli/bootstrap.sh" >&2
  exit 1
fi

if [[ ! -f "$USER_CONFIG" ]]; then
  cp "$ROOT/opencode-cli/agent.config.example.json" "$USER_CONFIG"
  echo "Created opencode-cli/agent.config.json"
  echo "Add your API key, baseURL, and model, then run this command again."
  exit 0
fi

command -v bun >/dev/null 2>&1 || {
  echo "Bun is required to run the OpenCode source." >&2
  exit 1
}

export MIRAZ_AGENT_CONFIG="$USER_CONFIG"
export MIRAZ_OPENCODE_CONFIG="$ENGINE_CONFIG"

bun -e '
const input = JSON.parse(await Bun.file(process.env.MIRAZ_AGENT_CONFIG).text())
for (const key of ["apiKey", "baseURL", "model"]) {
  if (typeof input[key] !== "string" || !input[key].trim()) {
    throw new Error("Missing or empty config field: " + key)
  }
}
if (input.apiKey === "PASTE_YOUR_API_KEY_HERE") {
  throw new Error("Set your API key in opencode-cli/agent.config.json")
}
const modelID = input.model.trim()
const config = {
  "$schema": "https://opencode.ai/config.json",
  "model": "custom/" + modelID,
  "providers": {
    "custom": {
      "name": "Custom API",
      "package": "@opencode/ai/providers/openai-compatible",
      "settings": {
        "baseURL": input.baseURL.trim(),
        "apiKey": input.apiKey
      },
      "models": {
        [modelID]: {
          "name": modelID,
          modelID: modelID
        }
      }
    }
  }
}
await Bun.write(process.env.MIRAZ_OPENCODE_CONFIG, JSON.stringify(config, null, 2) + "\n")
'

cd "$SOURCE_DIR"
exec bun run dev -- "$@"
