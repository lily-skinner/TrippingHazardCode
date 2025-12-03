package ui.logic;

import data.model.MovementCommand;

import java.awt.Point;
import java.util.ArrayList;

public class MapHandler {
    private double radiansPerSecond = 0.5; // used for tuning the angle of turns // 3.15 seconds per rotation is 1.99466... radians per second. (360/3.15) * (pi/180) // TODO: Measure more accurately
    private double robotAngle; // used for tracking what direction the robot is looking. The double represents radians
    private final Point mapSize;
    private final ArrayList<Point.Double> pointsList; // Unscaled version of the map.
    private MovementCommand lastMove; // last direction the robot moved.
    
    public void debugMap() {
        System.out.println();
        System.out.println("*** MAP DEBUG ***");
        System.out.println("radiansPerSecond: " + radiansPerSecond);
        System.out.println("robotAngle: " + robotAngle);
        System.out.println("robotDegrees: " + Math.toDegrees(robotAngle));
        System.out.println("mapSize: (" + mapSize.x + ", " + mapSize.y + ")");
        System.out.println("pointsList.size(): " + pointsList.size());
        System.out.println("lastMove: " + lastMove);
        System.out.println();
        System.out.println("Internal unscaled points list:");
        for (Point.Double p : pointsList) {
            System.out.println("(" + p.x + ", " + p.y + ")");
        }
        System.out.println("*** END MAP DEBUG ***");
    }

    /**
     * @param mapWidth x width in pixels of the map
     * @param mapHeight y height in pixels of the map
     */
    public MapHandler(int mapWidth, int mapHeight) {
        mapSize = new Point(mapWidth, mapHeight);

        robotAngle = Math.PI / 2;
        pointsList = new ArrayList<>();
        pointsList.add(new Point.Double(0,0));
        lastMove = MovementCommand.STOP;
    }

    /**
     * Append the points onto the map. Does not refresh the map
     */
    public void updateMap(ArrayList<MovementCommand> movementDirections, ArrayList<Double> movementTimes) {
        for (int i = 0; i < movementTimes.size(); i++) {
            if (movementDirections.get(i) == MovementCommand.ROTATE_LEFT) {
                robotAngle -= movementTimes.get(i) * radiansPerSecond;
            } else if (movementDirections.get(i) == MovementCommand.ROTATE_RIGHT) {
                robotAngle += movementTimes.get(i) * radiansPerSecond;
            } else if (movementDirections.get(i) == MovementCommand.STOP) {
                // Do nothing
            } else {
                pointsList.add(new Point.Double(
                        pointsList.getLast().x + (movementTimes.get(i) * Math.cos(getTheta(movementDirections.get(i)))),
                        pointsList.getLast().y + (movementTimes.get(i) * Math.sin(getTheta(movementDirections.get(i)))))
                );
            }
        }
    }

    /**
     * Wipes internal points list and rebuilds from movementDirections and movementTimes
     * @deprecated May not work correctly, look over before implementing. 
     */
    public void refreshMap(ArrayList<MovementCommand> movementDirections, ArrayList<Double> movementTimes) {
        pointsList.clear();
        for (int i = 0; i < movementTimes.size(); i++) {
            if (movementDirections.get(i) == MovementCommand.ROTATE_LEFT) {
                /* glorious leader if youre double checking this here is where the bug was
                 * i can explain what the error was later but for now im too tired to write it out */
                robotAngle -= movementTimes.get(i) * radiansPerSecond;
            } else if (movementDirections.get(i) == MovementCommand.ROTATE_RIGHT) {
                robotAngle += movementTimes.get(i) * radiansPerSecond;
            } else if (movementDirections.get(i) == MovementCommand.STOP) {
                // Do nothing
            } else {
                pointsList.add(new Point.Double(
                        pointsList.getLast().x + (movementTimes.get(i) * Math.cos(getTheta(movementDirections.get(i)))),
                        pointsList.getLast().y + (movementTimes.get(i) * Math.sin(getTheta(movementDirections.get(i)))))
                );
            }
        }
    }

