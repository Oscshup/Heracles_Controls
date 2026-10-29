# Heracles – quadruped robot dog (firmware)

Arduino Mega 2560 firmware for Heracles, a 12-servo quadruped controlled from an Android app over Bluetooth (HC-06).
Main sketch: `heracles_v1_bluetooth/heracles_v1_bluetooth.ino` (Arduino IDE requires the folder name to match the .ino name).

## Hardware
- Board: Arduino Mega 2560. Upload via Arduino IDE or `arduino-cli` with FQBN `arduino:avr:mega`.
- Servos: 12 × MG996R on pins 2–13.
- Bluetooth: HC-06 on Serial1 at 9600 baud. HC-06 TXD → pin 19 (RX1), HC-06 RXD → pin 18 (TX1) through a 1 kΩ / 2 kΩ voltage divider.
- USB Serial (Serial0, 9600 baud) is debug output only.
- Pins 20/21 (SDA/SCL) are reserved for an IMU (used in an earlier balance version, not in the current sketch).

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

## Behaviour
**Boot:** Serial + Serial1 at 9600 → wait 500 ms → flush Bluetooth buffer → snap to lay pose, attaching servos one at a time with 150 ms between (spreads inrush current) → flush again → wait for commands. The robot must never move after boot until a command arrives.

**Stand (`<S>`):** joint order top → middle → bottom. Within each joint group the REAR pair starts 3 s before the FRONT pair (`REAR_HEADSTART_MS = 3000`), otherwise the robot tips backwards.

**Lay down (`<D>`):** reverse order bottom → middle → top. FRONT pair leads, so the rear lowers last.

**Speed:** servos move 1° per step with `stepDelayMs = 50` (~5 % of MG996R full speed). Never use a single `servo.write(target)` jump for stand/lay transitions – it slams the chassis.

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
