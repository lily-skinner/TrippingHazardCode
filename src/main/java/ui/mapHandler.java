import java.awt.Point;
import java.util.ArrayList;

// import RobotGUI.movementDirections;

public class mapHandler {
    // TODO: Either use the bounded scaling formula (x-min(x)/max(x)-min(x)) or find a new scaling formula
    private double radiansPerSecond = 1.99466200228; // used for tuning the angle of turns // 3.15 seconds per rotation is 1.99466... radians per second. (360/3.15) * (pi/180) // TODO: Measure more accurately
    private double robotAngle; // used for tracking what direction the robot is looking. The double represents radians
    private Point mapSize;
    private ArrayList<Point.Double> pointsList; // Unscaled version of the map.
    private RobotGUI.movementDirections lastMove; // last direction the robot moved. 
    
    // TODO: Remove debug method
    public void debugMap() {
        System.out.println();
        System.out.println("*** MAP DEBUG ***");
        System.out.println("radiansPerSecond: " + radiansPerSecond);
        System.out.println("robotAngle: " + robotAngle);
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
    public mapHandler(int mapWidth, int mapHeight) {
        mapSize = new Point(mapWidth, mapHeight);

        robotAngle = Math.PI / 2;
        pointsList = new ArrayList<Point.Double>();
        pointsList.add(new Point.Double(0,0));
        lastMove = RobotGUI.movementDirections.nullMovement;
    }

    /**
     * Only updates the last point on the map.
     * 
     */
    public void updateMap(ArrayList<RobotGUI.movementDirections> movementDirections, ArrayList<Double> movementTimes) {
        if (movementDirections.getLast() != lastMove) { // moving in a new direction
            if (lastMove == RobotGUI.movementDirections.turnLeft) {
                robotAngle += movementTimes.get(movementTimes.size() - 2) * radiansPerSecond;
            } else if (lastMove == RobotGUI.movementDirections.turnRight) {
                robotAngle += movementTimes.get(movementTimes.size() - 2) * radiansPerSecond * -1;
            } else {
                pointsList.add(new Point.Double(
                    pointsList.getLast().x + (movementTimes.get(movementTimes.size() - 2) * Math.cos(getTheta(movementDirections.get(movementDirections.size() - 2)))),
                    pointsList.getLast().y + (movementTimes.get(movementTimes.size() - 2) * Math.sin(getTheta(movementDirections.get(movementDirections.size() - 2))))));
            }  
        } // if moving in the same direction, no need to do anything
    }

    /**
     * Fully refreshes map. Very memory intensive
     * Recomended to refresh map when robot radiansPerSecond is updated
     * @param movementDirections ArrayList of movement directions the robot has taken
     * @param movementTimes ArrayList of time the robot has been moving in the respective direction
     */
    public void refreshMap(ArrayList<RobotGUI.movementDirections> movementDirections, ArrayList<Double> movementTimes) {
        pointsList.clear();

        robotAngle = Math.PI / 2;
        pointsList.add(new Point.Double(0,0));
        lastMove = RobotGUI.movementDirections.nullMovement;

        for (int i = 0; i < movementDirections.size() - 1; i++) {
            if (movementDirections.get(i) == RobotGUI.movementDirections.turnLeft) {
                robotAngle += movementTimes.get(i) * radiansPerSecond;

            } else if (movementDirections.get(i) == RobotGUI.movementDirections.turnRight) {
                robotAngle += movementTimes.get(i) * radiansPerSecond * -1;

            } else { // not turning. just move the robot.
                pointsList.add(new Point.Double(
                    pointsList.getLast().x + (movementTimes.get(i) * Math.cos(getTheta(movementDirections.get(i)))),
                    pointsList.getLast().y + (movementTimes.get(i) * Math.sin(getTheta(movementDirections.get(i))))));
                    
            }
        }
        if (movementDirections.size() > 0) {
            lastMove = movementDirections.getLast();
        }
    }

    /**
     * Returns the map a Point array of the path the robot traveled.
     * Automatically scales the map so the Points dont fall outside the map bounds
     * Does not refresh map.
     * (x/2, y/2) is the origin, (0,0) is the top left corner and (x,y) is the bottom right corner
     * @param movementDirections ArrayList of movement directions the robot has taken. *Only last value is used*
     * @param movementTimes ArrayList of time the robot has been moving in the respective direction *Only last value is used*
     * @return Point array containing line locations. Draw a line from [0] -> [1]. [0] will always be the center of the map.
     */
    public Point[] getMap(ArrayList<RobotGUI.movementDirections> movementDirections, ArrayList<Double> movementTimes) {
        final double MARGIN_SCALE = .95; // scale for the map. 1 = farthest point will touch the edge of the map. 

        if (movementDirections.size() < 1 || movementDirections.size() < 1) { // one or both of the inputs are empty, return empty
            Point[] nullValue = new Point[1];
            nullValue[0] = new Point(mapSize.x / 2, mapSize.y / 2);
        }

        Point[] retVal;

        if (!(movementDirections.getLast() == RobotGUI.movementDirections.turnLeft || movementDirections.getLast() == RobotGUI.movementDirections.turnRight)) { // last movement is not a turn
            retVal = new Point[pointsList.size() + 1];
        } else {
            retVal  = new Point[pointsList.size()];
        }   
        
        double maximumNumber = 0;
        double minimumNumber = 0;
        
        { 
            double xValue = (pointsList.getLast().x + (movementTimes.getLast() * Math.cos(getTheta(movementDirections.getLast()))));
            double yValue = (pointsList.getLast().y + (movementTimes.getLast() * Math.sin(getTheta(movementDirections.getLast()))));    
            for (int i = 1; i < pointsList.size(); i++) {
                if (pointsList.get(i).getX() > maximumNumber || pointsList.get(i).getY() > maximumNumber || xValue > maximumNumber) {
                    maximumNumber = Math.max(pointsList.get(i).getX(), Math.max(pointsList.get(i).getY(), xValue));
                } else if (pointsList.get(i).getX() < minimumNumber || pointsList.get(i).getY() < minimumNumber || yValue > maximumNumber) {
                    minimumNumber = Math.min(pointsList.get(i).getX(), Math.min(pointsList.get(i).getY(), yValue));
                }
            }
        }
        // add last point and scale correctly
        retVal[retVal.length - 1] = new Point(
            (int) ((((pointsList.getLast().x + (movementTimes.getLast() * Math.cos(getTheta(movementDirections.getLast())))) - minimumNumber) / (maximumNumber - minimumNumber)) * mapSize.x * MARGIN_SCALE),
            (int) ((((pointsList.getLast().y + (movementTimes.getLast() * Math.sin(getTheta(movementDirections.getLast())))) - minimumNumber) / (maximumNumber - minimumNumber)) * mapSize.y * MARGIN_SCALE)
        );
        // loop through the pointsList and add the points to retVal
        for (int i = 0; i < retVal.length - 1; i++) {
            retVal[i] = new Point(
                (int) (((pointsList.get(i).x - minimumNumber) / (maximumNumber - minimumNumber)) * mapSize.x * MARGIN_SCALE),
                (int) (((pointsList.get(i).y - minimumNumber) / (maximumNumber - minimumNumber)) * mapSize.y * MARGIN_SCALE));
        }

        return retVal;
    }

    /**
     * Returns a theta based on the movement directions.
     * Includes the robots current angle in the calculation
     * @param movementDirection enum direction of the robots movement direction. 
     * @return radians of theta as a double.
     */
    private double getTheta(RobotGUI.movementDirections movementDirection) {
        if (movementDirection == RobotGUI.movementDirections.moveForward) { // move forward
            return robotAngle + Math.PI;
        } else if (movementDirection == RobotGUI.movementDirections.moveRight) { // move right
            return robotAngle + (Math.PI * 1.5);
        } else if (movementDirection == RobotGUI.movementDirections.moveBackward) { // move backwards
            return robotAngle + 0;
        } else if (movementDirection == RobotGUI.movementDirections.moveLeft) { // move left
            return robotAngle + (Math.PI / 2);
        }
        System.err.println("ERROR: mapHandler.getTheta() error. A turn direction was input when expecting only a direction. Map will not be accurate.\nDirection recieved: " + movementDirection);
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

    public double getRobotAngle(ArrayList<RobotGUI.movementDirections> movementDirections, ArrayList<Double> movementTimes) {
        double retVal = robotAngle;
        if (movementDirections.getLast() == RobotGUI.movementDirections.turnLeft) {
            retVal -= movementTimes.getLast() * radiansPerSecond; // TODO: Double check that turns left not right 
        } else if (movementDirections.getLast() == RobotGUI.movementDirections.turnRight) {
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
