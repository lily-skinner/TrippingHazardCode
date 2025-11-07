import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Scanner;
import javax.net.ssl.SSLEngineResult.Status;
import com.fasterxml.jackson.databind.ObjectMapper;
import data.repository.StatusRepository;

public class ArduinoClient {

    //time tracking
    //private static long startTime = System.currentTimeMillis();

     public static void LineF(){

        ObjectMapper mapper = new ObjectMapper();
        StatusRepository repo = new StatusRepository();

        // read the JSON file
        String json = Files.readString(/*path to JSON file*/);
        
        int IRL = status.getIRL();
        int IRR = status.getIRR();

        if(IRL < 100 && IRR < 100){
            url += "forward"; // both sensors detect line
        }

        //right veer
        else if(IRL < 100 && IRR >= 100){
                url += "Right"; // right sensor detects line
                //startTime = System.currentTimeMillis();
        }

        //left veer
        else if(IRL >= 100 && IRR < 100){
                url += "Left"; // right sensor detects line
                //startTime = System.currentTimeMillis();
            }

        //stop    
        }
        else{
            url += "stop"; // no sensors detect line
        }

    }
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
                 } else if (userInput.equalsIgnoreCase("Z")) { // veer left
                     url += "lightLeft";
                     readyToSendRequest = true;
                 } else if (userInput.equalsIgnoreCase("C")) { // veer right
                     url += "lightRight";
                     readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("X")) { // stop
                    url += "stop";
                    readyToSendRequest = true;
                } else if (userInput.equalsIgnoreCase("G")) { // status
                    url += "status";
                    readyToSendRequest = true;
                } else {
                    System.out.println("Invalid input. Accepted characters are: W, A, S, D, Q, E, Z, C, X, G");
                }
            } else {
                System.out.println("Invalid Input. Accepted characters are: W, A, S, D, Q, E, Z, C, X, G");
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
