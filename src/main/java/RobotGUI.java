import javax.swing.JFrame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.Border;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// only awt, swing, and javafx are allowed to be used for gui imports


public class RobotGUI extends JPanel {
    private final String robotIP = "http://192.168.1.1/";

    private pushButton[][] moveButtonStates;
    private pushButton lineFollowingButton;

    public static void main(String[] args) {
        JFrame frame = new JFrame("Robot Controller");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(new RobotGUI());
        frame.pack();
		frame.setVisible(true);
    }

    public RobotGUI() {
        // TODO: call any constructors for the robot here.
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
        this.moveButtonStates = new pushButton[2][3];

        buttonListener buttonListener = new buttonListener();
        
        for (int row = 0; row < moveButtonStates.length; row++) {
            for (int col = 0; col < moveButtonStates[row].length; col++) {
                moveButtonStates[row][col] = new pushButton();
                moveButtonStates[row][col].addActionListener(buttonListener);
                moveButtons.add(moveButtonStates[row][col]);
                moveButtonStates[row][col].setPreferredSize(new Dimension(100,100));
                moveButtonStates[row][col].setBackground(new Color(212,212,212));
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
        lineFollowingButton = new pushButton();
        lineFollowingButton.addActionListener(buttonListener);
        buttonsPanel.add(lineFollowingButton, BorderLayout.NORTH);
        lineFollowingButton.setPreferredSize(new Dimension(300, 100));
        lineFollowingButton.setHTTPAppend("followLine");
        lineFollowingButton.setText("Toggle Line Following");
        lineFollowingButton.setBackground(new Color(212,212,212));
        // line following button set up

        // set up sensor panel
        JPanel leftSensorDisplay = new JPanel();
        JPanel rightSensorDisplay = new JPanel();
        JPanel sonarSensorDisplay = new JPanel();
        leftSensorDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK,3));
        rightSensorDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        sonarSensorDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        sensorPanel.add(leftSensorDisplay, BorderLayout.WEST);
        sensorPanel.add(rightSensorDisplay, BorderLayout.EAST);
        sensorPanel.add(sonarSensorDisplay, BorderLayout.SOUTH);
        leftSensorDisplay.setPreferredSize(new Dimension(150,100));
        rightSensorDisplay.setPreferredSize(new Dimension(150,100));
        sonarSensorDisplay.setPreferredSize(new Dimension(300,100));
        // end sensor panel

        // TODO: Remove:
        leftSensorDisplay.setBackground(new Color(20,20,20));
        rightSensorDisplay.setBackground(new Color(170,170,170));
    
        // end remove
        // set up map
        JPanel mapDisplay = new JPanel();
        eastPanel.add(mapDisplay, BorderLayout.NORTH);
        mapDisplay.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        mapDisplay.setPreferredSize(new Dimension(500,500));
    }

    public void updateSensors() {
        // TODO: Add sensor reading here for all sensors
    }

    /*
     * On button press:
     * 1: stop all motors
     * 
     * 2: Disable lighting on all buttons
     * 
     * 3:
     *  A: Button wasnt pressed before the button was pressed:
     *      Unpress all buttons
     *      Press only this button
     *      Light up the selected button
     *      Send HTTP request to move the motor
     * 
     *  B: Button was already selected and user is unselecting the button:
     *      Unpress all buttons
     *      Do nothing (light already turned off)
     *      Do nothing (stopAllMotors already sent)
     */
    private class buttonListener implements ActionListener {
		@Override
		public void actionPerformed(ActionEvent e) {
            pushButton button = (pushButton)e.getSource();


            // 3b // TOOD: Remove
            if (button.getPressed()) { // button was pressed and the user is un-pressing the button disabling movement 
                unpressButtons();
                // System.out.println(robotIP + "/" + "stop"); // TODO: Remove debug code
                HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(robotIP + "stop"))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();

                HttpResponse<String> res;
                try {
                    res = client.send(req, HttpResponse.BodyHandlers.ofString());
                    System.out.println("Body: " + res.body());
                } catch (IOException | InterruptedException error) {
                    error.printStackTrace();
                }
                
            } else {
                // System.out.println(robotIP + "/" + button.getHTTPAppend()); // TODO: Remove debug code
                // 3a // TODO: Remove
                // un-press all buttons
                unpressButtons();
                // press the user selected button
                button.setPressed(true);
                button.setBackground(new Color(49, 212, 146));
                // send http request to move robot
                // TODO: Send HTTP requset to move robot
                HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

                // Send request
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(robotIP + button.getHTTPAppend()))
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();

                HttpResponse<String> res;
                try {
                    res = client.send(req, HttpResponse.BodyHandlers.ofString());
                    System.out.println("Body: " + res.body());
                } catch (IOException | InterruptedException error) {
                    error.printStackTrace();
                }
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

    private class pushButton extends JButton {
        private boolean pressed;
        private String httpAppend;

        public pushButton() {
            this.pressed = false;
        }

        /**
         * The http code for movement. IE: you would use 12.34.56.78/button.getHTTPAppend()
         * @param httpAppend HTTP paramater for the button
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
