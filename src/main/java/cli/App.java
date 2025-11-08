package cli;

import java.util.Scanner;
import handler.HttpRequestHandler;
import handler.LineFollowingHandler;

public class App {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        HttpRequestHandler requestHandler = new HttpRequestHandler();
        Thread lineFollowingHandler = new LineFollowingHandler();

        while (true) {
            boolean readyToSendRequest = false;
            System.out.print("All inputs are case insensitive\nW = Forward\nS = Reverse\nA = Drive left\nD = Drive right\nQ = Turn left\nE = Turn right\nX = Stop all motors\nG = Print status\nP = Follow line\nEnter your movement command: ");
            String userInput = scanner.next().trim();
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
                }  else if (userInput.equalsIgnoreCase("P")) { // status
                    url += "followLine";
                    readyToSendRequest = true;
                } else {
                    System.out.println("Invalid input. Accepted characters are: W, A, S, D, Q, E, Z, C, X, G, P, L");
                }
            } else {
                System.out.println("Invalid Input. Accepted characters are: W, A, S, D, Q, E, Z, C, X, G, P");
            }

            if (readyToSendRequest) {
                System.out.println("Body: " + requestHandler.handleRequest(url));
            }
        }
    }
}
