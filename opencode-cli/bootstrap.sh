#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TARGET="$ROOT/vendor/opencode"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

UPSTREAM="https://github.com/anomalyco/opencode.git"

if [[ -e "$TARGET" ]]; then
  echo "Refusing to overwrite existing directory: $TARGET" >&2
  echo "Move it aside or remove it yourself before importing again." >&2
  exit 1
fi

command -v git >/dev/null 2>&1 || {
  echo "Git is required. Install Git and retry." >&2
  exit 1
}

mkdir -p "$ROOT/vendor"

echo "Cloning official OpenCode source..."
git clone --depth 1 "$UPSTREAM" "$TMP/opencode"

echo "Copying complete source tree..."
mkdir -p "$TARGET"
cp -a "$TMP/opencode/." "$TARGET/"
rm -rf "$TARGET/.git"

if [[ ! -f "$TARGET/LICENSE" ]]; then
  echo "Warning: upstream LICENSE file was not found at the expected path." >&2
fi

if [[ ! -f "$ROOT/opencode-cli/agent.config.json" ]]; then
  cp "$ROOT/opencode-cli/agent.config.example.json" "$ROOT/opencode-cli/agent.config.json"
fi

# Keep generated engine config and API credentials out of Git.
if [[ -f "$TARGET/.gitignore" ]]; then
  if ! grep -qxF 'opencode.json' "$TARGET/.gitignore"; then
    printf '\n# Local API credentials\nopencode.json\n' >> "$TARGET/.gitignore"
  fi
else
  printf '# Local API credentials\nopencode.json\n' > "$TARGET/.gitignore"
fi

echo
echo "OpenCode source imported into: $TARGET"
echo "Next:"
echo "  1. Edit opencode-cli/agent.config.json"
echo "  2. Run: cd vendor/opencode && bun install"
echo "  3. Return to repository root and run: bash opencode-cli/run.sh"
