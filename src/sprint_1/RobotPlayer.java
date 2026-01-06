package sprint_1;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.UnitType;


public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.update(rc);
        
        MapLocation targetLocation = new MapLocation(Globals.mapWidth - Globals.location.x, Globals.mapHeight - Globals.location.y);

        if(rc.getType() == UnitType.RAT_KING) {
            rc.buildRobot(Globals.location.add(Direction.EAST).add(Direction.EAST));

            while(true) {
                Clock.yield();
            }
        } else {
            while(true) {
                Globals.update(rc);

                if(rc.isMovementReady()) {
                    Direction direction = Pathfinding.getNextMove(rc, targetLocation);

                    if(direction != null) {
                        rc.move(direction);
                    }
                }

                Clock.yield();
            }
        }
    }
}
