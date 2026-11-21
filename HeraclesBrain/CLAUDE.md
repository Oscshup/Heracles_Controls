# Heracles – quadruped robot dog (firmware)

Arduino Mega 2560 firmware for Heracles, a 12-servo quadruped controlled from an Android app over Bluetooth (HC-06).
Main sketch: `heracles_v1_bluetooth/heracles_v1_bluetooth.ino` (Arduino IDE requires the folder name to match the .ino name).

## Hardware
- Board: Arduino Mega 2560. Upload via Arduino IDE or `arduino-cli` with FQBN `arduino:avr:mega`.
- Servos: 12 × MG996R on pins 2–13.
- Bluetooth: HC-06 on Serial1 at 9600 baud. HC-06 TXD → pin 19 (RX1), HC-06 RXD → pin 18 (TX1) through a 1 kΩ / 2 kΩ voltage divider.
- USB Serial (Serial0, 9600 baud) is debug output only.
- Pins 20/21 (SDA/SCL) are reserved for an IMU (used in an earlier balance version, not in the current sketch).
- Battery: 2S Li-ion (2 × 18650 ERARPOWER 3000 mAh, 7.4 V nominal, 8.4 V full) measured on A8 through a 10k/10k voltage divider (A8 sees half the battery voltage, max 4.2 V). `ADC_REF_V` (5.0) can be calibrated against a multimeter using the `Battery: x.xx V` Serial print.

## Servo layout
Index = position in all 12-element arrays.

| Leg | bottom | middle | top |
|---|---|---|---|
| FR (Front Right) | 0 (pin 2) | 1 (pin 3) | 2 (pin 4) |
| FL (Front Left)  | 3 (pin 5) | 4 (pin 6) | 5 (pin 7) |
| RR (Rear Right)  | 6 (pin 8) | 7 (pin 9) | 8 (pin 10) |
| RL (Rear Left)   | 9 (pin 11) | 10 (pin 12) | 11 (pin 13) |

## Poses (degrees)
**Lay down = start pose = power-off pose** (`layAngles`):

| Leg | bottom | middle | top |
|---|---|---|---|
| FR | 180 | 0 | 70 |
| FL | 0 | 145 | 100 |
| RR | 180 | 90 | 95 |
| RL | 0 | 130 | 100 |

**Stand** (`standAngles`):

| Leg | bottom | middle | top |
|---|---|---|---|
| FR | 100 | 10 | 70 |
| FL | 75 | 120 | 100 |
| RR | 95 | 110 | 90 |
| RL | 95 | 110 | 105 |

OPEN QUESTION: an earlier balance version used FR top 80, FL bottom 80, RL top 102. Do not change these values without the user confirming which set is correct. These angles are hand-calibrated on the physical robot; never "tidy up" or recompute them.

## Bluetooth protocol
Commands are framed: `<X>` where X is one character. Only a complete frame with exactly one character triggers an action; stray bytes outside a frame are ignored (protects against electrical noise).
- `<S>` → stand up
- `<D>` → sit / lay down
The Android app must send `bt.sendCommand("<$cmd>")`.

Robot → app (telemetry, same framing, sent on Serial1 every 3 s and immediately when the activity changes):
- `<B:72>` → battery percent (0–100). Not sent until the first measurement exists.
- `<A:SITTING>` / `<A:STANDING_UP>` / `<A:STANDING>` / `<A:SITTING_DOWN>` → what the robot is doing.
Used by the XREAL app (`HeraclesBluetooth.cs` in the Med5/Xreal Unity project). The Heraclesv1 controller app ignores incoming data.

**Battery measurement:** A8 is sampled every 100 ms, but only while the robot is lying still (SITTING) and has been for at least 5 s (`BATTERY_SETTLE_MS`). While standing or moving, the servos carry the weight and pull the voltage down, which made the number go up and down; now the last value is simply kept until the robot lies still again. Every 3 s the median of the samples is converted to percent with a Li-ion per-cell table (3.30 V = 0 %, 4.20 V = 100 %). Rises of at most 2 points (`BATTERY_MAX_RISE`) are ignored (voltage recovering after a movement), and a new percent is only shown once two 3-second medians in a row agree. After charging, restart the Arduino so it measures from scratch.

## Behaviour
**Boot:** Serial + Serial1 at 9600 → wait 500 ms → flush Bluetooth buffer → snap to lay pose, attaching servos one at a time with 150 ms between (spreads inrush current) → flush again → wait for commands. The robot must never move after boot until a command arrives.

**Stand (`<S>`):** joint order top → middle → bottom. Within each joint group the REAR pair starts 3 s before the FRONT pair (`REAR_HEADSTART_MS = 3000`), otherwise the robot tips backwards. The lay-pose snap before standing (12 × 150 ms + 1.5 s ≈ 3.3 s of no visible movement) only runs when the pose is unknown (`!poseKnown`); after boot or a sit-down the robot is already in `layAngles`, so it starts moving right away.

**Lay down (`<D>`):** reverse order bottom → middle → top. FRONT pair leads, so the rear lowers last.

**Speed:** servos move 1° per step. Standing up uses `stepDelayMs = 50` (~5 % of MG996R full speed); laying down uses `sitStepDelayMs = 25` (twice as fast, requested by the user). Never use a single `servo.write(target)` jump for stand/lay transitions – it slams the chassis.

**Power-off:** there is currently NO power-off routine. Procedure today: send `<D>`, wait for `>> SIT complete` on Serial, then cut power. Cutting power while standing makes the robot collapse.

## Known issues / constraints
- Brownouts: 12 MG996R can spike >20 A. If the Mega resets mid-motion it reruns `setup()` and snaps back to the lay pose. The fix is power (separate 5–6 V, 10 A+ servo supply, common ground, 1000–2200 µF cap), not code. Do not "fix" this symptom in software.
- Motion code is blocking (`delay()`), so commands are not read during a movement. A real emergency stop requires a non-blocking `millis()`-based rewrite.
- Gait commands (F/B/L/R), emergency stop (X) and IMU balance existed in earlier versions but are removed from the current sketch.

## Next planned change
Add a `<P>` power-off command: run the lay-down sequence, then `detach()` all servos and set `servosAttached = false`, `poseKnown = false`. Print `>> POWER-OFF SAFE` when done so the user knows it is safe to cut power.

## Working rules
- Keep Serial debug prints – the user tests with Serial Monitor at 9600.
- Comments may be in Danish or English; keep existing ones.
- Always make sure the sketch compiles (`arduino-cli compile --fqbn arduino:avr:mega heracles_v1_bluetooth`) before reporting done.
- Hardware can't be tested from here: after a change, tell the user exactly what to send and what they should see in Serial Monitor.
