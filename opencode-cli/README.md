# OpenCode CLI source (standalone)

This folder contains the bootstrap and configuration for importing the **complete official OpenCode repository** into `vendor/opencode/`.

It does not create an Xed extension and does not modify Orange's existing runtime.

## 1. Import the complete upstream source

From the root of this repository, run:

```bash
bash opencode-cli/bootstrap.sh
```

The script clones the official upstream repository and copies its complete working tree (including its own CLI/TUI, packages, docs, tests, and license) into `vendor/opencode/`. It removes only the nested `.git` directory so the imported source belongs to this repository.

## 2. Configure your API

The script creates `vendor/opencode/opencode.json` from `opencode-cli/config.example.json` if it does not already exist.

Edit that local file:

- `providers.custom.settings.apiKey`: your provider API key
- `providers.custom.settings.baseURL`: provider's OpenAI-compatible API endpoint
- `providers.custom.models.your-model-id.modelID`: exact model ID from your provider
- `model`: `custom/your-model-id`

Never commit a real API key. Keep the generated `vendor/opencode/opencode.json` local.

## 3. Install and run upstream CLI

OpenCode is a Bun-based TypeScript project. Install Bun if it is not already available, then:

```bash
cd vendor/opencode
bun install
bun run dev
```

Use the upstream CLI's own help output to inspect available commands:

```bash
bun run dev --help
```

## Notes

- The imported source is the official upstream project, not a reimplementation.
- This branch keeps the upstream license and notices with the source.
- API usage may be billed by your selected provider.
- Android/Alpine compatibility depends on Bun and native dependencies; it must be tested on the target terminal.
- Do not run the bootstrap script again after making local changes inside `vendor/opencode`: it intentionally refuses to overwrite an existing import.
