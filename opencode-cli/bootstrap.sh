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

if [[ ! -f "$TARGET/opencode.json" ]]; then
  cp "$ROOT/opencode-cli/config.example.json" "$TARGET/opencode.json"
fi

cat > "$TARGET/.gitignore.local" <<'EOF'
# Local credentials/configuration: do not commit
opencode.json
EOF

# Add a local ignore rule without replacing upstream ignore rules.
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
echo "  1. Edit vendor/opencode/opencode.json and add your API key/model."
echo "  2. cd vendor/opencode"
echo "  3. bun install"
echo "  4. bun run dev"
