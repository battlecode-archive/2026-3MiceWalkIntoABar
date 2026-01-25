package sprint_1_copy;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;


public class Bugnav {
    private static boolean followingObstacle;
    private static int followingObstacleDistance;
    private static Direction followWallDirection;

    public static Direction getNextMove(MapLocation target) throws GameActionException {
        if(followWallDirection == null) followWallDirection = Utils.getDirectionTo(Globals.location, target);

        if(followingObstacle) {
            int distance = Globals.location.distanceSquaredTo(target);
            
            if(distance < followingObstacleDistance) followingObstacle = false;
        }
        
        if(!followingObstacle) {
            Direction targetDirection = Utils.getDirectionTo(Globals.location, target);

            if(Globals.rc.canMove(targetDirection)) {
                followWallDirection = targetDirection;
                
                return targetDirection;
            }
        }

        followingObstacle = true;
        
        followWallDirection = followWallDirection.rotateRight();

        Direction lastPassableDirection = null;

        for(int i = 0; i < 8; i++) {
            if(Globals.rc.canMove(followWallDirection)) {
                lastPassableDirection = followWallDirection;
            } else if(lastPassableDirection != null) {
                followWallDirection = lastPassableDirection;

                return followWallDirection;
            }

            followWallDirection = followWallDirection.rotateLeft();
        }

        return followWallDirection;
    }
}
