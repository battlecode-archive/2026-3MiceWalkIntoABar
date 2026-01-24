package sprint_1;

import java.util.Random;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;


public class Bugnav {
    private static boolean followingObstacle;
    private static int followingObstacleDistance;
    private static Direction followWallDirection;
    private static boolean followLeft;

    private static Random random;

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

        if(!followingObstacle) {
            if(random == null) random = new Random(Globals.rc.getID());

            followLeft = random.nextBoolean();
        }

        followingObstacle = true;
        
        if(followLeft) {
            followWallDirection = followWallDirection.rotateRight();
        } else {
            followWallDirection = followWallDirection.rotateLeft();
        }

        Direction lastPassableDirection = null;

        for(int i = 0; i < 8; i++) {
            if(Globals.rc.canMove(followWallDirection)) {
                lastPassableDirection = followWallDirection;
            } else if(lastPassableDirection != null) {
                followWallDirection = lastPassableDirection;

                return followWallDirection;
            }

            if(followLeft) {
                followWallDirection = followWallDirection.rotateLeft();
            } else {
                followWallDirection = followWallDirection.rotateRight();
            }
        }

        return followWallDirection;
    }
}
