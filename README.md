# Curio — Kids' Educational Voice Assistant

A voice-based Android app that guides children (ages 6–14) through learning using the Socratic method. Curio never gives answers directly — it asks questions and hints to help kids discover solutions themselves.

---

## Quick Start

### Prerequisites
- Android Studio Hedgehog (2023.1) or newer
- JDK 17
- Android device or emulator running API 24+

### Setup Steps

1. **Clone / open the project** in Android Studio.
2. **Sync Gradle** — all dependencies download automatically.
3. **No API key needed to build** — the app compiles and runs without one.
4. **Add your API key** through the Admin Panel (see below).

---

## Admin Panel Access

The admin panel is hidden from children:

1. **Long-press the Curio owl mascot** on the Home screen for 3 seconds.
2. Enter the **default PIN: `parent123`** (change it immediately after first use).
3. Navigate to **AI Provider** to enter your API key.

### Admin PIN
- Default: `parent123`
- Change via Admin → Change Admin PIN
- PIN must be exactly 6 digits

---

## Adding an API Key

1. Open Admin Panel → **AI Provider**
2. Select your provider (Anthropic recommended)
3. Paste your API key — it is stored in Android's EncryptedSharedPreferences (never logged or transmitted except to the chosen provider)
4. Enter the model name (defaults shown below)
5. Tap **Save Settings**

### Default model names by provider

| Provider | Default Model |
|---|---|
| Anthropic (Claude) | `claude-sonnet-4-6` |
| OpenAI | `gpt-4o-mini` |
| Google Gemini | `gemini-1.5-flash` |
| Ollama / Custom | `llama3` |

---

## Parental Controls

| Setting | Location | Notes |
|---|---|---|
| Age group | Admin → Safety | Adjusts vocabulary complexity |
| Daily time limit | Admin → Safety | 0 = no limit |
| Enabled subjects | Admin → Safety | Toggle per subject |
| Banned words | Admin → Safety | Comma-separated, case-insensitive |
| Conversation log | Admin → Log | Last 50 sessions |
| Factory reset | Admin → Reset | Clears all data |

---

## Architecture

```
MVVM + Clean Architecture
├── ui/          Compose screens + ViewModels
├── domain/      Use cases, models, Socratic prompt
├── data/        Repositories, Room DB, EncryptedPrefs
│   ├── llm/     Provider implementations (Phase 2)
│   ├── safety/  Content moderation (Phase 4)
│   └── local/   Room + EncryptedSharedPreferences
└── voice/       SpeechRecognizer + TTS (Phase 3)
```

---

## Build Phases

| Phase | Status | Description |
|---|---|---|
| 1 — Foundation | ✅ Complete | Build system, theme, DB, encrypted storage, DI, navigation, stub UI |
| 2 — LLM Layer | ⏳ Next | Anthropic, OpenAI, Gemini, Ollama providers + ChatRepository |
| 3 — Voice | ⏳ Pending | SpeechRecognizer + TTS wrappers |
| 4 — Content Safety | ⏳ Pending | Banned words + LLM moderation |
| 5 — Kids UI | ⏳ Pending | Full Lottie animations, reward system |
| 6 — Admin Panel | ⏳ Pending | Full config, PIN change, usage controls |
| 7 — Polish | ⏳ Pending | Sound effects, usage timer, full test suite |

---

## Lottie Animations

Place these files in `app/src/main/res/raw/` (replace the placeholders):
- `mascot_idle.json` — owl resting, blinking
- `mascot_listening.json` — owl with animated sound waves
- `mascot_thinking.json` — owl with spinning gears / thought bubble
- `mascot_speaking.json` — owl with mouth movement / pulses

Recommended sources: LottieFiles.com (search "owl", "robot friend"). License must allow commercial use.

---

## Privacy

- **No analytics SDKs** in the children's UI
- **No personal data collected** from children (COPPA / India DPDP aware)
- API keys stored in Android Keystore via EncryptedSharedPreferences
- Conversation history stored locally only — never uploaded
- No ads, no external links in the kid-facing UI

---

## Contributing

This project is structured for phase-by-phase extension. Each phase has a clear boundary:
- Add new providers in `data/llm/` (implement `LlmProvider`)
- Add new screens in `ui/` with a matching ViewModel
- Extend `AppSettings` and `SettingsRepository` for new admin controls
