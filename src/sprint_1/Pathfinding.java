package sprint_1;

import battlecode.common.Direction;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;


public class Pathfinding {
    public static Direction followingObstacleDirection = Direction.NORTH;
    public static Direction lastAvoidedDirection = null;

    public static Direction getNextMove(RobotController rc, MapLocation target) {
        return _getNextMove(rc, target, 0);
    }

    static Direction _getNextMove(RobotController rc, MapLocation target, int depth) {
        try {
            rc.setIndicatorDot(target, 0, 255, 0);
        } catch (Exception e) {
        }

        Direction targetDirection = Utils.getDirectionTo(Globals.location, target);

        if(!rc.canMove(targetDirection) || Utils.flip(targetDirection) == lastAvoidedDirection) {
            if(rc.canMove(followingObstacleDirection) && Utils.flip(followingObstacleDirection) != lastAvoidedDirection) {
                lastAvoidedDirection = followingObstacleDirection;

                Direction result = followingObstacleDirection;

                followingObstacleDirection = targetDirection;

                return result;
            } else {
                followingObstacleDirection = Utils.rotateLeft(followingObstacleDirection);

                if(depth < 4) {
                    return _getNextMove(rc, target, depth + 1);
                } else {
                    return null;
                }
            }
        } else {
            followingObstacleDirection = Utils.rotateLeft(targetDirection);

            lastAvoidedDirection = null;
        }

        return targetDirection;
    }
}
