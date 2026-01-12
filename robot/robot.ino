#include <WiFi101.h>
#include <ArduinoJson.h>

// Feather M0 WiFi (WINC1500) pins
const int WINC_CS = 8, WINC_IRQ = 7, WINC_RST = 4, WINC_EN = 2;

const int FL_PWM = 6, FL_DIR = 5;                       // Front left motor pins
const int FR_PWM = 9, FR_DIR = 10;                      // Front right motor pins
const int BL_PWM = 18, BL_DIR = 19;                     // Back left motor pins
const int BR_PWM = 11, BR_DIR = 12;                     // Back right motor pins

const int TRIG_PIN = 0;                                 // Ultrasound trigger pin
const int ECHO_PIN = 1;                                 // Ultrasound echo pin

const int PIN_IR_LEFT_DIGITAL = A0;                     // Left IR sensor digital output pin
const int PIN_IR_LEFT_ANALOG = A1;                      // Left IR sensor analog output pin
const int PIN_IR_RIGHT_DIGITAL = A2;                    // Right IR sensor digital output pin
const int PIN_IR_RIGHT_ANALOG = A3;                     // Right IR sensor analog output pin

// Characters corresponding to direction commands
const char stopped = 'x';
const char forward = 'w';
const char backwards = 's';
const char right = 'd';
const char left = 'a';
const char rightRotation = 'e';
const char leftRotation = 'q';

char lastMotionCmd = stopped;                           // Stores the last direction command
char beforeLastMotionCmd = stopped;                     // Store the before last direction command
const int stopThreshold = 30;                           // Threshold emergency stop distance (cm)
bool emergencyStopTriggered = false;                    // True if robot engaged emergency stop
bool followingLine = false;                             // True if robot is following line
const int irLineThreshold = 50;                         // Threshold value of analog IR output considered do detect line
unsigned long previousMillisGoingForward = 0;           // Time when robot last started going forward (used to run line test)

const int sharpTurnCheckFrequency = 500;                // How often should the sharp turn test be run
const int sharpTurnCheckBreakAfterCompletion = 2000;    // Minimum time to wait before starting a sharp turn check after one is completed
unsigned long onLineCheckBreakMillis = 0;               // Holds the time when a break from sharp turn checking was started
bool testForSharpTurn = false;                          // True if robot should test for a sharp turn

const int intersectionHandlingThreshold = 250;          // Intersection detection threshold
unsigned long intersectionHandlingMillis = 0;           // Holds the time when an intersection was first detected
bool intersectionHandlingActivated = false;             // Holds whether an intersection has started being detected

unsigned long actionStartMillis = 0;                    // Time when the current action has been started
bool hasMoved = false;                                  // True if the robot has moved since it started
bool flagBoxDetected = false;                           // True if box has been detected (Used for parking in box)
bool parkInBox = false;                                 // I dont remember what this does :)
bool mazeSolving = false;                               // True if robot is solving a maze and activates dead end handling

const int lineCenteringStart = 2000;                    // After how much time should line centering trigger
unsigned long lineCenteringMillis = 0;                  // Holds the time when an intersection was handled
bool centerOnLineEnabled = false;                       // True if the centering on line is activated
bool raceMode = false;                                  // True if race mode is enabled

bool reversing = false;                                 // True if reversing is enabled
unsigned long reverseStartMillis = 0;                   // Holds the time when reversing was started       
int reverseTimeout = 0;                                 // Placeholder value which holds the time for which the robot should reverse

unsigned long previousUltrasonicMillis = 0;             // Stores the time when the previous ultrasonic check was completed
const int ultrasonicCheckInterval = 200;                // Check ultrasonic every 200ms instead of every

const int N = 100;                                      // Maximum size of the movement history array
int step = 0;                                           // Current number of indexes used in the movement history array
long cmdTimes[N];                                       // Holds for how long actions have run
String cmdSequence[N];                                  // Holds the actions that have run (index corresponds to the time at the same index in the cmdTimes[] array)

bool spiralSearching = false;                           // True if spiral searching is enabled
const int speedSpiral = 85;                             // The base speed for spiral searching
int spiralWidening = 0;                                 // Placeholder value which stores the increasing value as the spiral widens

// Sensor reading placeholders
int sonarDistance = 0;
int irRightAnalog[3]  = {0,0,0};
int irLeftAnalog[3]  = {0,0,0};

// Speed configurations
int speedForward = 70;
int speedBackward = 75;
int speedTurns = 120;
int speedRotate = 95;
int speedSharpFast = 90;
int speedSharpSlow = 70;
float speedScale = 1.0;

