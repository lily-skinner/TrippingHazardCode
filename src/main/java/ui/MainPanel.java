package ui;

import data.RobotController;
import data.model.MovementCommand;
import data.model.Status;
import ui.component.SimpleButton;
import ui.component.StatusItem;
import ui.component.ToggleButton;
import ui.logic.MapHandler;
import ui.logic.ToggleNotifier;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.io.IOException;

public class MainPanel extends JPanel {

    private final ToggleNotifier toggleNotifier;
    private final JPanel movementControlsPanel = new JPanel(new GridLayout(2, 3));
    private final double tuningValue = .01;

    private final StatusItem rightIr = new StatusItem("Right IR Sensor", "_");
    private final StatusItem leftIr = new StatusItem("Left IR Sensor", "_");
    private final StatusItem sonarDistance = new StatusItem("Sonar distance", "_");

    public MainPanel(ToggleNotifier toggleNotifier, MapHandler mapHandler) {
        this.toggleNotifier = toggleNotifier;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));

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
        JPanel controlsPanel = new JPanel(new BorderLayout());
        controlsPanel.add(lineFollowingToggle, BorderLayout.NORTH);

        controlsPanel.add(movementControlsPanel, BorderLayout.SOUTH);
        addToggleButton("↶", MovementCommand.ROTATE_LEFT);
        addToggleButton("↑", MovementCommand.FORWARD);
        addToggleButton("↷", MovementCommand.ROTATE_RIGHT);
        addToggleButton("←", MovementCommand.LEFT);
        addToggleButton("↓", MovementCommand.BACKWARDS);
        addToggleButton("→", MovementCommand.RIGHT);

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        JLabel title = new JLabel("Stats:");
        title.setFont(title.getFont().deriveFont(16f));
        title.setForeground(Theme.TEXT_COLOR);
        titlePanel.setBackground(Theme.BACKGROUND_COLOR);
        titlePanel.add(title);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, titlePanel.getPreferredSize().height));

        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setBackground(Theme.BACKGROUND_COLOR);
        statusPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        statusPanel.add(titlePanel);

        statusPanel.add(rightIr);
        rightIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, rightIr.getPreferredSize().height));
        statusPanel.add(leftIr);
        leftIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, leftIr.getPreferredSize().height));
        statusPanel.add(sonarDistance);
        sonarDistance.setMaximumSize(new Dimension(Integer.MAX_VALUE, sonarDistance.getPreferredSize().height));
        sonarDistance.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));


        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.add(statusPanel, BorderLayout.CENTER);
        westPanel.add(controlsPanel, BorderLayout.SOUTH);
        add(westPanel, BorderLayout.WEST);

        JPanel mapControlsPanel = new JPanel(new GridBagLayout());
        mapControlsPanel.setBackground(Theme.BACKGROUND_COLOR);

        JPanel innerPanel = new JPanel(new GridLayout(1,2));
        SimpleButton decreaseAngleButton = new SimpleButton("-");
        SimpleButton increaseAngleButton = new SimpleButton("+");
        decreaseAngleButton.addActionListener(_ -> mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() - tuningValue));
        decreaseAngleButton.setBorder(new MatteBorder(0, Theme.BORDER_THICKNESS*2, 0, Theme.BORDER_THICKNESS, Theme.BORDER_COLOR));
        increaseAngleButton.addActionListener(_ -> mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() + tuningValue));
        increaseAngleButton.setBorder(new MatteBorder(0, Theme.BORDER_THICKNESS, 0, Theme.BORDER_THICKNESS*2, Theme.BORDER_COLOR));
        innerPanel.add(decreaseAngleButton);
        innerPanel.add(increaseAngleButton);

        Dimension d = innerPanel.getPreferredSize();
        innerPanel.setMinimumSize(d);
        innerPanel.setPreferredSize(d);
        innerPanel.setMaximumSize(d);

        mapControlsPanel.add(innerPanel);
        mapControlsPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));

        JPanel mapPanel =  new JPanel();
        mapPanel.setBackground(Theme.BACKGROUND_COLOR);
        mapPanel.setPreferredSize(new Dimension(400, 100));
        mapPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));

        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.add(mapPanel, BorderLayout.CENTER);
        eastPanel.add(mapControlsPanel, BorderLayout.SOUTH);
        add(eastPanel, BorderLayout.CENTER);
    }

    private void addToggleButton(String label, MovementCommand movementCommand) {
        ToggleButton toggleButton = new ToggleButton(label, toggleNotifier);
        toggleButton.addActionListener(_ -> {
            try {
                if (toggleButton.isToggled()) {
                    RobotController.stop();
                } else {
                    switch (movementCommand) {
                        case FORWARD -> RobotController.moveForward();
                        case BACKWARDS -> RobotController.moveBackwards();
                        case LEFT -> RobotController.moveLeft();
                        case RIGHT -> RobotController.moveRight();
                        case ROTATE_LEFT -> RobotController.rotateLeft();
                        case ROTATE_RIGHT -> RobotController.rotateRight();
                    }
                }
                toggleButton.toggle();
            } catch (IOException | InterruptedException e) {
                // TODO: Handle error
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
