#include <WiFi101.h>
#include <ArduinoJson.h>

// Feather M0 WiFi (WINC1500) pins
const int WINC_CS = 8, WINC_IRQ = 7, WINC_RST = 4, WINC_EN = 2;

const int FL_PWM = 6, FL_DIR = 5;     // Front left motor pins
const int FR_PWM = 9, FR_DIR = 10;    // Front right motor pins
const int BL_PWM = 18, BL_DIR = 19;   // Back left motor pins
const int BR_PWM = 11, BR_DIR = 12;   // Back right motor pins

const int TRIG_PIN = 0;               // Ultrasound trigger pin
const int ECHO_PIN = 1;               // Ultrasound echo pin

const int PIN_IR_LEFT_DIGITAL = A0;   // Left IR sensor digital output pin
const int PIN_IR_LEFT_ANALOG = A1;    // Left IR sensor analog output pin
const int PIN_IR_RIGHT_DIGITAL = A2;  // Right IR sensor digital output pin
const int PIN_IR_RIGHT_ANALOG = A3;   // Right IR sensor analog output pin

// Characters corresponding to direction commands
const char stopped = 'x';
const char forward = 'w';
const char backwards = 's';
const char right = 'd';
const char left = 'a';
const char rightRotation = 'e';
const char leftRotation = 'q';

char lastMotionCmd = stopped;         // Stores the last direction command
const int stopThreshold = 20;         // Threshold emergency stop distance (cm)
bool emergencyStopTriggered = false;  // True if robot engaged emergency stop
bool followingLine = false;           // True if robot is following line
const int irLineThreshold = 90;
unsigned long previousMillisGoingForward = 0;
const int onLineCheckFrequency = 5000;
unsigned long previousLeaderDavidMillis = 0;
bool hasMoved = false;

// Movement history variables
const int N = 100;
int step = 0;
long cmdTimes[N];
String cmdSequence[N];

// Sensor reading placeholders
int sonarDistance = 0;
int irLeftDigital = 0;
int irRightDigital = 0;
int irLeftAnalog = 0;
int irRightAnalog = 0;

const char ssid[] = "FeatherAP";      // WiFi network name (SSID)
const char pass[] = "psEJdNzZ";       // WiFI network password (>= 8 chars for WPA2)
WiFiServer server(80);

// Utility: IPAddress -> "A.B.C.D"
String ipToString(const IPAddress& ip) {
  return String(ip[0]) + "." + String(ip[1]) + "." + String(ip[2]) + "." + String(ip[3]);
}

// Function to log commands and their timestamps
void logMotionCmd(char command) {
  if (hasMoved) {
    if (step < N) {
        cmdSequence[step] = lastMotionCmd;
        cmdTimes[step] = millis()-(previousLeaderDavidMillis);
        previousLeaderDavidMillis = millis();
        step++;
        lastMotionCmd = command;
      }
  } else {
      previousLeaderDavidMillis = millis();
  }
}

// Function to clear logs
void clearMotionCmdLog() {
  for (int i = 0; i < N; i++) {
    cmdTimes[i] = 0;
    cmdSequence[i] = "";
  }
  step = 0;
}

// Setup Function for Each Motor
// Configures the direction and PWM pins for a motor
void setupMotor(int pwm, int dir) {
  pinMode(pwm, OUTPUT);  // Set PWM pin as output
  pinMode(dir, OUTPUT);  // Set direction pin as output
}

// Function to Drive a Motor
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

// Function to move robot forward
void moveForward() {
  if (lastMotionCmd != forward) {
    previousMillisGoingForward = millis();
    logMotionCmd(forward);
  }
  int motorSpeed = 85;
  emergencyStopTriggered = false;
  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
  hasMoved = true;
}

// Function to move robot backwards
void moveBackwards() {
  if (lastMotionCmd != backwards) {
    logMotionCmd(backwards);
  }
  int motorSpeed = 85;
  emergencyStopTriggered = false;
  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
  hasMoved = true;
}

