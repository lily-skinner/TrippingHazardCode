import data.RobotController;
import data.model.Status;
import ui.logic.MapHandler;
import ui.logic.ToggleNotifier;
import ui.panel.MainPanel;
import ui.panel.MovementControlsPanel;
import ui.panel.StatsPanel;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

public class Main {

    private static final ToggleNotifier toggleNotifier = new ToggleNotifier();
    private static final MapHandler mapHandler = new MapHandler(500, 400);

    private static final StatsPanel statsPanel = new StatsPanel();
    private static final MovementControlsPanel movementControlsPanel = new MovementControlsPanel(toggleNotifier);

    public static void main(String[] args) {
        // TODO: If initial connection fails, do not start UI

        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                try {
                    Status status = RobotController.getStatus();
                    statsPanel.updateStats(status);
                    // TODO: Refresh map when new commands are available
                    // mapHandler.updateMap(status.cmdSequence(), status.cmdTimes());
                } catch (IOException | InterruptedException e) {
                    // TODO: Handle error
                    System.err.println(e.getMessage());
                }
            }
        };
        Timer timer = new Timer();
        timer.schedule(timerTask, 0, 1000);

        SwingUtilities.invokeLater(() -> {
            JFrame mainFrame = new JFrame("Tripping Hazard");
            mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            mainFrame.setMinimumSize(new Dimension(800, 500));
            mainFrame.add(new MainPanel(statsPanel, movementControlsPanel, toggleNotifier, mapHandler));
            mainFrame.pack();
            mainFrame.setVisible(true);
        });
    }
}
