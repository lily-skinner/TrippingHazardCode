package cli;

import java.util.Scanner;

import data.controller.RobotController;
import data.model.Status;
import data.repository.StatusRepository;

public class App {
    public static void main() {
        Scanner scanner = new Scanner(System.in);
        RobotController robotController = new RobotController();
        StatusRepository statusRepository = new StatusRepository();

        while (true) {
            System.out.print("Enter command: ");
            String userInput = scanner.next().trim();
            if (userInput.equalsIgnoreCase("W")) { // forward
                robotController.moveForward();
            } else if (userInput.equalsIgnoreCase("S")) { // backwards
                robotController.moveBackwards();
            } else if (userInput.equalsIgnoreCase("A")) { // left
                robotController.moveLeft();
            } else if (userInput.equalsIgnoreCase("D")) { // right
                robotController.moveRight();
            } else if (userInput.equalsIgnoreCase("Q")) { // turn left
                robotController.rotateLeft();
            } else if (userInput.equalsIgnoreCase("E")) { // turn right
                robotController.rotateRight();
            } else if (userInput.equalsIgnoreCase("X")) { // stop
                robotController.stop();
            } else if (userInput.equalsIgnoreCase("P")) { // status
                Status status = statusRepository.getStatus();
                if (status != null) {
                    System.out.println(status);
                }
            } else if (userInput.equalsIgnoreCase("L")) { // follow line
                robotController.followLine();
            } else if (userInput.equalsIgnoreCase("exit")) { // follow line
                break;
            } else {
                System.out.println("Invalid input. Accepted characters are: W, A, S, D, Q, E, X, P, L");
            }
        }
    }
}
