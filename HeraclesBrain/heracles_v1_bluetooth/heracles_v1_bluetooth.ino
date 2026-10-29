// Heracles v1 – stand/sit via app (HC-06 Bluetooth, Arduino Mega)
// Samlet fra seneste version i chatten "Quadruped servo control with sequential positioning".
// Kommandoer fra appen skal sendes som rammer: <S> = stand, <D> = sit/læg ned.

#include <Servo.h>

const int servoPins[12] = {
  2, 3, 4,     // Front Right: bottom, middle, top
  5, 6, 7,     // Front Left:  bottom, middle, top
  8, 9, 10,    // Rear Right:  bottom, middle, top
  11, 12, 13   // Rear Left:   bottom, middle, top
};

const char* servoNames[12] = {
  "FR_bottom", "FR_middle", "FR_top",
  "FL_bottom", "FL_middle", "FL_top",
  "RR_bottom", "RR_middle", "RR_top",
  "RL_bottom", "RL_middle", "RL_top"
};

// LÆG NED / START / SLUK-position
const int layAngles[12] = {
  180, 0,   70,    // FR: bottom, middle, top
  0,   145, 100,   // FL: bottom, middle, top
  180, 90,  95,    // RR: bottom, middle, top
  0,   130, 100    // RL: bottom, middle, top
};

// STÅ-position
// TJEK: der findes to versioner i chatten. Denne er fra Bluetooth-versionen.
// Balance-versionen brugte FR top 80, FL bottom 80, RL top 102.
const int standAngles[12] = {
  100, 10,  70,    // FR: bottom, middle, top
  75,  120, 100,   // FL: bottom, middle, top
  95,  110, 90,    // RR: bottom, middle, top
  95,  110, 105    // RL: bottom, middle, top
};

// Ledgrupper delt i for/bag. Rækkefølge i hvert par: {Right, Left}
const int topRear[2]     = {8, 11};
const int topFront[2]    = {2, 5};
const int middleRear[2]  = {7, 10};
const int middleFront[2] = {1, 4};
const int bottomRear[2]  = {6, 9};
const int bottomFront[2] = {0, 3};

Servo servos[12];
int currentAngles[12];
int activeTargets[12];

const int stepDelayMs = 50;                    // ~5% af MG996R fuld fart
const unsigned long REAR_HEADSTART_MS = 3000;  // bagben leder med 3 sek
const int SNAP_STAGGER_MS = 150;               // pause mellem servoer ved snap

bool servosAttached = false;
bool isStanding = false;
bool poseKnown = false;

// Rammeprotokol: <X>. Kun en hel ramme udløser en handling,
// så elektrisk støj kan ikke få robotten til at bevæge sig.
const char FRAME_START = '<';
const char FRAME_END   = '>';
const int  MAX_FRAME   = 4;
char frameBuf[MAX_FRAME + 1];
int  frameLen = 0;
bool inFrame  = false;

// ---------- helpers ----------
void attachAll() {
  if (servosAttached) return;
  for (int i = 0; i < 12; i++) servos[i].attach(servoPins[i]);
  servosAttached = true;
}

void flushBluetooth() {
  while (Serial1.available() > 0) Serial1.read();
  inFrame = false;
  frameLen = 0;
}

bool stepGroupOnce(const int* group, int groupSize) {
  bool allDone = true;
  for (int i = 0; i < groupSize; i++) {
    int idx = group[i];
    int target = activeTargets[idx];
    if (currentAngles[idx] < target) {
      currentAngles[idx]++;
      servos[idx].write(currentAngles[idx]);
      allDone = false;
    } else if (currentAngles[idx] > target) {
      currentAngles[idx]--;
      servos[idx].write(currentAngles[idx]);
      allDone = false;
    }
  }
  return allDone;
}

void moveJointStaggered(const int lead[2], const int follow[2],
                        const int targets[12], const char* jointName,
                        unsigned long headstartMs) {
  Serial.print("=== "); Serial.print(jointName); Serial.println(" ===");
  for (int i = 0; i < 2; i++) {
    activeTargets[lead[i]]   = targets[lead[i]];
    activeTargets[follow[i]] = targets[follow[i]];
  }
  // Fase A: lead-parret bevæger sig alene
  unsigned long start = millis();
  while (millis() - start < headstartMs) {
    bool leadDone = stepGroupOnce(lead, 2);
    delay(stepDelayMs);
    if (leadDone) break;
  }
  // Fase B: follow-parret kommer med, begge kører til mål
  bool allDone = false;
  while (!allDone) {
    bool a = stepGroupOnce(lead, 2);
    bool b = stepGroupOnce(follow, 2);
    allDone = a && b;
    delay(stepDelayMs);
  }
  delay(500);
}

