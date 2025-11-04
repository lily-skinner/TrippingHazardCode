#include <WiFi101.h>
#include <ArduinoJson.h>

// Feather M0 WiFi (WINC1500) pins
const int WINC_CS  = 8, WINC_IRQ = 7, WINC_RST = 4, WINC_EN = 2;

const int FL_PWM = 6,  FL_DIR = 5;  // Front Left Motor
const int FR_PWM = 9, FR_DIR = 10;  // Front Right Motor
const int BL_PWM = 18, BL_DIR = 19; // Back Left Motor
const int BR_PWM = 11, BR_DIR = 12; // Back Right Motor
char lastMotionCmd = 'x';           // Stores the last direction command (e.g., 'f' for forward)

const int TRIG_PIN = 0;
const int ECHO_PIN = 1;
const int stopThreshold = 15;

const int PIN_IR_LEFT_DIGITAL = A0; // Left IR sensor digital output pin
const int PIN_IR_LEFT_ANALOG = A1; // Left IR sensor analog output pin
const int PIN_IR_RIGHT_DIGITAL = A2; // Right IR sensor digital output pin
const int PIN_IR_RIGHT_ANALOG = A3; // Right IR sensor analog output pin

// Sensor reading placeholders
int irLeftDigital = 0;
int irRightDigital = 0;
int irLeftAnalog = 0;
int irRightAnalog = 0;

bool emergencyStopTrigered = false;

const char ssid[] = "FeatherAP";
const char pass[] = "psEJdNzZ";     // >= 8 chars for WPA2
WiFiServer server(80);

// --------- Utility: IPAddress -> "A.B.C.D" -----
String ipToString(const IPAddress& ip) {
  return String(ip[0]) + "." + String(ip[1]) + "." + String(ip[2]) + "." + String(ip[3]);
}

// --- Setup Function for Each Motor ---
// Configures the direction and PWM pins for a motor
void setupMotor(int pwm, int dir) {
  pinMode(pwm, OUTPUT);  // Set PWM pin as output
  pinMode(dir, OUTPUT);  // Set direction pin as output
}

// --- Function to Stop All Motors ---
void stopAllMotors() {
  setMotor(FL_PWM, FL_DIR, 0, false);
  setMotor(FR_PWM, FR_DIR, 0, true);
  setMotor(BL_PWM, BL_DIR, 0, false);
  setMotor(BR_PWM, BR_DIR, 0, true);
}

// --- Function to Drive a Motor ---
// 'speed' determines how fast, 'forward' determines direction
void setMotor(int pwm, int dir, int speed, bool forward) {
  digitalWrite(dir, forward ? HIGH : LOW);  // Set direction
  analogWrite(pwm, speed);                  // Set speed using PWM
}

// Due to the different orientations of the motors, relative direction is opposite for the different sides
// Front Left forward: false
// Front Right forward: true
// Rear Left forward: false
// Read Right forward: true

void moveForward() {
  int motorSpeed = 100;
  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
}

void moveBackwards() {
  int motorSpeed = 100;
  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
}

void moveLeft() {
  int motorSpeed = 120;
  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
}

void moveRight() {
  int motorSpeed = 120;
  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
}

void moveLeftSpot(int motorSpeed) {
  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
}

void moveRightSpot(int motorSpeed) {
  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
}

void lightRight() {
  int motorSpeedFast = 120;
  int motorSpeedSlow = 80;
  setMotor(FL_PWM, FL_DIR, motorSpeedFast, false);
  setMotor(FR_PWM, FR_DIR, motorSpeedSlow, true);
  setMotor(BL_PWM, BL_DIR, motorSpeedFast, false);
  setMotor(BR_PWM, BR_DIR, motorSpeedSlow, true);
}

void lightLeft() {
  int motorSpeedFast = 120;
  int motorSpeedSlow = 80;
  setMotor(FL_PWM, FL_DIR, motorSpeedSlow, false);
  setMotor(FR_PWM, FR_DIR, motorSpeedFast, true);
  setMotor(BL_PWM, BL_DIR, motorSpeedSlow, false);
  setMotor(BR_PWM, BR_DIR, motorSpeedFast, true);
}

void setup() {
  Serial.begin(115200);
  // DO NOT block on while(!Serial); we want it to run even without a PC attached

  WiFi.setPins(WINC_CS, WINC_IRQ, WINC_RST, WINC_EN);

  if (WiFi.status() == WL_NO_SHIELD) {
    Serial.println("WINC1500 not detected"); while (1) {}
  }

  Serial.print("FW: "); Serial.println(WiFi.firmwareVersion());

  Serial.println("Starting AP…");
  int s = WiFi.beginAP(ssid, pass, 6);            // WPA2, ch 6
  if (s != WL_AP_LISTENING) {
    Serial.print("WPA2 AP failed ("); Serial.print(s); Serial.println("). Trying OPEN…");
    s = WiFi.beginAP(ssid, 6);                    // OPEN AP fallback
    if (s != WL_AP_LISTENING) { Serial.println("AP failed"); while (1) {} }
  }

  delay(8000); // let AP + DHCP come up

  Serial.print("AP IP: "); Serial.println(ipToString(WiFi.localIP())); // usually 192.168.1.1
  server.begin();

  // Initialize all four motors
  setupMotor(FL_PWM, FL_DIR);
  setupMotor(FR_PWM, FR_DIR);
  setupMotor(BL_PWM, BL_DIR);
  setupMotor(BR_PWM, BR_DIR);

  // Stop all motors initially
  stopAllMotors();

  // Ultrasound sensor pins
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);

  pinMode(PIN_IR_LEFT_DIGITAL, INPUT);
  pinMode(PIN_IR_RIGHT_DIGITAL, INPUT);
  pinMode(PIN_IR_LEFT_ANALOG, INPUT);
  pinMode(PIN_IR_RIGHT_ANALOG, INPUT);
}

