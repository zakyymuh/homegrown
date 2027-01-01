# Video editor: brainstorm draft

> **Status: not final.** This is a brainstorm. Nothing is decided until the open questions at the bottom are answered. Pick it up from there.

## What it is

A small Android video editor for my own phone. The main job is making Instagram Stories. It's a fourth app in this repo, next to papacti, Daily and Motor.

## Must-have features

| Feature | Notes |
|---|---|
| **HD export** | 1080p, hardware encoder (H.264/HEVC). The most important feature. |
| **Crop** | Drag-handle crop box over the preview. |
| **Rotate** | 90° steps at least. |
| **Ratio for Instagram Story** | 9:16 (1080×1920). Other ratios (1:1, 4:5) can come later. |
| **Text** | Add text on top of the video: move it, resize it, pick a color and font. |
| **Adjust sound** | Volume of the clip's own audio (louder, quieter, mute). |
| **Auto captions (speech → text)** | Turn what I say in the video into timed captions, burned into the export. English and Indonesian (English for reach, Indonesian for selling). |

## Auto captions

The biggest feature on the list. It's roughly as much work as all the others together.

**Flow:** pick a video → *Generate captions* → speech is turned into text with timestamps → I fix wrong words in a list (text + start/end time) → style them (font, color, box, position) → they're burned in at export.

**How speech → text could work** (not decided, see open questions):

| Option | Good | Bad |
|---|---|---|
| **On-device Whisper (whisper.cpp)** (leaning this way) | Free, offline, private, handles English + Indonesian, gives timestamps | Model download ~75–500 MB depending on size, slower on the phone, needs native (NDK) code built in CI |
| **Cloud speech API** (e.g. a hosted Whisper) | Fast, accurate, tiny app | Needs internet and an API key, costs a little per minute, video audio leaves the phone |
| Android's built-in `SpeechRecognizer` | Nothing to download | Made for live mic input, not files. Timestamps and Indonesian support are unreliable. Probably a dead end. |

**How it fits the build:**
- Extract the audio from the video and convert it to 16 kHz mono (what Whisper wants). Media3 can do this.
- Caption segments `(text, startMs, endMs)` and the rule "which caption shows at time t" live in `:core`, as pure Kotlin, and are unit-tested.
- At export, one Media3 `TextOverlay` whose text changes with the presentation time draws the current caption.
- Optional extra: export a `.srt` file too.

**Extra risks:**
- Whisper running on the phone: a 1-minute clip might take anywhere from ~10 s to a minute or more, depending on model size and phone. Test it on my phone early.
- The NDK build in CI makes the build slower and more complex than papacti's.
- Mixed English/Indonesian in one clip may confuse the language detection. A language picker would help.

## Not in scope (for now)

- iPhone, or other users. **Android only, just me.**
- Timeline, trim, multiple clips, undo, music, filters, stickers. All of these could come later.
- Saved projects. You open a video, edit it and save it to the gallery. No database.

## How it's built (same as papacti)

- **New module `:editor`**, package e.g. `dev.zakyymuh.editor`. It reuses `:ui` (Fresh theme, Inter font, cards).
- **Rules in `:core`, as pure Kotlin, unit-tested in CI**: crop rectangle, the 9:16 fit, text position stored as a fraction of the frame, rotation and volume values. This makes the preview and the export agree on where things are.
- **Media3** does the video work:
  - ExoPlayer for the preview
  - Transformer for the export: `Crop`, `ScaleAndRotateTransformation`, `Presentation.createForAspectRatio(9/16f)`, `TextOverlay` / `OverlayEffect`, and an audio processor for volume
- **UI**: Jetpack Compose.
- **CI**: add `:editor:assembleDebug`, an `editor-debug-apk` upload step, and `editor` in the signing-key check loop. It's signed with the same `app/debug.keystore`.
- **Install**: push, wait for CI, download the APK, `adb install -r`.

## Avoid

- **FFmpeg-kit**: retired in 2025, so I'd have to maintain the binaries myself.
- **Web app / ffmpeg.wasm**: HD export is too slow on a phone.
- **Flutter / React Native**: the video plugins are too thin for text overlays.

## Known risks

1. **Preview has to match the export.** Text and crop must land in the same place in the exported file. That's why the math lives in `:core` and is tested.
2. **HDR footage.** Phones often record 10-bit HDR, and without tone-mapping the export looks washed-out on Instagram. Media3 has an HDR mode setting. Test it on the phone.
3. **CI can't test the export.** There's no device or hardware encoder on the runner, so the video only gets checked on the phone. Expect a few build-on-phone rounds.
4. **APK size**: Media3 adds a few MB. That's fine.

## Rough size

| Version | Code | Sessions | Tokens (guess) |
|---|---|---|---|
| Bare MVP: pick, apply presets, export | ~800–1,500 lines | 2–3 | ~0.5–1M |
| Full must-have list, decent UI, no captions | ~2,500 lines | 5–7 | ~2–4M |
| **Full list + auto captions** (the target now) | ~4,000–5,000 lines + native Whisper | 9–13 | ~5–8M |
| Polished: timeline, trim, multi-clip, undo | 8k+ lines | many | 10M+ |

## Open questions (continue here)

0. **Captions: on-device Whisper or a cloud API?** (Leaning on-device. If yes: which model size, small/fast or bigger/more accurate?)
1. **Starting point:** one clip I just filmed, or several clips joined into one Story?
2. App name and icon.
3. Text: how many fonts? Background box behind the text? Should text show for the whole video or only part of it?
4. Sound: volume only, or also add music or a voice-over later?
5. Where exports go: the gallery folder name, and whether to open Instagram's share sheet straight after export.
6. Should it link to Hookbook, so a script's on-screen text drops straight into the video?
7. Caption style: one line of a few words at a time (TikTok style, possibly word-by-word highlight), or full sentences?
8. Build order: ship the editor without captions first, then add captions as a second step? (Probably yes.)
