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

const int stepDelayMs = 50;                    // rejse sig: ~5% af MG996R fuld fart
const int sitStepDelayMs = 25;                 // lægge sig: dobbelt så hurtigt som at rejse sig
const unsigned long REAR_HEADSTART_MS = 3000;  // bagben leder med 3 sek
const int SNAP_STAGGER_MS = 150;               // pause mellem servoer ved snap

bool servosAttached = false;
bool isStanding = false;
bool poseKnown = false;

// ---------- batteri (A8) ----------
// 2S Li-ion (2 × 18650, 7,4 V) gennem en spændingsdeler med 2 × 10k: A8 ser halvdelen af batterispændingen.
const int   BATTERY_PIN   = A8;
const float DIVIDER_RATIO = 2.0;   // (10k + 10k) / 10k
const float ADC_REF_V     = 5.0;   // Megaens 5 V. Kalibrér: sammenlign "Battery: x.xx V" i Serial Monitor med et multimeter
const int   BATTERY_CELLS = 2;
const unsigned long BATTERY_SAMPLE_MS = 100;   // én måling hvert 100 ms
const unsigned long TELEMETRY_MS      = 3000;  // median + rapport til appen hvert 3. sek
const unsigned long BATTERY_SETTLE_MS = 5000;  // vent efter en bevægelse, så spændingen når at rette sig
const int   BATTERY_MAX_RISE = 2;              // stigninger på højst 2 %-point ignoreres (spændingen der retter sig)
const int   MAX_SAMPLES   = 32;

// Li-ion hvilespænding pr. celle -> procent (Li-ion er ikke lineær, så der interpoleres i en tabel)
const int   CELL_POINTS = 11;
const float CELL_V[CELL_POINTS]   = {3.30, 3.55, 3.65, 3.70, 3.75, 3.80, 3.85, 3.92, 4.00, 4.10, 4.20};
const int   CELL_PCT[CELL_POINTS] = {0,    10,   20,   30,   40,   50,   60,   70,   80,   90,   100};

int batterySamples[MAX_SAMPLES];
int sampleCount = 0;
unsigned long lastSampleMs = 0;
unsigned long lastTelemetryMs = 0;
int shownPercent = -1;      // værdien appen får
int candidatePercent = -1;  // en ny værdi skal komme to gange i træk (6 sek) før den vises
unsigned long restingSinceMs = 0; // hvornår robotten sidst blev færdig med en bevægelse

// ---------- aktivitet (sendes til appen) ----------
enum Activity { ACT_SITTING, ACT_STANDING_UP, ACT_STANDING, ACT_SITTING_DOWN };
const char* activityNames[] = { "SITTING", "STANDING_UP", "STANDING", "SITTING_DOWN" };
Activity activity = ACT_SITTING;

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

// ---------- batteri + status til appen ----------
// Robot -> app bruger samme rammer: <B:72> = batteri 72 %, <A:STANDING> = hvad robotten laver.

int medianOf(const int* values, int n) {
  int sorted[MAX_SAMPLES];
  for (int i = 0; i < n; i++) {
    int v = values[i];
    int j = i - 1;
    while (j >= 0 && sorted[j] > v) { sorted[j + 1] = sorted[j]; j--; }
    sorted[j + 1] = v;
  }
  return (n % 2) ? sorted[n / 2] : (sorted[n / 2 - 1] + sorted[n / 2]) / 2;
}

int cellPercent(float cellV) {
  if (cellV <= CELL_V[0]) return 0;
  if (cellV >= CELL_V[CELL_POINTS - 1]) return 100;
  for (int i = 1; i < CELL_POINTS; i++) {
    if (cellV < CELL_V[i]) {
      float t = (cellV - CELL_V[i - 1]) / (CELL_V[i] - CELL_V[i - 1]);
      return (int)(CELL_PCT[i - 1] + t * (CELL_PCT[i] - CELL_PCT[i - 1]) + 0.5);
    }
  }
  return 100;
}

void sampleBattery() {
  if (millis() - lastSampleMs < BATTERY_SAMPLE_MS) return;
  lastSampleMs = millis();
  if (sampleCount < MAX_SAMPLES) batterySamples[sampleCount++] = analogRead(BATTERY_PIN);
}

// Median af målingerne fra de sidste 3 sek -> procent. Medianen fjerner enkelte spikes,
// og en ny procent skal ses to gange i træk før den vises, så tallet ikke hopper frem og tilbage.
void updateBatteryPercent() {
  if (sampleCount == 0) return;  // ingen nye målinger (robotten står op eller bevæger sig): behold sidste værdi
  int raw = medianOf(batterySamples, sampleCount);
  sampleCount = 0;
  float volts = raw * ADC_REF_V / 1023.0 * DIVIDER_RATIO;
  int pct = cellPercent(volts / BATTERY_CELLS);

  // Batteriet aflades kun mens robotten kører. En lille stigning er bare spændingen der retter sig
  // efter en bevægelse, så den ignoreres. Større stigninger (fx opladning) skal stadig ses to gange i træk.
  if (shownPercent >= 0 && pct > shownPercent && pct - shownPercent <= BATTERY_MAX_RISE) pct = shownPercent;

  int before = shownPercent;
  if (shownPercent < 0 || pct == candidatePercent) shownPercent = pct;
  candidatePercent = pct;

  if (shownPercent != before) {
    Serial.print("Battery: "); Serial.print(volts, 2);
    Serial.print(" V = "); Serial.print(shownPercent); Serial.println(" %");
  }
}

