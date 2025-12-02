package ui.panel;

import data.RobotController;
import data.model.MovementCommand;
import ui.component.ToggleButton;
import ui.logic.ToggleNotifier;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class MovementControlsPanel extends JPanel {

    private final ToggleNotifier toggleNotifier;

    public MovementControlsPanel(ToggleNotifier toggleNotifier) {
        this.toggleNotifier = toggleNotifier;

        setLayout(new GridLayout(2, 3));
        addToggleButton("↶", MovementCommand.ROTATE_LEFT);
        addToggleButton("↑", MovementCommand.FORWARD);
        addToggleButton("↷", MovementCommand.ROTATE_RIGHT);
        addToggleButton("←", MovementCommand.LEFT);
        addToggleButton("↓", MovementCommand.BACKWARDS);
        addToggleButton("→", MovementCommand.RIGHT);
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
        add(toggleButton);
    }
}
