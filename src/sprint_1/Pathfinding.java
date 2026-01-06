package sprint_1;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;


public class Pathfinding {
    public static Direction followingObstacleDirection = Direction.NORTH;
    public static Direction lastAvoidedDirection = null;

    public static Direction getNextMove(RobotController rc, MapLocation target) {
        Direction targetDirection;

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

        try {
            rc.setIndicatorDot(Globals.location.add(targetDirection), 255, 0, 0);
        } catch (GameActionException e) {}

        if(lastAvoidedDirection != null) {
            try {
                rc.setIndicatorDot(Globals.location.add(lastAvoidedDirection), 0, 0, 255);
            } catch (GameActionException e) {}
        }

        if(!rc.canMove(targetDirection) || Utils.flip(targetDirection) == lastAvoidedDirection) {
            if(rc.canMove(followingObstacleDirection) && Utils.flip(followingObstacleDirection) != lastAvoidedDirection) {
                lastAvoidedDirection = followingObstacleDirection;

                Direction result = followingObstacleDirection;

                followingObstacleDirection = targetDirection;

                return result;
            } else {
                followingObstacleDirection = Utils.rotateLeft(followingObstacleDirection);

                return null;
            }
        } else {
            followingObstacleDirection = Utils.rotateLeft(targetDirection);

            lastAvoidedDirection = null;
        }

        return targetDirection;
    }
}
