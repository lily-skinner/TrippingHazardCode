import data.RobotController;
import data.model.Status;
import ui.logic.ToggleNotifier;
import ui.MainPanel;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

public class App {

    private static final int statusPerSecond = 10;

    private static final ToggleNotifier toggleNotifier = new ToggleNotifier();
    private static final RobotController robotController = new RobotController();
    private static final MainPanel mainPanel = new MainPanel(toggleNotifier, robotController);

    public static void main(String[] args) {
        // Periodically get the current robot status and update the stats as well as the map
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                try {
                    Status status = robotController.getStatus();
                    mainPanel.updateStats(status);
                    mainPanel.updateMap(status);
                } catch (IOException | InterruptedException e) {
                    System.err.println(e.getMessage());
                }
            }
        };
        Timer timer = new Timer();
        timer.schedule(timerTask, 0, 1000 / statusPerSecond);

        SwingUtilities.invokeLater(() -> {
            JFrame mainFrame = new JFrame("Tripping Hazard Control Panel");
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            mainFrame.setMinimumSize(new Dimension(875, 725));
            mainFrame.add(mainPanel);
            mainFrame.pack();
            mainFrame.setVisible(true);
        });
    }
}
