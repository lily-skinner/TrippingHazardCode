package ui;

import data.RobotController;
import data.model.MovementCommand;
import data.model.SpecialMovementCommand;
import data.model.Status;
import ui.component.StatusItem;
import ui.component.ToggleButton;
import ui.logic.MapHandler;
import ui.logic.ToggleNotifier;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class MainPanel extends JPanel {
    /*
     * Seconds to drive 88 cm
     * 5.57 4.95 5.14 5.16 4.83
     * 5.13 seconds on avarage to go 88 cm
     * 58.295454545 ms / cm average
     */
    private final double MS_PER_CM_SPEED = 58.295454545;

    private final ToggleNotifier toggleNotifier;
    private final RobotController robotController;
    private final MapHandler mapHandler;
    private final JPanel movementControlsPanel = new JPanel(new GridLayout(2, 3));
    private final JPanel specialMovementPannel = new JPanel(new GridLayout(1,5));
    private final JPanel mapPanel = new JPanel();
    private JPanel leftIRSensorDisplay;
    private JPanel rightIRSensorDisplay;
    private int irScalerLeftLow = 50;
    private scalerValues leftScaler = new scalerValues();
    private scalerValues rightScaler = new scalerValues();

    private final ArrayList<MovementCommand> directionList = new ArrayList<>();
    private final ArrayList<Double> movementTimesList = new ArrayList<>();
    private Point[] scaledMapPoints = new Point[0];
    private int reverseDistance = 10;
    private int motorSpeed = 100;
    private JTextField motorSpeedPercentage;
    private JSlider motorSlider;

    // fine ill change it to your stupid _. ERROR: Missing Value was better but whatever
    private final StatusItem rightIr = new StatusItem("Right IR Sensor", "_");  
    private final StatusItem leftIr = new StatusItem("Left IR Sensor", "_");
    private final StatusItem sonarDistance = new StatusItem("Sonar distance", "_");

    public MainPanel(ToggleNotifier toggleNotifier, RobotController robotController) {
        this.toggleNotifier = toggleNotifier;
        this.robotController = robotController;
        this.mapHandler = new MapHandler(550, 550);

        // Line following toggle
        ToggleButton lineFollowingToggle = new ToggleButton("Follow line", toggleNotifier);
        lineFollowingToggle.setPreferredSize(new Dimension(300, 100));
        lineFollowingToggle.addActionListener(_ -> {
            try {
                if (lineFollowingToggle.isToggled()) {
                    robotController.stop();
                } else {
                    robotController.followLine();
                }
                lineFollowingToggle.toggle();
            } catch (IOException | InterruptedException e) {
                System.err.println("ERROR: Line following button error: " + e.getMessage());
            }
        });

        // Movement controls panel
        addToggleButton("↶", MovementCommand.ROTATE_LEFT);
        addToggleButton("↑", MovementCommand.FORWARD);
        addToggleButton("↷", MovementCommand.ROTATE_RIGHT);
        addToggleButton("←", MovementCommand.LEFT);
        addToggleButton("↓", MovementCommand.BACKWARDS);
        addToggleButton("→", MovementCommand.RIGHT);

        // Special movement panel
        addToggleButton("Maze Solving", SpecialMovementCommand.SOLVE_MAZE);
        addToggleButton("Reverse Straight", SpecialMovementCommand.REVERSE);
        addToggleButton("Park In Box", SpecialMovementCommand.PARK_IN_BOX_FORWARD);
        addToggleButton("Lost Robot", SpecialMovementCommand.LOST_ROBOT);
        addToggleButton("Race Mode", SpecialMovementCommand.RACE_MODE);

        // Controls panel
        JPanel controlsPanel = new JPanel(new BorderLayout());
        controlsPanel.add(lineFollowingToggle, BorderLayout.NORTH);
        controlsPanel.add(movementControlsPanel, BorderLayout.SOUTH);

        // Stats title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        JLabel title = new JLabel("Stats:");
        title.setFont(title.getFont().deriveFont(16f));
        title.setForeground(Theme.TEXT_COLOR);
        titlePanel.setBackground(Theme.BACKGROUND_COLOR);
        titlePanel.add(title);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, titlePanel.getPreferredSize().height));

        // Status panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setBackground(Theme.BACKGROUND_COLOR);
        statusPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        rightIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, rightIr.getPreferredSize().height));
        leftIr.setMaximumSize(new Dimension(Integer.MAX_VALUE, leftIr.getPreferredSize().height));
        sonarDistance.setMaximumSize(new Dimension(Integer.MAX_VALUE, sonarDistance.getPreferredSize().height));
        statusPanel.add(titlePanel);
        statusPanel.add(rightIr);
        statusPanel.add(leftIr);
        statusPanel.add(sonarDistance);

        // Intuitive sensor displays
        /*
         * Please don't remove this glorious leader. This code is interesting and takes up empty space. 
         * But if you hate me and remove this code (which you would never do), 
         * also remove the updating code in the update sensors method (or just comment it out because this looks great in the UI)
         */
        JPanel sensorDisplayPanel = new JPanel(new BorderLayout());
        leftIRSensorDisplay = new JPanel();
        rightIRSensorDisplay = new JPanel();
        sensorDisplayPanel.add(leftIRSensorDisplay, BorderLayout.WEST);
        sensorDisplayPanel.add(rightIRSensorDisplay, BorderLayout.EAST);
        statusPanel.add(sensorDisplayPanel, BorderLayout.SOUTH);
        sensorDisplayPanel.setBackground(Theme.BACKGROUND_COLOR);
        leftIRSensorDisplay.setBackground(Theme.BACKGROUND_LIGHT_VARIANT_COLOR);
        rightIRSensorDisplay.setBackground(Theme.BACKGROUND_LIGHT_VARIANT_COLOR);
        leftIRSensorDisplay.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        rightIRSensorDisplay.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        leftIRSensorDisplay.setPreferredSize(new Dimension(148, 148));
        rightIRSensorDisplay.setPreferredSize(new Dimension(148, 148));
        
        // West panel
        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.add(statusPanel, BorderLayout.CENTER);
        westPanel.add(controlsPanel, BorderLayout.SOUTH);

        // Map panel
        mapPanel.setBackground(Theme.BACKGROUND_COLOR);
        mapPanel.setPreferredSize(new Dimension(550, 550));
        mapPanel.setMinimumSize(new Dimension(550, 550));
        mapPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        JPanel linePanel = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.RED);
                if (scaledMapPoints != null && scaledMapPoints.length > 1) {
                    for (int i = 0; i < scaledMapPoints.length - 1; i++) {
                        g.drawLine(
                            (int) scaledMapPoints[i].getX() + getWidth()/2,
                            (int) scaledMapPoints[i].getY() + getHeight()/2,
                            (int) scaledMapPoints[i+1].getX() + getWidth()/2,
                            (int) scaledMapPoints[i+1].getY() + getHeight()/2
                        );
                    }
                }
            }
        };
        linePanel.setPreferredSize(new Dimension(550, 550));
        linePanel.setMinimumSize(new Dimension(550, 550));
        linePanel.setBackground(Theme.BACKGROUND_LIGHT_VARIANT_COLOR);
        mapPanel.add(linePanel, BorderLayout.CENTER);


        // Motor speed slider
        motorSpeedPercentage = new JTextField(3);
        final int maximumMotorSpeed = 300;
        final int defaultMotorSpeed = 100;
        motorSlider = new JSlider(0, maximumMotorSpeed, defaultMotorSpeed);
        motorSlider.setMajorTickSpacing(100);
        motorSlider.setMinorTickSpacing(10);
        motorSlider.setPaintTicks(true);

        motorSlider.addChangeListener(event -> {
            JSlider slider = (JSlider) event.getSource();
            try {
                if (!slider.getValueIsAdjusting()) {
                    robotController.updateMotorSpeed(slider.getValue());
                    mapHandler.setMotorSpeedModifier(slider.getValue());
                }
                motorSpeedPercentage.setText(String.valueOf(motorSlider.getValue()));
                this.motorSpeed = motorSlider.getValue();
            } catch (IOException | InterruptedException e) {
                System.err.println("ERROR: Motor slider error: " + e.getMessage());
            }
        });

        motorSpeedPercentage.addActionListener(e -> {
            try {
                motorSlider.setValue(Math.max(0, Math.min(300, Integer.parseInt(motorSpeedPercentage.getText()))));
                motorSpeedPercentage.setText(String.valueOf(Math.max(0, Math.min(300, Integer.parseInt(motorSpeedPercentage.getText())))));
                this.motorSpeed = motorSlider.getValue();
            } catch (NumberFormatException error) {
                System.err.println("ERROR: Motor speed display error: " + error.getMessage());
            }
        });

        // Motor speed text
        JPanel motorSpeedDisplay = new JPanel(new BorderLayout());
        JLabel text = new JLabel("Motor speed:");
        JLabel percentage = new JLabel("%");
        motorSpeedPercentage.setText("100");
        motorSpeedDisplay.add(text, BorderLayout.WEST);
        motorSpeedDisplay.add(motorSpeedPercentage, BorderLayout.CENTER);
        motorSpeedDisplay.add(percentage, BorderLayout.EAST);

        motorSlider.setBackground(Theme.BACKGROUND_COLOR);
        motorSpeedDisplay.setBackground(Theme.BACKGROUND_COLOR);
        motorSpeedPercentage.setBackground(Theme.BACKGROUND_LIGHT_VARIANT_COLOR);
        motorSpeedPercentage.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        text.setBackground(Theme.BACKGROUND_COLOR);
        percentage.setBackground(Theme.BACKGROUND_COLOR);
        specialMovementPannel.setBackground(Theme.BACKGROUND_COLOR);

        motorSpeedDisplay.setForeground(Theme.TEXT_COLOR);
        motorSpeedPercentage.setForeground(Theme.TEXT_COLOR);
        text.setForeground(Theme.TEXT_COLOR);
        percentage.setForeground(Theme.TEXT_COLOR);

        // Reverse distance display
        JLabel reverseDistanceText = new JLabel("Reverse distance (cm):");
        reverseDistanceText.setBackground(Theme.BACKGROUND_COLOR);
        reverseDistanceText.setForeground(Theme.TEXT_COLOR);
        JTextField reverseDistanceUserInput = new JTextField(5);
        reverseDistanceUserInput.setText("10");
        reverseDistanceUserInput.setBackground(Theme.BACKGROUND_LIGHT_VARIANT_COLOR);
        reverseDistanceUserInput.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        reverseDistanceUserInput.setForeground(Theme.TEXT_COLOR);

        reverseDistanceUserInput.addActionListener(e -> {
            try {
                if (Integer.parseInt(reverseDistanceUserInput.getText()) < 0) {
                    reverseDistanceUserInput.setText("0");
                    this.reverseDistance = 0;
                } else {
                    this.reverseDistance = Integer.parseInt(reverseDistanceUserInput.getText());
                }
            } catch (NumberFormatException error) {
                System.err.println("ERROR: Reverse distance input error: " + error.getMessage());
            }
        });

        JPanel reversePanel = new JPanel(new BorderLayout());
        reversePanel.setBackground(Theme.BACKGROUND_COLOR);
        reversePanel.add(reverseDistanceText, BorderLayout.WEST);
        reversePanel.add(reverseDistanceUserInput, BorderLayout.EAST);

        // East panel
        JPanel eastPanel = new JPanel(new BorderLayout());
        eastPanel.add(mapPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(specialMovementPannel, BorderLayout.NORTH);
        southPanel.setBackground(Theme.BACKGROUND_COLOR);

        JPanel motorControlPanel = new JPanel(new BorderLayout());
        southPanel.add(motorControlPanel, BorderLayout.EAST);
        southPanel.add(reversePanel, BorderLayout.WEST);
        motorControlPanel.add(motorSlider, BorderLayout.EAST);
        motorControlPanel.add(motorSpeedDisplay, BorderLayout.WEST);
        motorControlPanel.setBackground(Theme.BACKGROUND_COLOR);

        // This panel
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
        add(eastPanel, BorderLayout.CENTER);
        add(westPanel, BorderLayout.WEST);
        add(southPanel, BorderLayout.SOUTH);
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
                System.err.println("ERROR: Toggle button (movementCommand) error: " + e.getMessage());
            }
        });
        movementControlsPanel.add(toggleButton);
        toggleButton.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
    }

    private void addToggleButton(String label, SpecialMovementCommand specialMovementCommand) {
        ToggleButton toggleButton = new ToggleButton(label, toggleNotifier);
        toggleButton.addActionListener(_ -> {
            try {
                if (toggleButton.isToggled()) {
                    robotController.stop();
                } else {
                    switch (specialMovementCommand) {
                        case REVERSE -> {
                            motorSpeedPercentage.setText("100");
                            motorSlider.setValue(100);
                            robotController.updateMotorSpeed(100);
                            robotController.reverse((int) (MS_PER_CM_SPEED * reverseDistance));
                        }
                        case PARK_IN_BOX_FORWARD -> robotController.parkInBoxForward();
                        case SOLVE_MAZE -> robotController.solveMaze();
                        case LOST_ROBOT -> robotController.lostRobot();
                        case RACE_MODE -> robotController.raceMode();
                    }
                }
                toggleButton.toggle();
            } catch (IOException | InterruptedException e) {
                System.err.println("ERROR: Toggle button (specialMovementCommand) error: " + e.getMessage());
            }
        });
        specialMovementPannel.add(toggleButton);
        toggleButton.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
    }
    // TODO: Remove only at the very end. Might use later
    // private void addPushButton(String label, SpecialMovementCommand specialMovementCommand) {
    //     SimpleButton simpleButton = new SimpleButton(label);
    //     simpleButton.addActionListener(_ -> {
    //         try {
    //             switch (specialMovementCommand) {
    //                 case REVERSE -> robotController.reverse();
    //                 case REVERSE_CORNER -> robotController.reverseCorner();
    //                 case THREE_POINT_TURN -> robotController.threePointTurn();
    //                 case U_TURN -> robotController.uTurn();
    //                 case PARK_IN_BOX_FORWARD -> robotController.parkInBoxForward();
    //                 case EMERGENCY_STOP -> robotController.stop();
    //             }
    //         } catch (IOException | InterruptedException e) {
    //             System.err.println("Push button error:\n" + e.getMessage());
    //         }
    //     });
    //     specialMovementPannel.add(simpleButton);
    // }

    /**
     * Update the stats in the UI with new values
     * @param status Current robot status
     */
    public void updateStats(Status status) {
        rightIr.updateValue(String.valueOf(status.irRightAnalog()));
        leftIr.updateValue(String.valueOf(status.irLeftAnalog()));
        sonarDistance.updateValue(String.valueOf(status.sonarDistance()));
        // glorious leader would never remove my code:

        leftScaler.updateValues(status.irLeftAnalog());
        rightScaler.updateValues(status.irRightAnalog());
        int leftRGBValue = 255 - (int) ((double) (status.irLeftAnalog() - leftScaler.getLow()) / (double) (leftScaler.getHigh() - leftScaler.getLow()) * 255);
        int rightRGBValue = 255 - (int) ((double) (status.irRightAnalog() - rightScaler.getLow()) / (double) (rightScaler.getHigh() - rightScaler.getLow()) * 255);

        // System.out.println("Left");
        // System.out.println("Raw: " + status.irLeftAnalog() + " Scaled: " + leftRGBValue);
        // System.err.println("(" + leftScaler.getLow() + ", " + leftScaler.getHigh() + ")");
        // System.out.println("Right");
        // System.out.println("Raw: " + status.irRightAnalog() + " Scaled: " + rightRGBValue);
        // System.err.println("(" + rightScaler.getLow() + ", " + rightScaler.getHigh() + ")");

        leftIRSensorDisplay.setBackground(new Color(leftRGBValue, leftRGBValue, leftRGBValue));
        rightIRSensorDisplay.setBackground(new Color(rightRGBValue, rightRGBValue, rightRGBValue));
    }

    /**
     * Update the map
     * @param status Current robot status
     */
    public void updateMap(Status status) {
        long[] updatedRobotMovementTimes = status.cmdTimes();
        char[] updatedRobotMovementDirections = status.cmdSequence();

        for (long l : updatedRobotMovementTimes) {
            this.movementTimesList.add(((double) l) / 1000.0);
        }
        for (char c : updatedRobotMovementDirections) {
            if (c == 'w') {
                this.directionList.add(MovementCommand.FORWARD);
            } else if (c == 'a') {
                this.directionList.add(MovementCommand.LEFT);
            } else if (c == 's') {
                this.directionList.add(MovementCommand.BACKWARDS);
            } else if (c == 'd') {
                this.directionList.add(MovementCommand.RIGHT);
            } else if (c == 'q') {
                this.directionList.add(MovementCommand.ROTATE_LEFT);
            } else if (c == 'e') {
                this.directionList.add(MovementCommand.ROTATE_RIGHT);
            } else if (c == 'x') {
                this.directionList.add(MovementCommand.STOP);
            }
        }


        mapHandler.updateMap(directionList, movementTimesList);
        this.scaledMapPoints = mapHandler.getMap(directionList, movementTimesList);
        mapPanel.revalidate();
        mapPanel.repaint();
        directionList.clear();
        movementTimesList.clear();
    }

    private class scalerValues {
        private final double decayAmount = .1;
        private double low;
        private double high;
        public scalerValues(int low, int high) {
            this.low = low;
            this.high = high;
        }

        public scalerValues() {}

        /**
         * Updates values with min/max. 
         * @param newValue
         */
        public void updateValues(int newValue) {
            this.low += decayAmount;
            this.high -= decayAmount;
            this.low = Math.min(this.low, newValue);
            this.high = Math.max(this.high, newValue);
        }

        public int getLow() {
            return Math.max(0, (int)low);
        }

        public int getHigh() {
            return (int)high;
        }
    }

    /**
     * Adds 1 random movement direction and time to the map.
     */
    private void debugMap() {
        Random rng = new Random();
        movementTimesList.add(movementTimesList.getLast() + rng.nextDouble(10));
        int randomNumber = rng.nextInt(6);
        if (randomNumber == 0) {
            directionList.add(MovementCommand.FORWARD);
            System.out.println("Forward");
        } else if (randomNumber == 1) {
            directionList.add(MovementCommand.LEFT);
            System.out.println("Left");
        } else if (randomNumber == 2) {
            directionList.add(MovementCommand.BACKWARDS);
            System.out.println("Backward");
        } else if (randomNumber == 3) {
            directionList.add(MovementCommand.RIGHT);
            System.out.println("Right");
        } else if (randomNumber == 4) {
            directionList.add(MovementCommand.ROTATE_LEFT);
            System.out.println("Rotate Left");
        } else {
            directionList.add(MovementCommand.ROTATE_RIGHT);
            System.out.println("Rotate Right");
        }
    }
}
