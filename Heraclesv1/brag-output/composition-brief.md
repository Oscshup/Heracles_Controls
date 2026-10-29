# Hyperframes Composition Brief: HERACLES

## Objective
Create a short launch-style brag video for HERACLES, the Jetpack Compose robot-dog controller.

## Output
- Composition directory: `brag-output/composition/`
- Rendered video: `brag-output/brag.mp4`
- Format: landscape — 1920x1080
- Duration: 22.0 seconds

## Source Material
- Project root: `D:\AndroidStudioProjects\Heracles_Controls\Heraclesv1` (Android / Jetpack Compose — no index.html)
- Primary files read: `ui/screens/ControlScreen.kt`, `LinkScreen.kt`, `LaboursScreen.kt`, `StatusScreen.kt`, `ui/HeraclesApp.kt`, `control/DogAvatar.kt`, `control/Joystick.kt`, `control/HeraclesState.kt`, `ui/theme/Color.kt`, `ui/theme/Type.kt`, `BluetoothController.kt`, plus the Claude Design source `Heracles Control.dc.html` (1b HUD, 1c twin-stick, 1d pairing)
- Product name: HERACLES
- Tagline / strongest claim: a Greek-demigod UI for a robot dog whose entire command set is single characters (`<F> <B> <L> <R> <X> <S> <T> <D> <Z>`)
- Key UI to recreate: the twin-stick Control screen (two bronze joysticks, the top-down dog on its heading ring that walks with the left stick and turns its face to where the right stick points, gait selector), the "Summon Heracles" Link screen (orb Awakening… → Linked), and the four Posture cards ("sends <S>")
- Copy that must appear verbatim:
  - HERACLES
  - QUADRUPED · MK II
  - Summon Heracles
  - Awakening… / Linked / HERACLES-01 · channel open
  - Failsafe armed — If the link drops, Heracles halts within 200 ms and holds its stance.
  - TRANSLATE · … m/s / POINT TO TURN · 090°
  - Stand · Walk · Trot · Bound
  - Postures — Stand / Sit / Lay down / Rest — sends <S> / <T> / <D> / <Z>
  - Every command a demigod needs.
  - Built with Jetpack Compose · Android