    /**
     * Returns the scaled map. Size between -width / 2 and +width / 2
     * @param movementDirections
     * @param movementTimes
     */
    public Point[] getMap(ArrayList<MovementCommand> movementDirections, ArrayList<Double> movementTimes) {
        final double MARGIN_SCALE = .485; // scale for the map. .5 = farthest point will touch the edge of the map. 

        ArrayList<Point> retVal = new ArrayList<>();

        double maximumNumber = 0;
        
        for (int i = 1; i < pointsList.size(); i++) {
            maximumNumber = Math.max(maximumNumber, Math.sqrt(Math.pow(pointsList.get(i).getX(), 2) + Math.pow(pointsList.get(i).getY(), 2)));
        }

        if (!movementTimes.isEmpty() && !movementDirections.isEmpty() && !(movementDirections.getLast() == MovementCommand.ROTATE_LEFT || movementDirections.getLast() == MovementCommand.ROTATE_RIGHT || movementDirections.getLast() == MovementCommand.STOP)) {
            int xValue = (int) (pointsList.getLast().x + (movementTimes.getLast() * Math.cos(getTheta(movementDirections.getLast()))));
            int yValue = (int) (pointsList.getLast().y + (movementTimes.getLast() * Math.sin(getTheta(movementDirections.getLast())))); 

            maximumNumber = Math.max(maximumNumber, Math.sqrt(Math.pow(xValue, 2) + Math.pow(yValue, 2)));
        }
        
        for (int i = 0; i < pointsList.size(); i++) {
            retVal.add(new Point(
                (int) ((pointsList.get(i).x / maximumNumber) * mapSize.x * MARGIN_SCALE),
                (int) ((pointsList.get(i).y / maximumNumber) * mapSize.y * MARGIN_SCALE)
            ));
        }

        if (!movementDirections.isEmpty() && !movementTimes.isEmpty() && movementDirections.getLast() != MovementCommand.ROTATE_RIGHT && movementDirections.getLast() != MovementCommand.ROTATE_LEFT && movementDirections.getLast() != MovementCommand.STOP) {
            retVal.add(new Point(
                (int) (((pointsList.getLast().x + (movementTimes.getLast() * Math.cos(getTheta(movementDirections.getLast())))) / maximumNumber) * mapSize.x * MARGIN_SCALE),
                (int) (((pointsList.getLast().y + (movementTimes.getLast() * Math.sin(getTheta(movementDirections.getLast())))) / maximumNumber) * mapSize.y * MARGIN_SCALE)
            ));
        }

        Point[] retValScaled = new Point[retVal.size()];
        for (int i = 0; i < retVal.size(); i++) {
            retValScaled[i] = retVal.get(i);
        }
        
        return retValScaled;
    }

    /**
     * Returns a theta based on the movement directions.
     * Includes the robots current angle in the calculation
     * @param movementDirection enum direction of the robots movement direction. 
     * @return radians of theta as a double.
     */
    private double getTheta(MovementCommand movementDirection) {
        if (movementDirection == MovementCommand.FORWARD) { // move forward
            return robotAngle + Math.PI;
        } else if (movementDirection == MovementCommand.RIGHT) { // move right
            // return robotAngle + (Math.PI * 0.5);
            return robotAngle + (Math.PI * 1.5);
        } else if (movementDirection == MovementCommand.BACKWARDS) { // move backwards
            return robotAngle + 0;
        } else if (movementDirection == MovementCommand.LEFT) { // move left
            // return robotAngle + (Math.PI * 1.5);
            return robotAngle + (Math.PI * 0.5);
        }
        System.err.println("ERROR: mapHandler.getTheta() error. A turn direction was input when expecting only a direction. Map will not be accurate.\nDirection recieved: " + movementDirection + "\nReload map to correct getTheta error");
        return 0;
    }

    /**
     * Returns the current angle of the robot
     * ** Recomended to use getRobotAngle with inputs, as it is more accurate **
     * @return current angle of the robot in radians. 0 is east.
     * @deprecated should use getRobotAngle with movementDirections and movementTimes
     */
    public double getRobotAngle() {
        return robotAngle % (2 * Math.PI);
    }

    public double getRobotAngle(ArrayList<MovementCommand> movementDirections, ArrayList<Double> movementTimes) {
        double retVal = robotAngle;
        if (movementDirections.getLast() == MovementCommand.ROTATE_LEFT) {
            retVal -= movementTimes.getLast() * radiansPerSecond;
        } else if (movementDirections.getLast() == MovementCommand.ROTATE_RIGHT) {
            retVal += movementTimes.getLast() * radiansPerSecond;
        }
        return retVal;
    }

    public double getRadiansPerSecond() {
        return radiansPerSecond;
    }

    public void setRadiansPerSecond(double radiansPerSecond) {
        this.radiansPerSecond = radiansPerSecond;
    }
}
