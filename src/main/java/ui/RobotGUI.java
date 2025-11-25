import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.Border;

// import RobotGUI.Button.buttonActions;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Random;

// only awt, swing, and javafx are allowed to be used for gui imports

public class RobotGUI extends JPanel {
    private final String robotIP = "http://192.168.1.1/";

    private ToggleButton[][] moveButtonStates;
    private ToggleButton lineFollowingButton;
    private JPanel leftSensorDisplay;
    private JPanel rightSensorDisplay;
    private JLabel sonarSensorDisplay;
    private ArrayList<movementDirections> directionList;
    private ArrayList<Double> movementTimesList;
    private mapHandler mapHandler;


    enum movementDirections {moveForward, moveBackward, moveLeft, moveRight, turnLeft, turnRight, nullMovement};

    public static void main(String[] args) {
        JFrame frame = new JFrame("Robot Controller");
        // frame.setPreferedSize(800,600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(new RobotGUI());
        frame.pack();
        frame.setVisible(true);
    }

    public RobotGUI() {
        // TODO: call any constructors for the robot here.
        directionList = new ArrayList<movementDirections>();
        movementTimesList = new ArrayList<Double>();
        // map handler constructor is in the gui set up map

        this.setLayout(new BorderLayout());
        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new BorderLayout());
        JPanel westPanel = new JPanel();
        westPanel.setLayout(new BorderLayout());
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BorderLayout());
        westPanel.add(buttonsPanel, BorderLayout.SOUTH);
        JPanel sensorPanel = new JPanel();
        sensorPanel.setLayout(new BorderLayout());
        westPanel.add(sensorPanel, BorderLayout.NORTH);

        this.add(westPanel, BorderLayout.WEST);
        this.add(eastPanel, BorderLayout.EAST);

        // bottom left movebuttons
        JPanel moveButtons = new JPanel();
        moveButtons.setLayout(new GridLayout(2, 3));
        this.moveButtonStates = new ToggleButton[2][3];

        ButtonListener buttonListener = new ButtonListener();

        for (int row = 0; row < moveButtonStates.length; row++) {
            for (int col = 0; col < moveButtonStates[row].length; col++) {
                moveButtonStates[row][col] = new ToggleButton();
                moveButtonStates[row][col].addActionListener(buttonListener);
                moveButtons.add(moveButtonStates[row][col]);
                moveButtonStates[row][col].setPreferredSize(new Dimension(100, 100));
                moveButtonStates[row][col].setBackground(new Color(212, 212, 212));
                moveButtonStates[row][col].setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
            }
        }
        // set HTTP codes
        // TODO: Update with the correct http codes

        moveButtonStates[0][0].setHTTPAppend("leftSpot"); // q
        moveButtonStates[0][1].setHTTPAppend("forward"); // w
        moveButtonStates[0][2].setHTTPAppend("rightSpot"); // e
        moveButtonStates[1][0].setHTTPAppend("left"); // a
        moveButtonStates[1][1].setHTTPAppend("backwards"); // s
        moveButtonStates[1][2].setHTTPAppend("right"); // d

        // moveButtonStates[0][0].setHTTPAppend("turnLeft"); // q
        // moveButtonStates[0][1].setHTTPAppend("moveForward"); // w
        // moveButtonStates[0][2].setHTTPAppend("turnRight"); // e
        // moveButtonStates[1][0].setHTTPAppend("moveLeft"); // a
        // moveButtonStates[1][1].setHTTPAppend("moveBackwards"); // s
        // moveButtonStates[1][2].setHTTPAppend("moveRight"); // d

        // set text on buttons
        moveButtonStates[0][0].setText("↶");
        moveButtonStates[0][1].setText("↑");
        moveButtonStates[0][2].setText("↷");
        moveButtonStates[1][0].setText("←");
        moveButtonStates[1][1].setText("↓");
        moveButtonStates[1][2].setText("→");

        // westPanel.add(moveButtons, BOTTOM_ALIGNMENT);
        buttonsPanel.add(moveButtons, BorderLayout.SOUTH);
        // moveButtons set up

        // line following button
        lineFollowingButton = new ToggleButton();
        lineFollowingButton.addActionListener(buttonListener);
        buttonsPanel.add(lineFollowingButton, BorderLayout.NORTH);
        lineFollowingButton.setPreferredSize(new Dimension(300, 100));
        lineFollowingButton.setHTTPAppend("followLine"); // TODO: Update line follow url
        lineFollowingButton.setText("Toggle Line Following");
        lineFollowingButton.setBackground(new Color(212, 212, 212));
        lineFollowingButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        // line following button set up

        // set up sensor panel
        leftSensorDisplay = new JPanel();
        rightSensorDisplay = new JPanel();
        sonarSensorDisplay = new JLabel("ERROR: TEXT NOT SET UP",0);
        leftSensorDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        rightSensorDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        sonarSensorDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        sensorPanel.add(leftSensorDisplay, BorderLayout.WEST);
        sensorPanel.add(rightSensorDisplay, BorderLayout.EAST);
        sensorPanel.add(sonarSensorDisplay, BorderLayout.SOUTH);
        leftSensorDisplay.setPreferredSize(new Dimension(150,100));
        rightSensorDisplay.setPreferredSize(new Dimension(150, 100));
        sonarSensorDisplay.setPreferredSize(new Dimension(300, 100));
        // end sensor panel

        // TODO: Remove:
        {
            Random random = new Random();
            int L = random.nextInt(255);
            int R = random.nextInt(255);
            leftSensorDisplay.setBackground(new Color(L, L, L));
            rightSensorDisplay.setBackground(new Color(R, R, R));
            sonarSensorDisplay.setText("12345 cm to wall");
        }
        // end remove

        // set up map
        JPanel mapDisplay = new JPanel();
        eastPanel.add(mapDisplay, BorderLayout.NORTH);
        mapDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        mapDisplay.setPreferredSize(new Dimension(450, 450));
        this.mapHandler = new mapHandler(mapDisplay.getWidth(), mapDisplay.getHeight());

        JPanel mapStats = new JPanel();
        eastPanel.add(mapStats, BorderLayout.SOUTH);
        mapStats.setPreferredSize(new Dimension(450,50));
        mapStats.setBorder(BorderFactory.createLineBorder(Color.BLACK,2));

        // JButton turningSpeedTuningLeft = new JButton();
        // JButton turningSpeedTuningRight = new JButton();
        Button rightTuningButton = new Button(RobotGUI.Button.buttonActions.increaseRadiansPerSecond);
        Button leftTuningButton = new Button(RobotGUI.Button.buttonActions.decreaseRadiansPerSecond);
        Button reloadMapButton = new Button(RobotGUI.Button.buttonActions.reloadMap);

        rightTuningButton.setText("+");
        leftTuningButton.setText("-");
        reloadMapButton.setText("🗘");

        MapButtonListener mapButtonListener = new MapButtonListener();
        rightTuningButton.addActionListener(mapButtonListener);
        leftTuningButton.addActionListener(mapButtonListener);
        reloadMapButton.addActionListener(mapButtonListener);

        JPanel tuningPannel = new JPanel();
        mapStats.add(tuningPannel, BorderLayout.EAST);
        
        rightTuningButton.setPreferredSize(new Dimension(75,50));
        leftTuningButton.setPreferredSize(new Dimension(75,50));
        reloadMapButton.setPreferredSize(new Dimension(75,50));
        
        tuningPannel.add(rightTuningButton, BorderLayout.EAST);
        tuningPannel.add(leftTuningButton, BorderLayout.WEST);
        mapStats.add(reloadMapButton, BorderLayout.WEST);
        
        JLabel turningSpeedDisplay = new JLabel();
        turningSpeedDisplay.setText(String.valueOf(mapHandler.getRadiansPerSecond())); // set the starting speed to the beginning speed
        tuningPannel.add(turningSpeedDisplay, BorderLayout.CENTER);



        
        // // TODO: Display for turning speed
        // // TODO: refresh map button

        // // end map

        // sensorPullLoop();
    }

    public void updateSensors() {
        // TODO: Add sensor reading here for all sensors
        // int leftSensorReading;
        // int rightSensorReading;
        // int sonarSensorReading;

        // leftSensorDisplay.setBackground(new Color(leftSensorReading * 255, leftSensorReading * 255, leftSensorReading * 255));
        // rightSensorDisplay.setBackground(new Color(rightSensorReading * 255, rightSensorReading * 255, rightSensorReading * 255));
        // sonarSensorDisplay.setText(sonarSensorReading + " cm to wall");
        // http getStatus
        // Status robotStatus = RobotController.getStatus();
        // TODO: Get a demo output of the sensor values. 

    }

    public void updateMap() {
        // TODO: Update map
        // TODO: Update robotController.java to have a getMoves function that holds all movemnet values.
        // mapHandler.updateMap(directionList, movementTimesList);
    }

    private void sensorPullLoop() {
        final int refreshesPerSecond = 5;

        while (true) { // TODO: Change to allow user to exit this loop
            updateMap();
            updateSensors();
            System.out.println("Refreshed display"); // TODO: Remove debug code
            try {
                Thread.sleep(1000 / refreshesPerSecond);
            } catch (InterruptedException e) {
                System.err.println(e);
            }
        }
    }

    /**
     * Toggle buttons
     */
    private class ButtonListener implements ActionListener {
		@Override
		public void actionPerformed(ActionEvent e) {
            ToggleButton button = (ToggleButton)e.getSource();
            if (!button.getPressed()) { // button is being pressed from an unpressed state
                unpressButtons();
                button.setPressed(true);
                button.setBackground(new Color(49, 212, 146));

                System.out.println(robotIP + button.getHTTPAppend()); // TODO: Remove debug code and uncomment http code
                // HttpClient client = HttpClient.newBuilder()
                //     .connectTimeout(Duration.ofSeconds(5))
                //     .build();

                //     HttpRequest req = HttpRequest.newBuilder()
                //             .uri(URI.create(robotIP + button.getHTTPAppend()))
                //             .timeout(Duration.ofSeconds(10))
                //             .GET()
                //             .build();

                //     HttpResponse<String> res;
                //     try {
                //         res = client.send(req, HttpResponse.BodyHandlers.ofString());
                //         System.out.println("Body: " + res.body());
                //     } catch (IOException | InterruptedException error) {
                //         error.printStackTrace();
                //     }
                
            } else { // button is being unpressed, and robot needs to stop
                unpressButtons();
                System.out.println(robotIP + "stop"); // TODO: Remove debug code and uncomment http code
                // HttpClient client = HttpClient.newBuilder()
                //     .connectTimeout(Duration.ofSeconds(5))
                //     .build();

                //     HttpRequest req = HttpRequest.newBuilder()
                //             .uri(URI.create(robotIP + "stop"))
                //             .timeout(Duration.ofSeconds(10))
                //             .GET()
                //             .build();

                //     HttpResponse<String> res;
                //     try {
                //         res = client.send(req, HttpResponse.BodyHandlers.ofString());
                //         System.out.println("Body: " + res.body());
                //     } catch (IOException | InterruptedException error) {
                //         error.printStackTrace();
                //     }
            }
        }
	}
    
    private void unpressButtons() {
        for (int row = 0; row < moveButtonStates.length; row++) {
            for (int col = 0; col < moveButtonStates[row].length; col++) {
                moveButtonStates[row][col].setPressed(false);
                moveButtonStates[row][col].setBackground(new Color(212,212,212));
            }
        }
        lineFollowingButton.setPressed(false);
        lineFollowingButton.setBackground(new Color(212,212,212));
        // TODO: Reset color background color
    }

    /**
     * Tuning buttons for map turning speed
     */
    public class MapButtonListener implements ActionListener {
        private final double tuningValue = .01;
        
        public void actionPerformed(ActionEvent e) {
            Button button = (Button)e.getSource();

            if (e.getActionCommand().equals(RobotGUI.Button.buttonActions.reloadMap)) {
                mapHandler.refreshMap(directionList, movementTimesList);

            } else if (e.getActionCommand().equals(RobotGUI.Button.buttonActions.increaseRadiansPerSecond)) {
                mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() + tuningValue);

            } else if (button.getButtonAction() == RobotGUI.Button.buttonActions.decreaseRadiansPerSecond) {
                mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() - tuningValue);

            }
        }
    }

    /**
     * Press button used for map buttons
     */
    public class Button extends JButton {
        public enum buttonActions {increaseRadiansPerSecond, decreaseRadiansPerSecond, reloadMap};
        private buttonActions buttonAction;
        
        public Button(buttonActions action) {
            this.buttonAction = action;
        }

        public buttonActions getButtonAction() {
            return buttonAction;
        }
    }

    /**
     * Toggle button used for movement commands
     */
    private class ToggleButton extends JButton {
        private boolean pressed;
        private String httpAppend;

        public ToggleButton() {
            this.pressed = false;
        }

        /**
         * The http code for movement. IE: you would use 12.34.56.78/button.getHTTPAppend()
         * @param httpAppend HTTP parameter for the button
         */
        public void setHTTPAppend(String httpAppend) {
            this.httpAppend = httpAppend;
        }

        /**
         * The http code for movement. IE: you would use 12.34.56.78/button.getHTTPAppend()
         * @return httpAppend HTTP paramater for the button
         */
        public String getHTTPAppend() {
            return httpAppend;
        }

        public void setPressed(boolean pressed) {
            this.pressed = pressed;
        }

        public boolean getPressed() {
            return pressed;
        }
    }
    
}
