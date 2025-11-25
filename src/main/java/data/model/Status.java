package data.model;

public record Status(long sonarDistance, int irRightAnalog, int irLeftAnalog, long[] cmdTimes, char[] cmdSequence ) {}