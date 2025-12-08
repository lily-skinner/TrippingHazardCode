package data.model;

/**
 * Status of the robot
 * @param sonarDistance Distance from the sonar sensor and an obstacle in cm
 * @param irRightAnalog The analog value of the right IR sensor (0-1000)
 * @param irLeftAnalog The analog value of the left IR sensor (0-1000)
 * @param cmdTimes Holds the times actions on the robot have been running for between the corresponding and previous request for /status
 * @param cmdSequence Holds the actions on the robot that have been run between the corresponding and previous request for /status
 */
public record Status(long sonarDistance, int irRightAnalog, int irLeftAnalog, long[] cmdTimes, char[] cmdSequence ) {}