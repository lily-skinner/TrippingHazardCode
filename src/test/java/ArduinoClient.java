import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ArduinoClient {
    public static void main(String[] args) throws Exception {
        Scanner scnr = new Scanner(System.in);
        ObjectMapper mapper = new ObjectMapper();
        boolean running = true;
        while (running) {
            boolean readyToSendRequest = false;
            System.out.print("All inputs are case insensitive\nW = Forward\nS = Reverse\nA = Drive left\nD = Drive right\nQ = Turn left\nE = Turn right\nX = Stop all motors\nG = Print status\nEnter your movement command: ");
            String userInput = scnr.next().trim();
            String url = "http://192.168.1.1/"; // Starting URL
            if (userInput.length() == 1) {
                if (userInput.equalsIgnoreCase("W")) { // forward
                    url += "forward";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("S")) { // backwards
                    url += "backwards";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("A")) { // left
                    url += "left";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("D")) { // right
                    url += "right";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("Q")) { // turn left
                    url += "leftSpot";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("E")) { // turn right
                    url += "rightSpot";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("X")) { // stop
                    url += "stop";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("G")) { // stop
                    url += "status";
                    readyToSendRequest = true;
                } else {
                    System.out.println("Invalid input. Accepted characters are: W, A, S, D, Q, E, X, G");
                }
            } else {
                System.out.println("Invalid Input. Accepted characters are: W, A, S, D, Q, E, X, G");
            }

            if (readyToSendRequest) {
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
                System.out.println("Body: " + res.body());
            }
        }
        scnr.close();
    }
}
