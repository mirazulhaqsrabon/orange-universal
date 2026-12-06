# OpenCode CLI — terminal only

This branch prepares a terminal-only copy of the official OpenCode source. No Xed extension, editor UI, or separate provider picker is added.

## 1. Import the complete upstream source

From the repository root:

```bash
bash opencode-cli/bootstrap.sh
```

The script clones the official OpenCode repository and copies its full working tree (CLI/TUI, packages, docs, tests, and license) into `vendor/opencode/`. Only the nested upstream `.git` directory is removed.

## 2. Add your API settings

Run:

```bash
bash opencode-cli/run.sh
```

On first run it creates `opencode-cli/agent.config.json`. Edit that file:

```json
{
  "apiKey": "YOUR_API_KEY",
  "baseURL": "https://api.example.com/v1",
  "model": "your-model-id"
}
```

These are the only user-facing AI settings: API key, API endpoint, and model ID. No provider selection or provider catalog is required in this wrapper. The endpoint must expose an OpenAI-compatible Chat Completions API because the upstream OpenCode engine needs an adapter internally.

The launcher converts this simple file into OpenCode's native local config at `vendor/opencode/opencode.json`, then starts the upstream CLI source. Both credential files are git-ignored.

## 3. Install dependencies and start

Inside the imported source directory:

```bash
cd vendor/opencode
bun install
```

Then from the repository root:

```bash
bash opencode-cli/run.sh
```

Pass CLI arguments through the launcher, for example:

```bash
bash opencode-cli/run.sh --help
```

## Notes

- This uses the official upstream OpenCode source; it is not a rewritten coding agent.
- API usage and pricing are controlled by the API service you configure.
- The endpoint and model must be compatible with the OpenAI-compatible API format.
- Android/Alpine compatibility and native dependency support are not verified by this repository setup.
- Never commit `opencode-cli/agent.config.json` or `vendor/opencode/opencode.json`; they contain credentials.
- The bootstrap script refuses to overwrite an existing `vendor/opencode/` directory.
