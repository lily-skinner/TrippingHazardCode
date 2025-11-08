package data.controller;

import data.source.HttpSource;

public class RobotController {
    private final String baseUrl = "http://192.168.1.1/";
    private final HttpSource httpSource = new HttpSource();

    public void moveForward() {
        httpSource.get(baseUrl + "forward");
    }

    public void moveBackwards() {
        httpSource.get(baseUrl + "backwards");
    }

    public void moveLeft() {
        httpSource.get(baseUrl + "left");
    }

    public void moveRight() {
        httpSource.get(baseUrl + "right");
    }

    public void rotateLeft() {
        httpSource.get(baseUrl + "rotateLeft");
    }

    public void rotateRight() {
        httpSource.get(baseUrl + "rotateRight");
    }

    public void stop() {
        httpSource.get(baseUrl + "stop");
    }

    public void followLine() {
        httpSource.get(baseUrl + "followLine");
    }
}
