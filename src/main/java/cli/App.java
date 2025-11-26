package cli;

import java.io.IOException;
import java.net.http.HttpConnectTimeoutException;
import java.util.Arrays;
import java.util.Scanner;

import data.controller.RobotController;
import data.model.Status;

public class App {
    public static void main() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("Enter command: ");
            String userInput = scanner.next().trim();
            if (userInput.equalsIgnoreCase("W")) { // forward
                try {
                    RobotController.moveForward();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("S")) { // backwards
                try {
                    RobotController.moveBackwards();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("A")) { // left
                try {
                    RobotController.moveLeft();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("D")) { // right
                try {
                    RobotController.moveRight();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("Q")) { // turn left
                try {
                    RobotController.rotateLeft();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("E")) { // turn right
                try {
                    RobotController.rotateRight();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("X")) { // stop
                try {
                    RobotController.stop();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("P")) { // status
                try {
                    Status status = RobotController.getStatus();
                    System.out.println(status);
                    System.out.println(Arrays.toString(status.cmdTimes()));
                    System.out.println(Arrays.toString(status.cmdSequence()));
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("L")) { // follow line
                try {
                    RobotController.followLine();
                } catch (HttpConnectTimeoutException e) {
                    System.err.println("Connection timed out");
                } catch (IOException | InterruptedException e) {
                    System.err.println("A " + e.getClass().getSimpleName() + " occurred. Please try again.");
                }
            } else if (userInput.equalsIgnoreCase("exit")) { // follow line
                break;
            } else {
                System.out.println("Invalid input. Accepted characters are: W, A, S, D, Q, E, X, P, L");
            }
        }
    }
}
