# Brag Plan: HERACLES

## What is this app?
HERACLES is a landscape Android (Jetpack Compose) controller for a hobby quadruped robot dog: you summon it over Bluetooth, drive it with two joysticks while a little bronze dog walks and turns on screen, and snap it into postures — all dressed in Greek-epic bronze-on-navy as if you were commanding a demigod.

## The angle
The app treats a Bluetooth hobby robot dog like a mythic demigod — Cinzel wordmark, "QUADRUPED · MK II", "Summon Heracles", a "Labours" tab. The video plays that grandeur completely straight as an epic product trailer, shows the genuinely slick twin-stick UI doing its thing, then lands the true, dry punchline straight from the firmware: every legendary move is a single character in angle brackets — `<F>`, `<S>`, `<D>` — written to an HC-06 serial module. It is specific to this project because the protocol is literally printed on the app's own posture cards ("sends <S>").

## Hook (first 2-3 seconds)
Deep navy, bronze HUD corner brackets. Mono overline "QUADRUPED · MK II" fades up, then the bronze Cinzel wordmark "HERACLES" slams in with a bronze glow and a deep bell. One word, huge, gold — it reads as an epic title card and earns the next 18 seconds.

## Key moments (the middle)
- "Summon Heracles": a tap on the collar row, the orb's rings pulse "Awakening…", then it flips to bronze "Linked · channel open".
- The twin-stick Control screen: the left knob pushes up and the top-down dog visibly walks forward, paws padding; the right knob points right and the dog's face swings to point that way while the bronze heading tick rotates to 090°.
- Four posture cards — Stand, Sit, Lay down, Rest — land one by one, each showing the command it sends; Stand gets tapped and lights bronze.

## Outro / punchline
"Every command a demigod needs." → the whole protocol lands in bronze mono: `<F> <B> <L> <R> <X>   <S> <T> <D> <Z>`. Nine characters. Then the end card: HERACLES wordmark, "Built with Jetpack Compose · Android".

## User flow worth showing
Connect the collar (Summon Heracles → Linked) → drive with twin sticks (dog walks forward, face points where you aim) → command a posture (tap Stand, it sends <S>).

## Tone
- Preset: cinematic
- Creative direction: mythic Greek-epic trailer for a hobby Bluetooth robot dog — played dead straight, undercut by the one-keystroke protocol
- Interpretation: big bronze serif type and confident, dramatic reveals with generous holds; UI scenes stay clean and legible; the humor is never winked at — the contrast between the epic framing and `<F>` does the work.

## Format: landscape — 1920x1080
## Duration: 22.0s

## Visual identity (from the project)
- Background: #0A1120 (background), #0B1224 (surface), HUD radial glow #152341 → #080D18
- Accent: #E0B15C bronze (primary); #A87C34 knob gradient end; #4A3712 bronze container; #F7E2B4 on-container
- Text: #E6EBF5 (onSurface); #A2B0CC (onSurfaceVariant); #8394B4 HUD captions
- Display font: Cinzel 700 (wordmark, headlines)
- Body font: IBM Plex Sans; numerics and the protocol in IBM Plex Mono
- Strongest visual element: the bronze Cinzel "HERACLES" wordmark, and the twin bronze joystick knobs flanking the walking top-down dog on its heading ring

## Share copy (draft)
I built HERACLES: a robot-dog controller with the UI of a Greek demigod and a command set that fits on one line. <F> is for forward.

