package data;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import data.model.Status;

public class RobotController {
    private static final String baseUrl = "http://192.168.1.1/";
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     *  Attempts to set the robot to move forward
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException
     */
    public static void moveForward() throws IOException, InterruptedException {
        getResource(baseUrl + "forward");
    }

    /**
     *  Attempts to set the robot to move backwards
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException
     */
    public static void moveBackwards() throws IOException, InterruptedException {
        getResource(baseUrl + "backwards");
    }

    /**
     *  Attempts to set the robot to move left
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException Thrown when the communication times out
     */
    public static void moveLeft() throws IOException, InterruptedException {
        getResource(baseUrl + "left");
    }

    /**
     *  Attempts to set the robot to move right
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException Thrown when the communication times out
     */
    public static void moveRight() throws IOException, InterruptedException {
        getResource(baseUrl + "right");
    }

    /**
     *  Attempts to set the robot to rotate left
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException Thrown when the communication times out
     */
    public static void rotateLeft() throws IOException, InterruptedException {
        getResource(baseUrl + "rotateLeft");
    }

    /**
     *  Attempts to set the robot to rotate right
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException Thrown when the communication times out
     */
    public static void rotateRight() throws IOException, InterruptedException {
        getResource(baseUrl + "rotateRight");
    }

    /**
     *  Attempts to stop the robot
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException Thrown when the communication times out
     */
    public static void stop() throws IOException, InterruptedException {
        getResource(baseUrl + "stop");
    }

    /**
     * Attempts to enable line following
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException Thrown when the communication times out
     */
    public static void followLine() throws IOException, InterruptedException {
        getResource(baseUrl + "followLine");
    }

    /**
     * Attempts to request the current status from the robot
     * @return
     * @throws IOException
     * @throws InterruptedException
     * @throws java.net.http.HttpConnectTimeoutException Thrown when the communication times out
     */
    public static Status getStatus() throws IOException, InterruptedException {
        String json = getResource(baseUrl + "status");
        return mapper.readValue(json, Status.class);
    }

    private static String getResource(String url) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        // Send request
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        return res.body();
    }
}