// Function to move robot left
void moveLeft() {
  if (lastMotionCmd != left) {
    logMotionCmd(left);
  }
  int motorSpeed = 120;
  emergencyStopTriggered = false;
  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
  hasMoved = true;
}

// Function to move robot right
void moveRight() {
  if (lastMotionCmd != right) {
    logMotionCmd(right);
  }
  int motorSpeed = 120;
  emergencyStopTriggered = false;
  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
  hasMoved = true;
}

// Function to rotate robot left
void rotateLeft() {
  if (lastMotionCmd != leftRotation) {
    logMotionCmd(leftRotation);
  }
  int motorSpeed = 85;
  emergencyStopTriggered = false;
  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
  hasMoved = true;
}

// Function to rotate robot right
void rotateRight() {
  if (lastMotionCmd != rightRotation) {
    logMotionCmd(rightRotation);
  }
  int motorSpeed = 85;
  emergencyStopTriggered = false;
  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
  hasMoved = true;
}

// Function to rotate robot left
void rotateLeftSharp() {
  if (lastMotionCmd != leftRotation) {
    // TODO: It's not "leftRotation" but something else
    logMotionCmd(leftRotation);
  }
  int fastMotorSpeed = 90;
  int slowMotorSpeed = 70;
  setMotor(FL_PWM, FL_DIR, slowMotorSpeed, true);
  setMotor(FR_PWM, FR_DIR, slowMotorSpeed, true);
  setMotor(BL_PWM, BL_DIR, fastMotorSpeed, true);
  setMotor(BR_PWM, BR_DIR, fastMotorSpeed, true);
  hasMoved = true;
}

// Function to rotate robot right
void rotateRightSharp() {
  if (lastMotionCmd != rightRotation) {
    // TODO: It's not "rightRotation" but something else
    logMotionCmd(rightRotation);
  }
  int fastMotorSpeed = 90;
  int slowMotorSpeed = 70;
  setMotor(FL_PWM, FL_DIR, slowMotorSpeed, false);
  setMotor(FR_PWM, FR_DIR, slowMotorSpeed, false);
  setMotor(BL_PWM, BL_DIR, fastMotorSpeed, false);
  setMotor(BR_PWM, BR_DIR, fastMotorSpeed, false);
  hasMoved = true;
}

// Function to stop all motors
void stopAllMotors() {
  if (lastMotionCmd != stopped) {
    logMotionCmd(stopped);
  }
  setMotor(FL_PWM, FL_DIR, 0, false);
  setMotor(FR_PWM, FR_DIR, 0, true);
  setMotor(BL_PWM, BL_DIR, 0, false);
  setMotor(BR_PWM, BR_DIR, 0, true);
}

void setup() {
  Serial.begin(115200);
  // DO NOT block on while(!Serial); we want it to run even without a PC attached

  WiFi.setPins(WINC_CS, WINC_IRQ, WINC_RST, WINC_EN);

  if (WiFi.status() == WL_NO_SHIELD) {
    Serial.println("WINC1500 not detected");
    while (1) {}
  }

  Serial.print("FW: ");
  Serial.println(WiFi.firmwareVersion());

  Serial.println("Starting AP…");
  int s = WiFi.beginAP(ssid, pass, 6);  // WPA2, ch 6
  if (s != WL_AP_LISTENING) {
    Serial.print("WPA2 AP failed (");
    Serial.print(s);
    Serial.println("). Trying OPEN…");
    s = WiFi.beginAP(ssid, 6);  // OPEN AP fallback
    if (s != WL_AP_LISTENING) {
      Serial.println("AP failed");
      while (1) {}
    }
  }

  delay(8000);  // let AP + DHCP come up

  Serial.print("AP IP: ");
  Serial.println(ipToString(WiFi.localIP()));  // usually 192.168.1.1
  server.begin();

  // Initialize all four motors
  setupMotor(FL_PWM, FL_DIR);
  setupMotor(FR_PWM, FR_DIR);
  setupMotor(BL_PWM, BL_DIR);
  setupMotor(BR_PWM, BR_DIR);

  // Stop all motors initially
  stopAllMotors();
  previousLeaderDavidMillis = millis();

  // Initialize data arrays
  for (int i = 0; i < N; i++) {
    cmdTimes[i] = 0;
    cmdSequence[i] = "";
  }

  // Initialize ultrasound
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);

  // Initialize IR sensor
  pinMode(PIN_IR_LEFT_DIGITAL, INPUT);
  pinMode(PIN_IR_RIGHT_DIGITAL, INPUT);
  pinMode(PIN_IR_LEFT_ANALOG, INPUT);
  pinMode(PIN_IR_RIGHT_ANALOG, INPUT);
}