## Audio direction
- Role: cinematic support
- Music: happy-beats-business-moves-vol-12-by-ende-dot-app.mp3 (steady and clean, ~110 BPM)
- Music treatment: start with the track at 0, bed around 0.34, gentle lift into the punchline, fade out under the end card (last ~1.3s); let the final bell ring over the fade
- Music cue guidance: bundled preset read (`assets/music/cues/happy-beats-business-moves-vol-12-by-ende-dot-app.music-cues.json`, 109.96 BPM). Strong cues to target: 8.74s (dog's face points on the right stick), 17.47s (protocol tokens land), 19.66s (end-card wordmark). Beat-grid window for the posture cards: 13.64 / 14.20 / 14.73 / 15.29 — reveal fast, then hold all four ≥1.5s.
- Audio-reactive treatment: subtle; music RMS/bass gently breathes the bronze wordmark glow and the HUD radial warmth. No waveform or equalizer visuals.
- SFX posture: moderate, motion-matched, cinematic restraint
- Audio-coupled moments: wordmark bell; tap click on the collar row + soft confirm when "Linked" lands; a few soft footsteps while the dog walks; switch tick on the gait change; card lands as postures arrive; tap on Stand; quiet key ticks as the protocol lands; final bell on the end card
- Restraint rule: no stacked hits, nothing harsh under the UI scenes, footsteps quiet and few; don't score every card.

## Storyboard

### Scene 1 — The Title — 3.27s (0.00–3.27)
Deep navy with a bronze radial HUD glow and the two bronze corner brackets from the HUD design. Overline "QUADRUPED · MK II" (IBM Plex Mono, muted, letter-spaced) fades up; at ~1.09s the Cinzel wordmark "HERACLES" slams in (scale-down + bronze glow) and holds.
Sequential/interaction: none
Audio intent: set epic stakes — one deep bell on the slam
Audio-coupled idea: wordmark slam → bell
Music: steady bed begins
Transition mood: dramatic → Scene 2

### Scene 2 — Summon Heracles — 3.82s (3.27–7.09)
Recreate the Link screen inside a landscape phone frame: "Summon Heracles" (Cinzel), subtitle "Bluetooth Classic · HC-06 collar", the orb with pulsing rings, the paired-collar row "HERACLES-01 · HC-06". A tap lands on the collar row → the orb shows "Awakening…" with pulsing rings → flips to bronze "Linked" / "HERACLES-01 · channel open".
Sequential/interaction: yes — simulated tap on the collar row; state change Awakening… → Linked
Audio intent: small tactile click, then a satisfying soft confirm
Audio-coupled idea: tap click; soft chime when "Linked" lands
Transition mood: clean slide → Scene 3

### Scene 3 — Drive It — 6.02s (7.09–13.11)
Recreate the twin-stick Control screen (nav rail; left stick with bronze knob; center heading ring with the top-down dog; right stick with navigation knob; gait selector Stand/Walk/Trot/Bound; "Linked" pill). The left knob pushes up: the dog slides forward, paws padding; caption "TRANSLATE · 1.20 m/s". Then the right knob points right: the dog's face swings to 090° and the bronze heading tick follows; caption "POINT TO TURN · 090°". Gait selector moves Walk → Trot. Small cinematic caption: "Left stick walks." → "Right stick points."
Sequential/interaction: yes — two simulated joystick drags; one gait tap
Audio intent: grounded and physical — the dog feels real
Audio-coupled idea: a few soft footsteps while it walks; switch tick on the gait change
Transition mood: clean slide → Scene 4

### Scene 4 — Postures — 3.94s (13.11–17.05)
Four posture cards (Stand · Sit · Lay down · Rest) with their icons land one by one, each labelled with the command it sends: sends <S> · <T> · <D> · <Z>. Then Stand is tapped and lights bronze.
Sequential/interaction: yes — 4 cards on consecutive beats (13.64, 14.20, 14.73, 15.29), full set holds ≥1.5s; tap on Stand
Audio intent: tidy and tactile
Audio-coupled idea: card-place on the first and last card; tap click on Stand
Transition mood: dramatic → Scene 5

### Scene 5 — The Truth — 4.95s (17.05–22.00)
Back to the epic stage. Cinzel line "Every command a demigod needs." then, beat-locked at 17.47s, the protocol lands left to right in bronze IBM Plex Mono: `<F> <B> <L> <R> <X>` then `<S> <T> <D> <Z>`. Hold the full row. At 19.66s the end card: HERACLES wordmark + "Built with Jetpack Compose · Android". Music fades under the final bell.
Sequential/interaction: yes — tokens land quickly left to right, then the full row holds ≥1.5s
Audio intent: dry comic landing, then a proud close
Audio-coupled idea: quiet key ticks on a few tokens; bell on the end card
Transition mood: dramatic → end

**Music mood for this video:** cinematic
**Audio summary:** a steady bed carries a bell-opened epic title into tactile UI demos (click, confirm, soft footsteps, card lands), lifts into a dry keystroke punchline, and fades under a final bell.
