package data;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import data.model.Status;

public class RobotController {
    private final String baseUrl = "http://192.168.1.1/";
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Attempts to set the robot to move forward
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void moveForward() throws IOException, InterruptedException {
        getResource(baseUrl + "forward");
    }

    /**
     * Attempts to set the robot to move backwards
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void moveBackwards() throws IOException, InterruptedException {
        getResource(baseUrl + "backwards");
    }

    /**
     * Attempts to set the robot to move left
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void moveLeft() throws IOException, InterruptedException {
        getResource(baseUrl + "left");
    }

    /**
     * Attempts to set the robot to move right
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void moveRight() throws IOException, InterruptedException {
        getResource(baseUrl + "right");
    }

    /**
     * Attempts to set the robot to rotate left
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void rotateLeft() throws IOException, InterruptedException {
        getResource(baseUrl + "rotateLeft");
    }

    /**
     * Attempts to set the robot to rotate right
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void rotateRight() throws IOException, InterruptedException {
        getResource(baseUrl + "rotateRight");
    }

    /**
     * Attempts to stop the robot
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void stop() throws IOException, InterruptedException {
        getResource(baseUrl + "stop");
    }

    /**
     * Attempts to enable line following
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void followLine() throws IOException, InterruptedException {
        getResource(baseUrl + "followLine");
    }

    /**
     * Enables maze solving
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void solveMaze() throws IOException, InterruptedException {
        getResource(baseUrl + "solveMaze");
    }

    /**
     * Special maneuver reverse. reverseTime is in ms
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void reverse(int reverseTime) throws IOException, InterruptedException {
        getResource(baseUrl + "reverse?value=" + reverseTime);
    }

    /**
     * Special maneuver reverse corner
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void reverseCorner() throws IOException, InterruptedException {
        getResource(baseUrl + "reverseCorner");
    }

    /**
     * Special maneuver three point turn
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void threePointTurn() throws IOException, InterruptedException {
        getResource(baseUrl + "threePointTurn");
    }

    /**
     * Special maneuver U-turn
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void uTurn() throws IOException, InterruptedException {
        getResource(baseUrl + "uTurn");
    }

    /**
     * Special maneuver park in box forward
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void parkInBoxForward() throws IOException, InterruptedException {
        getResource(baseUrl + "parkInBoxForward");
    }

    /**
     * Lost robot problem
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void lostRobot() throws IOException, InterruptedException {
        getResource(baseUrl + "lostRobot");
    }

    /**
     * Race track mode
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void raceMode() throws IOException, InterruptedException {
        getResource(baseUrl + "raceMode");
    }

    /**
     * Updates the motor speed
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public void updateMotorSpeed(int newValue) throws IOException, InterruptedException {
        getResource(baseUrl + "setSpeed?value=" + newValue);
    }

    /**
     * Attempts to request the current status from the robot
     * @return Current robot status
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    public Status getStatus() throws IOException, InterruptedException {
        String json = getResource(baseUrl + "status");
        return mapper.readValue(json, Status.class);
    }

    /**
     * Attempts to request an HTTP resource
     * @param url Url of the resource to request
     * @return Body of the response
     * @throws IOException
     * @throws InterruptedException
     * @throws HttpConnectTimeoutException Thrown when the communication times out
     */
    private String getResource(String url) throws IOException, InterruptedException {
        HttpResponse<String> res;
        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build()) {

            // Send request
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            res = client.send(req, HttpResponse.BodyHandlers.ofString());
        }
        return res.body();
    }
}