## Creative Direction
- Tone preset: cinematic
- Creative direction: mythic Greek-epic trailer for a hobby Bluetooth robot dog — played dead straight, undercut by the one-keystroke protocol
- Interpretation: big bronze Cinzel type and confident reveals with generous holds; UI scenes stay clean and legible inside a landscape phone; humor comes only from the contrast between the epic framing and `<F>`.
- Angle: The app dresses a hobby HC-06 robot dog as a demigod. Play the epic title straight, show the genuinely slick twin-stick UI doing its job (summon → drive → posture), then reveal the whole command set is nine single characters in angle brackets.
- Hook: navy HUD stage, "QUADRUPED · MK II" overline, then the bronze Cinzel wordmark "HERACLES" slams in with a bell (~1.09s).
- Outro / punchline: "Every command a demigod needs." → `<F> <B> <L> <R> <X>   <S> <T> <D> <Z>` → HERACLES end card, "Built with Jetpack Compose · Android".
- Avoid:
  - Generic SaaS language
  - Abstract filler visuals
  - Unrelated visual redesign (stay on the app's bronze-on-navy Material 3 look)

## Visual Identity
- Background: #0A1120 / surface #0B1224; HUD radial glow #152341 → #080D18; faint dot grid #17233D
- Text: #E6EBF5 (primary), #A2B0CC (secondary), #8394B4 (captions — used instead of the app's #5F6F8F wherever text must pass AA contrast)
- Accent: #E0B15C bronze; knob gradient → #A87C34; container #4A3712 / on-container #F7E2B4; outlines #22314F / #2B3B5E / #33436A
- Display font: Cinzel 600/700 (Google Fonts)
- Body font: IBM Plex Sans 400/500/600; IBM Plex Mono 400/500 for numerics and the protocol; Material Symbols Rounded for the app's icons (same as the design source)
- Visual references from the project: bronze corner brackets + radial HUD glow (design 1b), twin-stick layout + dog avatar geometry (ControlScreen/DogAvatar), nav rail with bronze selection pill (HeraclesApp), orb + pulse rings (LinkScreen), posture cards (LaboursScreen)

## Storyboard
Use the storyboard in `brag-output/brag-plan.md` as the creative contract.

Scene summary:
1. The Title — 0.00–3.27s — "QUADRUPED · MK II", HERACLES wordmark slam
2. Summon Heracles — 3.27–7.09s — phone rises; tap collar row; Awakening… → Linked; caption "Summon the collar."
3. Drive It — 7.09–13.11s — rail moves to Control; left knob up → dog walks forward; right knob right → dog's face points 090° (beat-locked 8.74s); gait Walk → Trot; captions "Left stick walks." → "Right stick points."
4. Postures — 13.11–17.05s — rail moves to Labours; 4 cards on beats 13.64/14.20/14.73/15.29; tap Stand; caption "Command a posture."
5. The Truth — 17.05–22.00s — "Every command a demigod needs."; protocol lands beat-locked 17.47s; end card beat-locked 19.66s

(Final timing: the Scene 4/5 boundary moved to 17.05s so all four posture cards hold ~1.5s fully visible, and the total grew from 21.5s to 22.0s so the end-card tagline gets its full reading hold.)

## Audio
- Audio role: cinematic support
- Audio arc: steady bed from 0; bell on the title; tactile UI sounds through the demo; quick key ticks on the punchline; bell on the end card ringing over the music fade
- Music: `happy-beats-business-moves-vol-12-by-ende-dot-app.mp3`, trimmed to 22.0s with a 0.25s fade-in and 1.4s fade-out baked in with ffmpeg (`assets/music/heracles-bed.wav`)
- Music treatment: bed at 0.34; fade under the end card
- Music cue guidance: bundled preset `~/.claude/skills/brag/assets/music/cues/happy-beats-business-moves-vol-12-by-ende-dot-app.music-cues.json` (109.96 BPM). Strong-cue locks: 8.74s, 17.47s, 19.66s. Beat grid for posture cards: 13.64 / 14.20 / 14.73 / 15.29.
- Audio-reactive treatment: subtle — per-frame RMS extracted from the bed with ffmpeg `astats` at 10 Hz and baked into seek-safe opacity keyframes on the wordmark glow core and the HUD warmth layer. (The hyperframes-creative extraction helper is not installed here, so extraction is done locally with ffmpeg.)
- Audio-coupled moments:
  - Title slam — bell
  - Collar row tap — click; Linked — soft bong
  - Rail navigation — soft rollover accent
  - Dog walking — three quiet footsteps
  - Gait change — switch tick
  - Posture cards — card slide on first and last; tap on Stand — click
  - Protocol tokens — nine quiet keypresses as they land
  - End card — heavy bell over the music fade
- SFX selection guidance: prefer low/medium HF-risk files from `sfx-analysis.md`; everything motion-matched at the visual start; SFX 0.35–0.75
- SFX analysis guidance: `~/.claude/skills/brag/assets/sfx/sfx-analysis.md`
- Exact SFX choice: chosen after the animation timings below exist
- Audio files: copied into `brag-output/composition/assets/`

## Hyperframes Instructions
The Hyperframes domain skills (`hyperframes-core`, `-animation`, `-creative`, `-keyframes`, `-cli`) are not installed in this environment, and installing them would modify the user's persistent `~/.claude` skill configuration, so this build follows the inline `hyperframes docs` topics (data-attributes, compositions, gsap, rendering, troubleshooting), the scaffold's `CLAUDE.md` rules, and uses `hyperframes check` as the gate:
- One paused root timeline registered on `window.__timelines["main"]`; absolute positions only.
- Timed layers use `class="clip"` + `data-start` + `data-duration`.
- Animate only transform/opacity-class properties (opacity, x, y, scale, rotation); state changes (Awakening → Linked, selected rail item, selected card) are stacked layers cross-faded by opacity.
- Deterministic only: no Date.now, no Math.random, no fetch; the RMS array is inlined.
- Finite repeats only (no `repeat: -1`).
- Show real app UI; keep every read above the reading floor; stay at 21.5s.
- Run `npx hyperframes check` before render.
