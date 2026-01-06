package sprint_1;

import battlecode.common.Clock;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;


public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.update(rc);
        
        MapLocation targetLocation = new MapLocation(Globals.mapWidth - Globals.location.x, Globals.mapHeight - Globals.location.y);

        while(true) {
            Globals.update(rc);

            if(rc.isMovementReady()) {
                System.out.println(rc.isMovementReady());
                rc.move(Pathfinding.getNextMove(rc, targetLocation));
            }

            Clock.yield();
        }
    }
}
