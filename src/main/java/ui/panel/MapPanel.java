package ui.panel;

import data.model.MovementCommand;
import data.model.Status;
import ui.Theme;
import ui.logic.MapHandler;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class MapPanel extends JPanel {

    private final ArrayList<Double> movementTimesList = new ArrayList<>();
    private final ArrayList<MovementCommand> directionList = new ArrayList<>();
    private final MapHandler mapHandler;
    private Point[] scaledMapPoints = new Point[0];

    public MapPanel(MapHandler mapHandler) {
        this.mapHandler = mapHandler;

        setBackground(Theme.BACKGROUND_COLOR);
        setPreferredSize(new Dimension(400, 100));
        setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, Theme.BORDER_THICKNESS));
    }

    // TODO: Get map displaying. its stuck at 0x0 pixels, no matter what. even if the preferred size is set. idk what to do to fix it. there are 2 ai generated map methods at the bottom but none work.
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

    private void updateMap(Status status) {
         // TODO: Uncomment the map refresh code below here when the map actually displays. also remove the debug map code
         long[] updatedRobotMovementTimes = status.cmdTimes(); // TODO: This should be doubles not longs. Double provides a little more precision.
         char[] updatedRobotMovementDirections = status.cmdSequence();
         for (long l : updatedRobotMovementTimes) {
             this.movementTimesList.add((double) l); // TODO: If we convert it to longs, don't need to cast as a long here.
         }
         for (char c : updatedRobotMovementDirections) {
             if (c == 'w') { // TODO: Update with the chars returned.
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
             }
         }
         mapHandler.updateMap(directionList, movementTimesList);
         this.scaledMapPoints = mapHandler.getMap(directionList, movementTimesList);
         this.repaint(); // TODO: Remove: repaint may not need to be called here. Call whatever is needed to redraw the map.

        // TODO: Remove debug map code below here:
        Random rng = new Random();
        int randomNumber = rng.nextInt(6);
        System.out.println(randomNumber);
        switch(randomNumber) {
            case 1:
                directionList.add(MovementCommand.FORWARD);
                return;
            case 2:
                directionList.add(MovementCommand.LEFT);
                return;
            case 3:
                directionList.add(MovementCommand.BACKWARDS);
                return;
            case 4:
                directionList.add(MovementCommand.RIGHT);
                return;
            case 5:
                directionList.add(MovementCommand.ROTATE_LEFT);
                return;
            case 0:
                directionList.add(MovementCommand.ROTATE_RIGHT);
                return;
            default:
                System.out.println("oops too big rng");
        }
        movementTimesList.add(rng.nextDouble(10));

        mapHandler.updateMap(directionList, movementTimesList);
        this.scaledMapPoints = mapHandler.getMap(directionList, movementTimesList);
        this.repaint();
    }

//     public class LinePanel extends JPanel {
//
//         @Override
//         protected void paintComponent(Graphics g) {
//             super.paintComponent(g);  // clears the background
//
//             g.setColor(Color.RED);
//             for (int i = 0; i < scaledMapPoints.length - 1; i++) {
//                 g.drawLine((int) scaledMapPoints[i].getX() + (mapDisplay.getWidth() / 2), (int) scaledMapPoints[i].getY() + (mapDisplay.getHeight() / 2), (int) scaledMapPoints[i+1].getX() + (mapDisplay.getWidth() / 2), (int) scaledMapPoints[i+1].getY() + (mapDisplay.getHeight() / 2));
//             }
//         }
//     }

    private class LinePanel extends JPanel {
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(450, 450);
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(Color.RED);
            if (scaledMapPoints != null && scaledMapPoints.length > 1) {
                for (int i = 0; i < scaledMapPoints.length - 1; i++) {
                    g.drawLine(
                            (int) scaledMapPoints[i].getX() + getWidth() / 2,
                            (int) scaledMapPoints[i].getY() + getHeight() / 2,
                            (int) scaledMapPoints[i + 1].getX() + getWidth() / 2,
                            (int) scaledMapPoints[i + 1].getY() + getHeight() / 2
                    );
                }
            }
        }
    }
}
