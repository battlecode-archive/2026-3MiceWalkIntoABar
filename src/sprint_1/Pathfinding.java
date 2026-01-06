package sprint_1;

import battlecode.common.Direction;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;


public class Pathfinding {
    

    public static Direction getNextMove(RobotController rc, MapLocation target) {
        Direction targetDirection = Direction.EAST;

        if(Math.abs(target.x - Globals.location.x) >= Math.abs(target.y - Globals.location.y)) {
            if(target.x - Globals.location.x >= 0) {
                targetDirection = Direction.EAST;
            } else {
                targetDirection = Direction.WEST;
            }
        } else {
            if(target.y - Globals.location.y >= 0) {
                targetDirection = Direction.NORTH;
            } else {
                targetDirection = Direction.SOUTH;
            }
        }

        return targetDirection;
    }
}