const char ssid[] = "trippingHazard";               // WiFi network name (SSID)
const char pass[] = "psEJdNzZ";                     // WiFI network password (>= 8 chars for WPA2)
WiFiServer server(80);

// Utility: IPAddress -> "A.B.C.D"
String ipToString(const IPAddress& ip) {
  return String(ip[0]) + "." + String(ip[1]) + "." + String(ip[2]) + "." + String(ip[3]);
}

// Function to log for how long an action has been running
void logMotionCmd(char command) {
  if (hasMoved) {
    if (step < N) {
      cmdSequence[step] = lastMotionCmd;                // Record the action that has been running
      cmdTimes[step] = millis() - actionStartMillis;    // Save the time an action has run for
      actionStartMillis = millis();                     // Save the current time as a new action will be run
      step++;
      beforeLastMotionCmd = lastMotionCmd;
      lastMotionCmd = command;                          // Record the action that will be run
    }
  } else {
      actionStartMillis = millis();                     // Since this is the first action, only record the time, as there is no previous value to subtract from
  }
}

// Function to clear action logs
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

void moveForward() {
  int motorSpeed = scaledSpeed(speedForward);

  if (lastMotionCmd != forward) {                   // If the robot has not been going forward already, log the movement
    previousMillisGoingForward = millis();
    logMotionCmd(forward);
  }

  emergencyStopTriggered = false;                   // Disable the emergency stop as the obstacle might have been removed by a person (if the obstacle is still there, the robot will stop immediately)
  hasMoved = true;                                  // Record that the robot has moved since it started

  // Set the direction and speed for the wheel motors
  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
}

// Refer to logic for moveForward
void moveBackwards() {
  int motorSpeed = scaledSpeed(speedBackward);

  if (lastMotionCmd != backwards) {
    logMotionCmd(backwards);
  }

  emergencyStopTriggered = false;
  hasMoved = true;

  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
}

// Refer to logic for moveForward
void moveLeft() {
  int motorSpeed = scaledSpeed(speedTurns);

  if (lastMotionCmd != left) {
    logMotionCmd(left);
  }

  emergencyStopTriggered = false;
  hasMoved = true;

  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
}

// Refer to logic for moveForward
void moveRight() {
  int motorSpeed = scaledSpeed(speedTurns);

  if (lastMotionCmd != right) {
    logMotionCmd(right);
  }

  emergencyStopTriggered = false;
  hasMoved = true;

  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
}

// Refer to logic for moveForward
void rotateLeft() {
  int motorSpeed = scaledSpeed(speedRotate);

  if (lastMotionCmd != leftRotation) {
    logMotionCmd(leftRotation);
  }

  emergencyStopTriggered = false;
  hasMoved = true;

  setMotor(FL_PWM, FL_DIR, motorSpeed, true);
  setMotor(FR_PWM, FR_DIR, motorSpeed, true);
  setMotor(BL_PWM, BL_DIR, motorSpeed, true);
  setMotor(BR_PWM, BR_DIR, motorSpeed, true);
}

// Refer to logic for moveForward
void rotateRight() {
  int motorSpeed = scaledSpeed(speedRotate);

  if (lastMotionCmd != rightRotation) {
    logMotionCmd(rightRotation);
  }

  emergencyStopTriggered = false;
  hasMoved = true;

  setMotor(FL_PWM, FL_DIR, motorSpeed, false);
  setMotor(FR_PWM, FR_DIR, motorSpeed, false);
  setMotor(BL_PWM, BL_DIR, motorSpeed, false);
  setMotor(BR_PWM, BR_DIR, motorSpeed, false);
}

// Refer to logic for moveForward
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

  // Initialize log arrays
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

// Converted into a boolean to solve the issue with /status due to asynchronous sending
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

  // Detect /status and return true so that logs can be cleared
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
  if (path == "/setSpeed") {
    handleSetSpeed(c, q);
    return;
  }
  if (path == "/reverse") {
    handleReverse(c, q);
    return;
  }
  if (path == "/parkInBoxForward") {
    handleParkInBoxForward(c);
    return;
  }
  if (path == "/spiralSearch") {
    handleSpiralSearch(c);
    return;
  }
  if (path == "/solveMaze") {
    handleSolveMaze(c);
    return;
  }
  if (path == "/raceMode") {
    handleRaceMode(c);
    return;
  }
}