// Fixed this by trying to make it a boolean
bool serve(WiFiClient& c) {
  c.setTimeout(1500);
  String rl = c.readStringUntil('\n');  // "GET /path?query HTTP/1.1"
  int sp1 = rl.indexOf(' '), sp2 = rl.indexOf(' ', sp1 + 1);
  String uri = (sp1 > 0 && sp2 > sp1) ? rl.substring(sp1 + 1, sp2) : "/";
  int q = uri.indexOf('?');
  String pth = (q >= 0) ? uri.substring(0, q) : uri;
  String qry = (q >= 0) ? uri.substring(q + 1) : "";

  while (true) {
    String h = c.readStringUntil('\n');
    if (h.length() == 0 || h == "\r") break;
  }

  // Detect /status and return true so logs can be cleared
  if (pth == "/status") {
    handleStatus(c);
    return true;
  }

  route(c, pth, qry);
  return false;
}

void route(WiFiClient& c, const String& path, const String& q) {
  if (path == "/forward") {
    handleForward(c);
    return;
  }
  if (path == "/backwards") {
    handleBackwards(c);
    return;
  }
  if (path == "/left") {
    handleLeft(c);
    return;
  }
  if (path == "/right") {
    handleRight(c);
    return;
  }
  if (path == "/rotateLeft") {
    handleRotateLeft(c);
    return;
  }
  if (path == "/rotateRight") {
    handleRotateRight(c);
    return;
  }
  if (path == "/stop") {
    handleStop(c);
    return;
  }
  if (path == "/followLine") {
    handleFollowLine(c);
    return;
  }
}