void serve(WiFiClient& c){
  c.setTimeout(1500);
  String rl=c.readStringUntil('\n');        // "GET /path?query HTTP/1.1"
  int sp1=rl.indexOf(' '), sp2=rl.indexOf(' ',sp1+1);
  String uri=(sp1>0&&sp2>sp1)?rl.substring(sp1+1,sp2):"/";
  int q=uri.indexOf('?'); String pth=(q>=0)?uri.substring(0,q):uri; String qry=(q>=0)?uri.substring(q+1):"";
  while(true){ String h=c.readStringUntil('\n'); if(h.length()==0||h=="\r") break; } // headers
  route(c,pth,qry);
}

void route(WiFiClient& c,const String& path,const String& q){
  if(path=="/"||path=="") { handleRoot(c); return; }
  if(path=="/forward")    { handleForward(c); return; }
  if(path=="/backwards")  { handleBackwards(c); return; }
  if(path=="/left")       { handleLeft(c); return; }
  if(path=="/right")      { handleRight(c); return; }
  if(path=="/leftSpot")   { handleLeftSpot(c); return; }
  if(path=="/rightSpot")  { handleRightSpot(c); return; }
  if(path=="/stop")       { handleStop(c); return; }
  if(path=="/status")     { handleStatus(c); return; }
  if(path=="/lightRight") { handleLightRight(c); return; }
  if(path=="/lightLeft")  { handleLightLeft(c); return; }
  // sendText(c,"404\n");
}

void handleRoot(WiFiClient& client){
  // Minimal well-formed HTTP response
  const char body[] = "Initial Page";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleForward(WiFiClient& client){
  emergencyStopTrigered = false;
  moveForward();
  const char body[] = "Moving Forward";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleBackwards(WiFiClient& client){
  emergencyStopTrigered = false;
  moveBackwards();
  const char body[] = "Moving Backwards";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleRight(WiFiClient& client){
  emergencyStopTrigered = false;
  moveRight();
  const char body[] = "Moving Right";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleLeft(WiFiClient& client){
  emergencyStopTrigered = false;
  moveLeft();
  const char body[] = "Moving Left";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleRightSpot(WiFiClient& client){
  emergencyStopTrigered = false;
  moveRightSpot(120);
  const char body[] = "Moving Right Spot";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleLeftSpot(WiFiClient& client){
  emergencyStopTrigered = false;
  moveLeftSpot(120);
  const char body[] = "Moving Left Spot";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleLightRight(WiFiClient& client){
  emergencyStopTrigered = false;
  lightRight();
  const char body[] = "Moving Light Right";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleLightLeft(WiFiClient& client){
  emergencyStopTrigered = false;
  lightLeft();
  const char body[] = "Moving Light Left";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleStop(WiFiClient& client){
  stopAllMotors();
  const char body[] = "Stopped";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(sizeof(body) - 1); client.print("\r\n\r\n");
  client.print(body);
    delay(1);
}

void handleStatus(WiFiClient& client) {
  JsonDocument doc;
  String json;

  doc["sonarDistance"] = getDistance();
  doc["irRightAnalog"] = irRightAnalog;
  doc["irRightDigit"] = irRightDigital;
  doc["irLeftAnalog"] = irLeftAnalog;
  doc["irLeftDigit"] = irRightDigital;

  serializeJson(doc, json);

  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/json\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: "); client.print(measureJson(doc)); client.print("\r\n\r\n");
  client.print(json);
    delay(1);
}

void loop() {
  long distance = getDistance();

  if (distance > 0 && distance <= stopThreshold) {
    stopAllMotors();
    emergencyStopTrigered = true;
  } else {

  }

  irStuff();

  delay(50);

  WiFiClient client = server.available();
  if (!client) return;

  client.setTimeout(2000); // 2s read timeout
  serve(client);
  client.stop();
}

void irStuff() {
  irLeftDigital = digitalRead(PIN_IR_LEFT_DIGITAL);
  irRightDigital = digitalRead(PIN_IR_RIGHT_DIGITAL);
  irLeftAnalog = analogRead(PIN_IR_LEFT_ANALOG);
  irRightAnalog = analogRead(PIN_IR_RIGHT_ANALOG);

  if (irLeftAnalog > 100) {
    Serial.println("Left hit line!");
  }

  if (irRightAnalog > 100) {
    Serial.println("Right hit line!");
  }
}

long getDistance() {
// Sends a "Ping" through the air
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);
  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);

  long duration = pulseIn(ECHO_PIN, HIGH, 38000);
  long distance = duration * 0.0340 / 2;
  return distance;
}