// Attacher én servo ad gangen for at sprede startstrømmen.
void snapToPose(const int pose[12]) {
  for (int i = 0; i < 12; i++) {
    if (!servosAttached) servos[i].attach(servoPins[i]);
    servos[i].write(pose[i]);
    currentAngles[i] = pose[i];
    activeTargets[i] = pose[i];
    delay(SNAP_STAGGER_MS);
  }
  servosAttached = true;
  poseKnown = true;
}

// ---------- behaviors ----------
void standUp() {
  Serial.println(">> STAND UP");
  if (!poseKnown || !isStanding) {
    snapToPose(layAngles);
    delay(1500);
  }
  // Rejs: top -> midt -> bund. Bagben leder forben med 3 sek mod at vælte bagover.
  moveJointStaggered(topRear,    topFront,    standAngles, "TOP",    REAR_HEADSTART_MS);
  moveJointStaggered(middleRear, middleFront, standAngles, "MIDDLE", REAR_HEADSTART_MS);
  moveJointStaggered(bottomRear, bottomFront, standAngles, "BOTTOM", REAR_HEADSTART_MS);
  isStanding = true;
  Serial.println(">> STAND complete");
}

void sitDown() {
  Serial.println(">> SIT / LAY DOWN");
  if (!poseKnown) {
    snapToPose(layAngles);
    isStanding = false;
    Serial.println(">> SIT (snapped, pose was unknown)");
    return;
  }
  attachAll();
  // Omvendt rækkefølge: bund -> midt -> top. Forben leder, så bagenden sænkes sidst.
  moveJointStaggered(bottomFront, bottomRear, layAngles, "BOTTOM", REAR_HEADSTART_MS);
  moveJointStaggered(middleFront, middleRear, layAngles, "MIDDLE", REAR_HEADSTART_MS);
  moveJointStaggered(topFront,    topRear,    layAngles, "TOP",    REAR_HEADSTART_MS);
  isStanding = false;
  Serial.println(">> SIT complete");
}

// ---------- command handling ----------
void handleCommand(char cmd) {
  Serial.print("Command: '"); Serial.print(cmd); Serial.println("'");
  switch (cmd) {
    case 'S': case 's': standUp(); break;
    case 'D': case 'd': sitDown(); break;
    default:
      Serial.print("Unknown command char: 0x");
      Serial.println((byte)cmd, HEX);
  }
}

void readBluetooth() {
  while (Serial1.available() > 0) {
    char c = Serial1.read();
    if (c == FRAME_START) { inFrame = true; frameLen = 0; continue; }
    if (!inFrame) {
      Serial.print("Stray byte ignored: 0x"); Serial.println((byte)c, HEX);
      continue;
    }
    if (c == FRAME_END) {
      inFrame = false;
      if (frameLen == 1) handleCommand(frameBuf[0]);
      else { Serial.print("Bad frame, length "); Serial.println(frameLen); }
      frameLen = 0;
      continue;
    }
    if (frameLen < MAX_FRAME) frameBuf[frameLen++] = c;
    else { inFrame = false; frameLen = 0; Serial.println("Frame overflow, discarded"); }
  }
}

// ---------- setup / loop ----------
void setup() {
  Serial.begin(9600);    // USB debug
  Serial1.begin(9600);   // HC-06 på pin 18 (TX1) / pin 19 (RX1)

  Serial.println("=== Heracles v1 (stand/sit via app) ===");
  Serial.println("Frame format: <S> = stand, <D> = sit");

  // Smid væk hvad HC-06 sendte under opstart.
  delay(500);
  flushBluetooth();

  // Start i sit/lay pose og hold den.
  Serial.println("Boot: holder sit-position...");
  snapToPose(layAngles);
  isStanding = false;

  flushBluetooth();
  Serial.println("Klar. Venter på kommandoer fra appen...");
}

void loop() {
  readBluetooth();
}
