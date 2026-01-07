package pathfinding_v2;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;


public class Globals {
    public static MapLocation location;
    public static int mapWidth;
    public static int mapHeight;
    public static RobotController rc;

    public static void init(RobotController rc) {
        location = rc.getLocation();
        mapWidth = rc.getMapWidth();
        mapHeight = rc.getMapHeight();
        
        Globals.rc = rc;
    }

    public static void update(RobotController rc) {
        location = rc.getLocation();
    }
}
