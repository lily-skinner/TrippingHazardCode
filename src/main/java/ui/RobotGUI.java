import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.Border;

// import RobotGUI.Button.buttonActions;

import java.awt.BorderLayout;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Line2D;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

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
    private JLabel turningSpeedDisplay;
    private JPanel mapDisplay;
    private Point[] scaledMapPoints;
    // using final color methods would make updating colors easy. not needed tho
    // private final Color primaryColor;
    // private final Color secondaryColor;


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
        scaledMapPoints = new Point[0];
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

        // TODO: Get map displaying. its stuck at 0x0 pixels, no matter what. even if the prefered size is set. idk what to do to fix it. there are 2 ai generated map methods at the bottom but none work. 
        // set up map
        // mapDisplay = new JPanel();
        // mapDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        // eastPanel.add(mapDisplay, BorderLayout.NORTH);
        // mapDisplay.setPreferredSize(new Dimension(450, 450));
        // this.mapHandler = new mapHandler(450,450);
        // LinePanel linePanel = new LinePanel();
        // linePanel.setPreferredSize(new Dimension(450,450));
        // mapDisplay.add(linePanel);

        // mapDisplay.revalidate();
        // mapDisplay = new JPanel();
        // eastPanel.add(mapDisplay, BorderLayout.NORTH);
        // mapDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        // mapDisplay.setPreferredSize(new Dimension(450, 450));
        // // this.mapHandler = new mapHandler(mapDisplay.getWidth(), mapDisplay.getHeight());
        // this.mapHandler = new mapHandler(450,450);
        // LinePanel linePanel = new LinePanel();
        // // linePanel.setPreferredSize(new Dimension(mapDisplay.getWidth(), mapDisplay.getHeight()));
        // linePanel.setPreferredSize(new Dimension(450,450));
        // mapDisplay.add(linePanel);
        // mapDisplay.revalidate();
        // for(int i = 0; i < 100; i++) {
        //     System.out.println(mapDisplay.getWidth());

        // }
    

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
        
        turningSpeedDisplay = new JLabel();
        turningSpeedDisplay.setText(String.valueOf(mapHandler.getRadiansPerSecond()).substring(0, 5)); // set the starting speed to the beginning speed
        tuningPannel.add(turningSpeedDisplay, BorderLayout.CENTER);



        
        // // TODO: Display for turning speed
        // // TODO: refresh map button

        // // end map

        sensorPullLoop();
    }

    private void updateSensors() {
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
        // RobotController.getStatus();

    }

    private void updateMap() {
        // TODO: Update map
        // TODO: Update robotController.java to have a getMoves function that holds all movemnet values.
        // mapHandler.updateMap(directionList, movementTimesList);
        Random rng = new Random();
        int randomNumber = rng.nextInt(6);
        System.out.println(randomNumber);
        switch(randomNumber) {
            case 1:
                directionList.add(movementDirections.moveForward);
                return;
            case 2:
                directionList.add(movementDirections.moveLeft);
                return;
            case 3:
                directionList.add(movementDirections.moveBackward);
                return;
            case 4:
                directionList.add(movementDirections.moveRight);
                return;
            case 5:
                directionList.add(movementDirections.turnLeft);
                return;
            case 0:
                directionList.add(movementDirections.turnRight);
                return;
            default:
                System.out.println("oops too big rng");
        }
        movementTimesList.add(rng.nextDouble(10));

        mapHandler.updateMap(directionList, movementTimesList);
        this.scaledMapPoints = mapHandler.getMap(directionList, movementTimesList);
        mapDisplay.repaint();

        // TODO: Add line drawing for the map;
        
    }   

    /**
     * Loops through the update methods and refreshes the different sensors. 
     */
    private void sensorPullLoop() {
        final int refreshesPerSecond = 4;

        Timer refreshSensorsTimer = new Timer();

        refreshSensorsTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                System.out.println("Pinging sensors and refreshing sensor data"); // TODO: Remove
                updateMap();
                updateSensors();
                // refreshSensorsTimer.cancel(); 
            }
        }, 0, 1000 / refreshesPerSecond);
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
    }

    /**
     * Tuning buttons for map turning speed
     */
    private class MapButtonListener implements ActionListener {
        private final double tuningValue = .01;
        
        public void actionPerformed(ActionEvent e) {
            Button button = (Button)e.getSource();

            if (e.getActionCommand().equals(RobotGUI.Button.buttonActions.reloadMap)) {
                mapHandler.refreshMap(directionList, movementTimesList);

            } else if (e.getActionCommand().equals(RobotGUI.Button.buttonActions.increaseRadiansPerSecond)) {
                mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() + tuningValue);
                turningSpeedDisplay.setText(String.valueOf(mapHandler.getRadiansPerSecond()).substring(0, 5));
            } else if (button.getButtonAction() == RobotGUI.Button.buttonActions.decreaseRadiansPerSecond) {
                mapHandler.setRadiansPerSecond(mapHandler.getRadiansPerSecond() - tuningValue);
                turningSpeedDisplay.setText(String.valueOf(mapHandler.getRadiansPerSecond()).substring(0, 5));
            }
        }
    }

    /**
     * Press button used for map buttons
     */
    private class Button extends JButton {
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
    
    // TODO

    // public class LinePanel extends JPanel {

    //     @Override
    //     protected void paintComponent(Graphics g) {
    //         super.paintComponent(g);  // clears the background

    //         g.setColor(Color.RED);
    //         for (int i = 0; i < scaledMapPoints.length - 1; i++) {
    //             g.drawLine((int) scaledMapPoints[i].getX() + (mapDisplay.getWidth() / 2), (int) scaledMapPoints[i].getY() + (mapDisplay.getHeight() / 2), (int) scaledMapPoints[i+1].getX() + (mapDisplay.getWidth() / 2), (int) scaledMapPoints[i+1].getY() + (mapDisplay.getHeight() / 2));
    //         }
    //     }
    // }

    private class LinePanel extends JPanel {
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(450,450);
        }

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
    }
}