void sendTelemetry() {
  if (shownPercent >= 0) {
    Serial1.print("<B:"); Serial1.print(shownPercent); Serial1.print(">");
  }
  Serial1.print("<A:"); Serial1.print(activityNames[activity]); Serial1.print(">");
}

// Kaldes ofte – også inde i bevægelsesløkkerne, så appen får status mens robotten bevæger sig.
void telemetryTick() {
  // Batteriet måles kun når robotten ligger stille og har ligget i mindst 5 sek. Under bevægelse og mens den
  // står op trækker servoerne strøm (de bærer vægten), så spændingen er lavere og tallet ville gå op og ned.
  // Resten af tiden bliver den sidste værdi stående.
  bool resting = activity == ACT_SITTING && millis() - restingSinceMs >= BATTERY_SETTLE_MS;
  if (resting) sampleBattery();
  if (millis() - lastTelemetryMs >= TELEMETRY_MS) {
    lastTelemetryMs = millis();
    updateBatteryPercent();
    sendTelemetry();
  }
}

void setActivity(Activity a) {
  activity = a;
  if (a == ACT_SITTING) restingSinceMs = millis();  // ventetiden før næste måling starter nu
  else sampleCount = 0;                             // smid målinger fra en ufærdig periode væk
  Serial.print("Activity: "); Serial.println(activityNames[a]);
  sendTelemetry();  // send med det samme, så appen ikke venter op til 3 sek
}

// Første batterimåling ved opstart, så appen har et tal med det samme
void primeBattery() {
  for (int i = 0; i < MAX_SAMPLES; i++) {
    batterySamples[i] = analogRead(BATTERY_PIN);
    delay(5);
  }
  sampleCount = MAX_SAMPLES;
  updateBatteryPercent();
  lastTelemetryMs = millis();
  restingSinceMs = millis();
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
                        unsigned long headstartMs, int stepMs) {
  Serial.print("=== "); Serial.print(jointName); Serial.println(" ===");
  for (int i = 0; i < 2; i++) {
    activeTargets[lead[i]]   = targets[lead[i]];
    activeTargets[follow[i]] = targets[follow[i]];
  }
  // Fase A: lead-parret bevæger sig alene
  unsigned long start = millis();
  while (millis() - start < headstartMs) {
    bool leadDone = stepGroupOnce(lead, 2);
    delay(stepMs);
    telemetryTick();
    if (leadDone) break;
  }
  // Fase B: follow-parret kommer med, begge kører til mål
  bool allDone = false;
  while (!allDone) {
    bool a = stepGroupOnce(lead, 2);
    bool b = stepGroupOnce(follow, 2);
    allDone = a && b;
    delay(stepMs);
    telemetryTick();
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
  setActivity(ACT_STANDING_UP);
  // Kun snap når positionen er ukendt. Efter opstart eller sitDown() ligger robotten allerede
  // i layAngles (currentAngles passer), så et snap gav bare ~3,3 sek ventetid uden bevægelse.
  if (!poseKnown) {
    snapToPose(layAngles);
    delay(1500);
  }
  attachAll();
  // Rejs: top -> midt -> bund. Bagben leder forben med 3 sek mod at vælte bagover.
  moveJointStaggered(topRear,    topFront,    standAngles, "TOP",    REAR_HEADSTART_MS, stepDelayMs);
  moveJointStaggered(middleRear, middleFront, standAngles, "MIDDLE", REAR_HEADSTART_MS, stepDelayMs);
  moveJointStaggered(bottomRear, bottomFront, standAngles, "BOTTOM", REAR_HEADSTART_MS, stepDelayMs);
  isStanding = true;
  Serial.println(">> STAND complete");
  setActivity(ACT_STANDING);
}

void sitDown() {
  Serial.println(">> SIT / LAY DOWN");
  setActivity(ACT_SITTING_DOWN);
  if (!poseKnown) {
    snapToPose(layAngles);
    isStanding = false;
    Serial.println(">> SIT (snapped, pose was unknown)");
    setActivity(ACT_SITTING);
    return;
  }
  attachAll();
  // Omvendt rækkefølge: bund -> midt -> top. Forben leder, så bagenden sænkes sidst.
  moveJointStaggered(bottomFront, bottomRear, layAngles, "BOTTOM", REAR_HEADSTART_MS, sitStepDelayMs);
  moveJointStaggered(middleFront, middleRear, layAngles, "MIDDLE", REAR_HEADSTART_MS, sitStepDelayMs);
  moveJointStaggered(topFront,    topRear,    layAngles, "TOP",    REAR_HEADSTART_MS, sitStepDelayMs);
  isStanding = false;
  Serial.println(">> SIT complete");
  setActivity(ACT_SITTING);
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
  activity = ACT_SITTING;

  primeBattery();
  flushBluetooth();
  Serial.println("Klar. Venter på kommandoer fra appen...");
}

void loop() {
  readBluetooth();
  telemetryTick();
}
