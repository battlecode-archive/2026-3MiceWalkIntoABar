package sprint_1;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.UnitType;


public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Random random = new Random();

        Globals.update(rc);
        
        // MapLocation targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
        if(rc.getType() == UnitType.RAT_KING) {
            runRatKing(rc);
        } else {
            runBabyRat(rc);
        }
    }
    public static void runRatKing(RobotController rc) throws GameActionException {
            rc.buildRobot(Globals.location.add(Direction.EAST).add(Direction.EAST));
            while(true) {
                Clock.yield();
            }
    }
    public static void runBabyRat(RobotController rc) throws GameActionException {
        MapLocation targetLocation = new MapLocation(26, 25);
        while(true) {
            Globals.update(rc);

            rc.setIndicatorDot(targetLocation, 0, 255, 0);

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
