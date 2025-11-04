package src.main.java.ui;
import java.awt.Point;
import java.util.ArrayList;

public class mapHandler {
    private double farthestPoint; // used for dynamically scaling the map. 10 is treated as the furthest point is 10 seconds away from the center
    private double radiansPerSecond = 10; // used for tuning the angle of turns // TODO: Update with a measured radians per second
    private double robotAngle; // used for tracking what direction the robot is looking. The double represents radians
    private Point mapSize;
    ArrayList<Point> pointsList; // Unscaled version of the map

    /**
     * @param mapX x size of map
     * @param mapY y size of map
     */
    public mapHandler(int mapX, int mapY) {
        pointsList = new ArrayList<Point>(16);
        mapSize.setLocation(mapX, mapY);
        farthestPoint = 10; // TODO: Update to set the initial size of the map to make it look good
        robotAngle = Math.PI / 2; // set robot looking north
    }

    public void updateMap() {
        // just add the last movement onto the map list
        
    }

    /**
     * Completely reloads map. 
     * Recomended to refresh the map when the radians per second changes
     * 
     * @param movementDirections arrayList of movement directions the robot has taken. 
     * @param movementTimes arrayList of movement times. Each double is treated as seconds moved in a direction. 
     */
    public void refreshMap(ArrayList<RobotGUI.movementDirections> movementDirections, ArrayList<Double> movementTimes) {
        robotAngle = Math.PI / 2; // set robot starting to look north
        ArrayList<Point> newPointsList = new ArrayList<Point>((movementDirections.size() + 1) * 2);
        newPointsList.set(0,new Point((int) mapSize.x / 2, (int) mapSize.y / 2)); // set the initial starting point as the center

        /*
         * Loop through the array and assign varaibles.
         * Takes last point, and adds the movement of the next point onto it, filling the points list.
         * If the movement is just a turn, dont move the robot but just turn the robot angle
         */
        for (int i = 0; i < movementDirections.size(); i++) {
            if (movementDirections.get(i) == RobotGUI.movementDirections.turnLeft) {
                robotAngle += movementTimes.get(i) * radiansPerSecond;
            } else if (movementDirections.get(i) == RobotGUI.movementDirections.turnRight) {
                robotAngle += movementTimes.get(i) * radiansPerSecond * -1;
            } else { // not turning. just move the robot.
                newPointsList.set(i+1, new Point(
                    newPointsList.get(i).x + (int)(movementTimes.get(i) * Math.cos(getTheta(movementDirections.get(i)))),
                    newPointsList.get(i).y + (int)(movementTimes.get(i) * Math.sin(getTheta(movementDirections.get(i))))
                    ));
                int newPointDistance = (int)Math.sqrt(Math.pow(newPointsList.get(i+1).x,2) + Math.pow(newPointsList.get(i+1).y,2));
                if (newPointDistance > farthestPoint) {
                    farthestPoint = newPointDistance;
                }
            }
        }
        this.pointsList = newPointsList;
    }

    /**
     * Returns a theta based on the movement directions.
     * moveRight will return a theta of 0 and moveLeft will return a theta of 3.141... (pi)
     * 
     * @param movementDirection
     * @return radians of theta as a double. 
     */
    private double getTheta(RobotGUI.movementDirections movementDirection) {
        if (movementDirection == RobotGUI.movementDirections.moveForward) { // move forward
            return robotAngle + Math.PI / 2;
        } else if (movementDirection == RobotGUI.movementDirections.moveRight) { // move right
            return robotAngle;
        } else if (movementDirection == RobotGUI.movementDirections.moveBackward) { // move backwards
            return robotAngle + Math.PI;
        } else if (movementDirection == RobotGUI.movementDirections.moveLeft) { // move left
            return robotAngle + 1.5 * Math.PI;
        }
        System.err.println("ERROR: getTheta() error. A turn direction was input when expecting only a direction.");
        return 0;
    }   

    /**
     * Get a scaled 2d version of the map. Origin will always be the center of the map
     * @return Point array 
     */
    public Point[] getMap() {
        Point[] retVal = new Point[pointsList.size()];
        for (int i = 0; i < retVal.length; i++) {
            retVal[i] = pointsList.get(i);
        }
        return retVal;
    }

    /**
     * Returns the current angle of the robot in radians.
     * 90 degrees to radians is north, 0 degrees to radians is east, etc.
     * @return radian angle of the robot
     */
    public double getRobotAngle() {
        return robotAngle;
    }

    public double getRadiansPerSecond() {
        return radiansPerSecond;
    }

    public void setRadiansPerSecond(double radiansPerSecond) {
        this.radiansPerSecond = radiansPerSecond;
    }
}