package handler;

import data.model.Status;
import data.repository.StatusRepository;

public class LineFollowingHandler extends Thread {

    private final StatusRepository statusRepository = new StatusRepository();
    private final HttpRequestHandler requestHandler = new HttpRequestHandler();

    @Override
    public void run() {
        while (true) {
            String statusJson = requestHandler.handleRequest("http://192.168.1.1/status");
            Status status = statusRepository.deserialiseStatus(statusJson);
            int irLeftAnalog = status.irLeftAnalog();
            int irRightAnalog = status.irRightAnalog();

            String url = "http://192.168.1.1/";

            System.out.println("Left: " + irLeftAnalog + ", Right: " + irRightAnalog);
            if (irRightAnalog > 60) {
                System.out.println("Turning right");
                url += "lightRight";
            } else if (irLeftAnalog > 60) {
                System.out.println("Turning left");
                url += "lightLeft";
            } else {
                System.out.println("Going forward");
                url += "forward";
            }

            requestHandler.handleRequest(url);
        }
    }
}
