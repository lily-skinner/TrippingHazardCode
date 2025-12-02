package ui.panel;

import data.RobotController;
import ui.component.ToggleButton;
import ui.logic.ToggleNotifier;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class ControlsPanel extends JPanel {

    public ControlsPanel(StatsPanel statsPanel, MovementControlsPanel movementControlsPanel, ToggleNotifier toggleNotifier) {
        setLayout(new BorderLayout());

        ToggleButton lineFollowingToggle = new ToggleButton("Follow line", toggleNotifier);
        lineFollowingToggle.setPreferredSize(new Dimension(300, 100));
        lineFollowingToggle.setFont(this.getFont().deriveFont(14f));
        lineFollowingToggle.addActionListener(_ -> {
            try {
                if (lineFollowingToggle.isToggled()) {
                    RobotController.stop();
                } else {
                    RobotController.followLine();
                }
                lineFollowingToggle.toggle();
            } catch (IOException | InterruptedException e) {
                // TODO: Handle error
                System.err.println(e.getMessage());
            }
        });
        add(lineFollowingToggle, BorderLayout.NORTH);

        add(movementControlsPanel, BorderLayout.SOUTH);
    }
}