void handleForward(WiFiClient& client) {
  // Disable all special modes of operations as user has explicitly requested that the robot goes forward
  followingLine = false;
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  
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

void handleReverse(WiFiClient& client, const String& q) {
  // Retrieve from the user for how long the robot should reverse
  if (q.indexOf("value=") >= 0) {
    reverseTimeout = q.substring(q.indexOf("value=") + 6).toInt();
  }
  followingLine = false;
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = true;
  parkInBox = false;
  mazeSolving = false;
  raceMode = false;
  reverseStartMillis = millis();
  
  const char body[] = "Reversing";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleParkInBoxForward(WiFiClient& client) {
  followingLine = false;
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = true;
  mazeSolving = false;
  raceMode = false;
  
  const char body[] = "Parking in Box Forward";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleSolveMaze(WiFiClient& client) {
  followingLine = true;
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = true;
  raceMode = false;
  
  const char body[] = "Solving Maze";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

void handleRaceMode(WiFiClient& client) {
  followingLine = false;
  testForSharpTurn = false;
  onLineCheckBreakMillis = millis();
  reversing = false;
  parkInBox = false;
  mazeSolving = false;
  raceMode = true;
  
  const char body[] = "Racing";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/html\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
  delay(1);
}

// Sends the sonar distance, analog ir values, and command histories as a JSON
void handleStatus(WiFiClient& client) {
  JsonDocument doc;
  String json;

  doc["sonarDistance"] = getDistance();
  doc["irRightAnalog"] = irRightAnalog[2];
  doc["irLeftAnalog"] = irLeftAnalog[2];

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

  // Not needed: client.print(json);

  // Detect partial sends due to the asynchronous nature of the Wi-Fi handling
  size_t sent = client.print(json);
  if (sent != json.length()) {
    Serial.println("ERROR: JSON send incomplete!");
  }

  // Do not clear the log arrays here as they will not have been transferred yet

  delay(1);
}

void handleSetSpeed(WiFiClient& client, const String& q) {
  if (q.indexOf("value=") >= 0) {
    int percent = q.substring(q.indexOf("value=") + 6).toInt();
    speedScale = constrain(percent, 0, 300) / 100.0;
  }

  const char body[] = "Speed updated";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/plain\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
}

void handleSpiralSearch(WiFiClient& client) {
  spiralSearching = true;

  const char body[] = "Spiral search enabled";
  client.print("HTTP/1.1 200 OK\r\n");
  client.print("Content-Type: text/plain\r\n");
  client.print("Connection: close\r\n");
  client.print("Content-Length: ");
  client.print(sizeof(body) - 1);
  client.print("\r\n\r\n");
  client.print(body);
}

void loop() {
  readIRSensors();

  // Only read sonar periodically when moving forward (for emergency stop) to avoid introducing delay
  if (lastMotionCmd == forward && millis() - previousUltrasonicMillis >= ultrasonicCheckInterval) {
    previousUltrasonicMillis = millis();
    sonarDistance = getDistance();

    // Dead end handling
    if (lastMotionCmd == forward && sonarDistance > 0 && sonarDistance <= 15 && mazeSolving == true) {
      deadEndHandler();
    }

    // Emergency stop
    if (lastMotionCmd == forward && sonarDistance > 0 && sonarDistance <= stopThreshold && mazeSolving == false) {
      stopAllMotors();
      emergencyStopTriggered = true;
      followingLine = false;
      testForSharpTurn = false;
      raceMode = false;
      onLineCheckBreakMillis = millis();
    }
  }

  // Center on line
  if (centerOnLineEnabled && millis() - lineCenteringMillis > lineCenteringStart) {
    centerOnLine();
    centerOnLineEnabled = false;
  }

  // Handle intersection
  if (followingLine && intersectionHandlingActivated && millis() - intersectionHandlingMillis > intersectionHandlingThreshold) {
    handleIntersection();
    centerOnLineEnabled = true;
    lineCenteringMillis = millis();
  }

  // Sharp turn check: enabled after the robot has gone right or left but has now been going strait (not seeing the line) for a defined amount of time
  if (followingLine && testForSharpTurn && millis() - previousMillisGoingForward > sharpTurnCheckFrequency && millis() - onLineCheckBreakMillis > sharpTurnCheckBreakAfterCompletion) {
    checkSharpTurn();
  }

  if (raceMode) {
    race();
  }

  if (followingLine) {
    followLine();
  }

  if (reversing && millis() - reverseStartMillis < reverseTimeout) {
    moveBackwards();
  } else if (reversing && millis() - reverseStartMillis > reverseTimeout) {
    reversing = false;
    stopAllMotors();
  }

  if (parkInBox) {
    parkInBoxForward();
  }

  if (spiralSearching) {
    spiralSearch();
  }

  WiFiClient client = server.available();
  if (!client) return;

  client.setTimeout(2000);  // 2s read timeout

  // Prevent action logs being deleted before they are asynchronously loaded into the Wi-Fi buffer
  // Sets the flag to true if /status has been fully transmitted
  bool shouldClear = serve(client);

  // Wait for TCP connection to close
  unsigned long timeout = millis() + 100;
  while (client.connected() && millis() < timeout) {
    delay(1);
  }

  // Disconnect client from server and clear the action logs now that the arrays have been transmitted
  client.stop();
  if (shouldClear) {
    clearMotionCmdLog();
  }
}

// Race mode: primitive line following without any intersection handling and time consuming line checks
void race() {
  if (isRightIrAboveThreshold() && isLeftIrAboveThreshold()) {            // Both IR sensors detect line -> intersection
    raceMode = false;
    stopAllMotors();
  } else if (isRightIrAboveThreshold()) {                                 // Only right IR sensor sees line -> robot is veering to the left, correct by going right
    rotateRight();
  } else if (isLeftIrAboveThreshold()) {                                  // Only left IR sensor sees line -> robot is veering to the right, correct by going left
    rotateLeft();
  } else {                                                                // Both IR sensors do NOT see the line -> line should be in the middle, continue going strait
    moveForward();
  }
}

void followLine() {
  if (isRightIrAboveThreshold() && isLeftIrAboveThreshold()) {            // Both IR sensors detect line -> intersection
    if (!intersectionHandlingActivated) {
      intersectionHandlingMillis = millis();
      intersectionHandlingActivated = true;
    }
    handleIntersection();
  } else if (isRightIrAboveThreshold()) {                                 // Only right IR sensor sees line -> robot is veering to the left, correct by going right
    intersectionHandlingActivated = false;
    rotateRight();
  } else if (isLeftIrAboveThreshold()) {                                  // Only left IR sensor sees line -> robot is veering to the right, correct by going left
    intersectionHandlingActivated = false;
    rotateLeft();
  } else {                                                                // Both IR sensors do NOT see the line -> line should be in the middle, continue going strait
    intersectionHandlingActivated = false;
    moveForward();
    // If the robot has gone right or left before, enable the sharp turn test as the robot might have crossed a 90 degree turn
    if (lastMotionCmd == forward && (beforeLastMotionCmd == rightRotation || beforeLastMotionCmd == leftRotation)) {
      testForSharpTurn = true;
    }
  }
}

// Park in box forward: Move forward until both sensors see the line for the second time
void parkInBoxForward() {
  moveForward();

  if (isLeftIrAboveThreshold() && isRightIrAboveThreshold() && flagBoxDetected == false) {
    flagBoxDetected = true;
    moveForward();
    delay(100);
  } else if (isLeftIrAboveThreshold() && isRightIrAboveThreshold() && flagBoxDetected == true) {
    stopAllMotors();
    parkInBox = false;
    flagBoxDetected = false;
  }
}

void deadEndHandler(){
  stopAllMotors();
  delay(200);
  while (!isLeftIrAboveThreshold()) {
    readIRSensors();
    rotateLeft();
  }
}

// Sequence of actions to go right at an intersection
void handleIntersection() {
  stopAllMotors();
  delay(500);       // Wait for the robot to stop
  readIRSensors();
  unsigned long startMillis = millis();
  // Right IR sensor sees line -> continue going along the line the right sensor sees
  if (isRightIrAboveThreshold()) {
    // Rotate with centre of rotation at the front until both sensors stop seeing the line or time runs out
    // By making sure the left IR sensor also does not see the line, the robot can handle branching intersection such as |-
    while((isRightIrAboveThreshold() || isLeftIrAboveThreshold()) && millis() - startMillis < 1500) {
      readIRSensors();
      rotateRight();
    }
    if (isRightIrAboveThreshold() || isLeftIrAboveThreshold()) {
      // Time has expired likely indicating a false activation (usually at 90 degree turns) -> rotate back into position
      while (!isLeftIrAboveThreshold()) {
        readIRSensors();
        rotateLeft();
      }
    } else {
      // Time has not expired -> rotate until left sensor sees line to have the robot centered
      startMillis = millis();
      while(!isLeftIrAboveThreshold() && millis() - startMillis < 1500) {
        readIRSensors();
        rotateRight();
      }
      if (!isLeftIrAboveThreshold()) {
        // Time has expired likely indicating a false activation -> rotate back into position
        while (!isLeftIrAboveThreshold()) {
          readIRSensors();
          rotateLeft();
        }
      }
    }
  } else {
    // Right IR sensor does not see line -> assume T-section that the robot has driven over
    // Rotate to the right until the robot hits the line with the right IR sensor
    while(!isRightIrAboveThreshold() && millis() - startMillis < 1500) {
      readIRSensors();
      rotateRight();
    }
    if (!isRightIrAboveThreshold()) {
      // Time has expired likely indicating a false activation (usually at 90 degree turns) -> rotate back into position
      while (!isLeftIrAboveThreshold()) {
        readIRSensors();
        rotateLeft();
      }
    } else {
      // Time has not expired -> center robot on line
      while(!isLeftIrAboveThreshold()) {
        readIRSensors();
        rotateRight();
      }
    }
  }
  intersectionHandlingActivated = false;
  moveForward();
}

// Sequence of actions to check for a sharp turn
void checkSharpTurn() {
  unsigned long previousMillis = millis();
  readIRSensors();
  if (beforeLastMotionCmd == rightRotation) {
    // Previous rotation was right -> assume 90 degree curve going right the robot has driven over
    // Go backwards until robot finds the line again
    while (!isRightIrAboveThreshold() && millis() - previousMillis < 1500) {
      readIRSensors();
      moveBackwards();
    }
    stopAllMotors();
    delay(500);
    testForSharpTurn = false;
    onLineCheckBreakMillis = millis();
  } else if (beforeLastMotionCmd == leftRotation) {
    // Previous rotation was left -> assume 90 degree curve going left the robot has driven over
    // Rotate left until robot finds the line again
    while (!isRightIrAboveThreshold() && millis() - previousMillis < 500) {
      readIRSensors();
      rotateLeft();
    }
    if (isRightIrAboveThreshold()) {
      // Time has not expired -> stop and continue line following
      stopAllMotors();
      delay(500);
      testForSharpTurn = false;
      onLineCheckBreakMillis = millis();
      return;
    }
    // Time has expired -> reverse back until robot finds the line
    previousMillis = millis();
    while (!isLeftIrAboveThreshold() && millis() - previousMillis < 1500) {
      readIRSensors();
      moveBackwards();
    }
    stopAllMotors();
    delay(500);
    testForSharpTurn = false;
    onLineCheckBreakMillis = millis();
  }
}

// Sequence to center on a line by finding the time it took to rotate from left IR to right IR and then rotating for half the time in the opposite direction
void centerOnLine() {
  while (!isLeftIrAboveThreshold()) {
    rotateRight();
  }
  unsigned long startMillis = millis();
  while (!isRightIrAboveThreshold()) {
    rotateLeft();
  }
  unsigned long completionMillis = millis() - startMillis;
  startMillis = millis();
  while (millis() - startMillis < completionMillis) {
    rotateRight();
  }
  stopAllMotors();
}

// Widening spiral search for kidnapped robot problem
void spiralSearch() {
  if (isLeftIrAboveThreshold() || isRightIrAboveThreshold()) {
    spiralSearching = false;
    spiralWidening = 0;
    stopAllMotors();
    return;
  }

  setMotor(FL_PWM, FL_DIR, speedSpiral, false);
  setMotor(BL_PWM, BL_DIR, speedSpiral, false);
  setMotor(FR_PWM, FR_DIR, 2 * (speedSpiral / 3) + spiralWidening, true);
  setMotor(BR_PWM, BR_DIR, 2 * (speedSpiral / 3) + spiralWidening, true);

  // Gradually widen spiral
  spiralWidening = min(spiralWidening + 1, speedSpiral / 4);
  delay(100);
}

// Get distance in front of sonar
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

// Function to read IR sensors and save two previous values
void readIRSensors() {
  irLeftAnalog[0] = irLeftAnalog[1];
  irLeftAnalog[1] = irLeftAnalog[2];
  irLeftAnalog[2] = analogRead(PIN_IR_LEFT_ANALOG);

  irRightAnalog[0] = irRightAnalog[1];
  irRightAnalog[1] = irRightAnalog[2];
  irRightAnalog[2] = analogRead(PIN_IR_RIGHT_ANALOG);
}

// Require two out of three previous values to trigger (avoids input noise)
boolean isLeftIrAboveThreshold() {
  int count=0;
  for (int i=0; i < 3; i++) {
    if (irLeftAnalog[i] > irLineThreshold) {
      count++;
    }
  }
  if(count<2){
    return false;
  } else {
    return true;
  }
  return true;
}

// Require two out of three previous values to trigger (avoids input noise)
boolean isRightIrAboveThreshold() {
  int count=0;
  for (int i=0; i < 3; i++) {
    if (irRightAnalog[i] > irLineThreshold) {
      count++;
    }
  }
  if (count<2){
    return false;
  } else {
    return true;
  }
  return true;
}

// Scale speed
int scaledSpeed(int base) {
    return (base * speedScale);
}