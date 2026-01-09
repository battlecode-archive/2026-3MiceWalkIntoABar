package micro_v1;

import battlecode.common.Direction;
import battlecode.common.MapLocation;

public class Bugnav {
    public static Direction followingObstacleDirection = Direction.NORTH;
    public static Direction lastAvoidedDirection = null;

    public static Direction getNextMove(MapLocation target) {
        return _getNextMove(target, 0);
    }

    static Direction _getNextMove(MapLocation target, int depth) {
        try {
            Globals.rc.setIndicatorDot(target, 0, 255, 0);
        } catch (Exception e) {
        }

        Direction targetDirection = Utils.getDirectionTo(Globals.location, target);

        if (!Globals.rc.canMove(targetDirection) || Utils.flip(targetDirection) == lastAvoidedDirection) {
            if (Globals.rc.canMove(followingObstacleDirection)
                    && Utils.flip(followingObstacleDirection) != lastAvoidedDirection) {
                lastAvoidedDirection = followingObstacleDirection;

                Direction result = followingObstacleDirection;

                followingObstacleDirection = targetDirection;

                return result;
            } else {
                followingObstacleDirection = Utils.rotateLeft(followingObstacleDirection);

                if (depth < 4) {
                    return _getNextMove(target, depth + 1);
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