void handleForward(WiFiClient& client) {
  followingLine = false;
  moveForward();
  const char body[] = "Moving Forward";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleBackwards(WiFiClient& client) {
  followingLine = false;
  moveBackwards();
  const char body[] = "Moving Backwards";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleRight(WiFiClient& client) {
  followingLine = false;
  moveRight();
  const char body[] = "Moving Right";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleLeft(WiFiClient& client) {
  followingLine = false;
  moveLeft();
  const char body[] = "Moving Left";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleRotateRight(WiFiClient& client) {
  followingLine = false;
  rotateRight();
  const char body[] = "Rotating Right";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleRotateLeft(WiFiClient& client) {
  followingLine = false;
  rotateLeft();
  const char body[] = "Rotating Left";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleStop(WiFiClient& client) {
  followingLine = false;
  stopAllMotors();
  const char body[] = "Stopped";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleFollowLine(WiFiClient& client) {
  followingLine = true;
  const char body[] = "Following line";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleStatus(WiFiClient& client) {
  JsonDocument doc;
  String json;

  doc["sonarDistance"] = getDistance();
  doc["irRightAnalog"] = irRightAnalog;
  doc["irLeftAnalog"] = irLeftAnalog;

  JsonArray cmdTimesJson = doc["cmdTimes"].to<JsonArray>();
  JsonArray cmdSequenceJson  = doc["cmdSequence"].to<JsonArray>();

  for (int i = 0; i < step; i++) {
    cmdTimesJson.add(cmdTimes[i]);
    cmdSequenceJson.add(cmdSequence[i]);
  }

  serializeJson(doc, json);

  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/json\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(measureJson(doc));
  client.print("\r\n\r\n");

  //not needed
  //client.print(json);

  //this is to detect partial sends
  //basically checks if the data is the size that it needs to be

  size_t sent = client.print(json);
  if (sent != json.length()) {
    Serial.println("ERROR: JSON send incomplete!");
  }

  //I also removed the clear logs in here 
  //I hope that my leader approves of that decision

  delay(1);
}

void loop() {
  readSensorData();

  // Emergency stop
  if (lastMotionCmd == forward && sonarDistance > 0 && sonarDistance <= stopThreshold) {
    stopAllMotors();
    emergencyStopTriggered = true;
    followingLine = false;
  }

  if (followingLine && lastMotionCmd == forward && millis() - previousMillisGoingForward > onLineCheckFrequency) {
    checkIfOnLine();
  }

  if (followingLine) {
    followLine();
  }

  delay(50);

  WiFiClient client = server.available();
  if (!client) return;
  //I think the problem is that the TCP connection closes before everything is send
  //I made the client stop in hopes that this is the problem 

  client.setTimeout(2000);  // 2s read timeout

  //serve(client);
  //changed with next line
  bool shouldClear = serve(client);


  //And here I check that the TCP connection doesnt rush to be closed
  //althought this could add delay to the main programm , but now its here for debuging 

  // wait for tcp close hopefully 
  unsigned long timeout = millis() + 100;
  while (client.connected() && millis() < timeout) {
    delay(1);
  }

  //finally I put the client stop think here 
  //I dont know , I found it in the arduino forum 
  //Basically this forces the clearMotionCmdLog() thingy to run after the connection is closed 
  //and we already made sure its ok and even put a delay , so it should work
  
  //So basically what was happening before was that data would be loaded into the wifi buffer asynchronously
  //and it would delete before anything was able to be copied and send over
  //That solution seems correct if we have the WINC1500 wifi module , idk what we have so just pray with me 

  //stops whatever
  client.stop();

  //doesnt clear everytime it says a movement 
  //only clears when status is requested 

  if (shouldClear) {
    clearMotionCmdLog();
  }
}

void followLine() {
  if (irRightAnalog > irLineThreshold && irLeftAnalog > irLineThreshold) {
    handleIntersection();
  } else if (irRightAnalog > irLineThreshold) {
    rotateRightSharp();
  } else if (irLeftAnalog > irLineThreshold) {
    rotateLeftSharp();
  } else {
    moveForward();
  }
}

void handleIntersection() {
  stopAllMotors();
  delay(500);
  readSensorData();
  if (irRightAnalog > irLineThreshold) {
    while(irRightAnalog > irLineThreshold || irLeftAnalog > irLineThreshold) {
      readSensorData();
      rotateRightSharp();
    }
  } else {
    moveForward();
    delay(250);
    while(irRightAnalog <= irLineThreshold) {
      readSensorData();
      rotateRight();
    }
  }
  moveForward();
}

void checkIfOnLine() {
  unsigned long previousMillis = millis();
  readSensorData();
  while (irLeftAnalog <= irLineThreshold && millis() - previousMillis < 2000) {
    readSensorData();
    rotateRight();
  }
  if (irLeftAnalog > irLineThreshold) {
    stopAllMotors();
    return;
  }
  previousMillis = millis();
  readSensorData();
  while (irRightAnalog <= irLineThreshold && millis() - previousMillis < 4000) {
    readSensorData();
    rotateLeft();
  }
  if (irRightAnalog > irLineThreshold) {
    stopAllMotors();
    return;
  }
  stopAllMotors();
  followingLine = false;
}

int getDistance() {
  // Sends a "ping" through the air
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);
  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);

  int duration = pulseIn(ECHO_PIN, HIGH, 38000);  // Record how long it takes for the ping to reach back the sensor
  int distance = duration * 0.0340 / 2;           // Distance = time * speed of sound in air (divided by two as ping travels the distance twice, from the robot and back to it)
  return distance;
}

// Function to read all sensor data
void readSensorData() {
  sonarDistance = getDistance();
  irLeftDigital = digitalRead(PIN_IR_LEFT_DIGITAL);
  irRightDigital = digitalRead(PIN_IR_RIGHT_DIGITAL);
  irLeftAnalog = analogRead(PIN_IR_LEFT_ANALOG);
  irRightAnalog = analogRead(PIN_IR_RIGHT_ANALOG);
}