package ui;

import data.RobotController;
import data.model.MovementCommand;
import data.model.Status;
import ui.component.SimpleButton;
import ui.component.StatusItem;
import ui.component.ToggleButton;
import ui.logic.ToggleNotifier;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.io.IOException;

public class MainPanel extends JPanel {

    private final ToggleNotifier toggleNotifier;
    private final RobotController robotController;

    private final double tuningValue = .01;

    private final JPanel movementControlsPanel = new JPanel(new GridLayout(2, 3));

    private final StatusItem rightIr = new StatusItem("Right IR Sensor", "_");
    private final StatusItem leftIr = new StatusItem("Left IR Sensor", "_");
    private final StatusItem sonarDistance = new StatusItem("Sonar distance", "_");

    public MainPanel(ToggleNotifier toggleNotifier, RobotController robotController) {
        this.toggleNotifier = toggleNotifier;
        this.robotController = robotController;

        // Line following toggle
        ToggleButton lineFollowingToggle = new ToggleButton("Follow line", toggleNotifier);
        lineFollowingToggle.setPreferredSize(new Dimension(300, 100));
        lineFollowingToggle.setFont(this.getFont().deriveFont(14f));
        lineFollowingToggle.addActionListener(_ -> {
            try {
                if (lineFollowingToggle.isToggled()) {
                    robotController.stop();
                } else {
                    robotController.followLine();
                }
                lineFollowingToggle.toggle();
            } catch (IOException | InterruptedException e) {
                // TODO: Display an error in the UI
                System.err.println(e.getMessage());
            }
        });

        // Controls panel
        JPanel controlsPanel = new JPanel(new BorderLayout());
        controlsPanel.add(lineFollowingToggle, BorderLayout.NORTH);
        controlsPanel.add(movementControlsPanel, BorderLayout.SOUTH);
        addToggleButton("↶", MovementCommand.ROTATE_LEFT);
        addToggleButton("↑", MovementCommand.FORWARD);
        addToggleButton("↷", MovementCommand.ROTATE_RIGHT);
        addToggleButton("←", MovementCommand.LEFT);
        addToggleButton("↓", MovementCommand.BACKWARDS);
        addToggleButton("→", MovementCommand.RIGHT);

        // Stats title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        JLabel title = new JLabel("Stats:");
        title.setFont(title.getFont().deriveFont(16f));
        title.setForeground(Theme.TEXT_COLOR);
        titlePanel.setBackground(Theme.BACKGROUND_COLOR);
        titlePanel.add(title);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, titlePanel.getPreferredSize().height));

        // Status panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setBackground(Theme.BACKGROUND_COLOR);
        statusPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        statusPanel.add(titlePanel);
        rightIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, rightIr.getPreferredSize().height));
        leftIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, leftIr.getPreferredSize().height));
        sonarDistance.setMaximumSize(new Dimension(Integer.MAX_VALUE, sonarDistance.getPreferredSize().height));
        sonarDistance.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        statusPanel.add(rightIr);
        statusPanel.add(leftIr);
        statusPanel.add(sonarDistance);

        // West panel
        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.add(statusPanel, BorderLayout.CENTER);
        westPanel.add(controlsPanel, BorderLayout.SOUTH);

        // Inner map controls panel
        JPanel innerPanel = new JPanel(new GridLayout(1,2));
        SimpleButton decreaseAngleButton = new SimpleButton("-");
        SimpleButton increaseAngleButton = new SimpleButton("+");
//        decreaseAngleButton.addActionListener(_ -> mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() - tuningValue));
        decreaseAngleButton.setBorder(new MatteBorder(0, Theme.BORDER_THICKNESS*2, 0, Theme.BORDER_THICKNESS, Theme.BORDER_COLOR));
//        increaseAngleButton.addActionListener(_ -> mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() + tuningValue));
        increaseAngleButton.setBorder(new MatteBorder(0, Theme.BORDER_THICKNESS, 0, Theme.BORDER_THICKNESS*2, Theme.BORDER_COLOR));
        innerPanel.add(decreaseAngleButton);
        innerPanel.add(increaseAngleButton);
        Dimension d = innerPanel.getPreferredSize();
        innerPanel.setMinimumSize(d);
        innerPanel.setPreferredSize(d);
        innerPanel.setMaximumSize(d);

        // Map controls panel
        JPanel mapControlsPanel = new JPanel(new GridBagLayout());
        mapControlsPanel.setBackground(Theme.BACKGROUND_COLOR);
        mapControlsPanel.add(innerPanel);
        mapControlsPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));

        // Map panel
        JPanel mapPanel =  new JPanel();
        mapPanel.setBackground(Theme.BACKGROUND_COLOR);
        mapPanel.setPreferredSize(new Dimension(400, 100));
        mapPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));

        // East panel
        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.add(mapPanel, BorderLayout.CENTER);
        eastPanel.add(mapControlsPanel, BorderLayout.SOUTH);

        // This panel
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        add(eastPanel, BorderLayout.CENTER);
        add(westPanel, BorderLayout.WEST);
    }

    private void addToggleButton(String label, MovementCommand movementCommand) {
        ToggleButton toggleButton = new ToggleButton(label, toggleNotifier);
        toggleButton.addActionListener(_ -> {
            try {
                if (toggleButton.isToggled()) {
                    robotController.stop();
                } else {
                    switch (movementCommand) {
                        case FORWARD -> robotController.moveForward();
                        case BACKWARDS -> robotController.moveBackwards();
                        case LEFT -> robotController.moveLeft();
                        case RIGHT -> robotController.moveRight();
                        case ROTATE_LEFT -> robotController.rotateLeft();
                        case ROTATE_RIGHT -> robotController.rotateRight();
                    }
                }
                toggleButton.toggle();
            } catch (IOException | InterruptedException e) {
                // TODO: Display an error in the UI
                System.err.println(e.getMessage());
            }
        });
        movementControlsPanel.add(toggleButton);
    }

    public void updateStats(Status status) {
        rightIr.updateValue(String.valueOf(status.irRightAnalog()));
        leftIr.updateValue(String.valueOf(status.irLeftAnalog()));
        sonarDistance.updateValue(String.valueOf(status.sonarDistance()));
    }
}
