package pathfinding_v2;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.UnitType;


public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.init(rc);
        
        if(rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            BabyController.run(rc);
        }
    }

    public class KingController {
        public static int minNumMice = 12;
        public static void run(RobotController rc) throws GameActionException {
            Communications.setKingLocation(Globals.location);

            int counter = 0;

            while(true) {
                if(counter % 50 == 0) {
                    if(rc.canBuildRat(Globals.location.add(Direction.NORTHEAST).add(Direction.NORTHEAST))) {
                        rc.buildRat(Globals.location.add(Direction.NORTHEAST).add(Direction.NORTHEAST));
                    }
                }

                counter++;

                Clock.yield();
            }
        }   
    }

    public class BabyController {
        public static Random random = new Random();

        public static MapLocation spawnLocation;

        public static MapLocation targetLocation;
        public static RobotController rc;

        

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            targetLocation = new MapLocation(27, 9);

            while(true) {
                Globals.update(rc);

                if(Globals.location.equals(targetLocation)) {
                    targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                }

                MapInfo[] mapInfos = rc.senseNearbyMapInfos(0);
                if(mapInfos.length > 0) Map.update(mapInfos[0].getMapLocation(), mapInfos[0].isPassable());
                if(mapInfos.length > 1) Map.update(mapInfos[1].getMapLocation(), mapInfos[1].isPassable());
                if(mapInfos.length > 2) Map.update(mapInfos[2].getMapLocation(), mapInfos[2].isPassable());
                if(mapInfos.length > 3) Map.update(mapInfos[3].getMapLocation(), mapInfos[3].isPassable());
                if(mapInfos.length > 4) Map.update(mapInfos[4].getMapLocation(), mapInfos[4].isPassable());
                if(mapInfos.length > 5) Map.update(mapInfos[5].getMapLocation(), mapInfos[5].isPassable());

                if(rc.isMovementReady()) {
                    Direction direction = Pathfinding.getNextMove(targetLocation);

                    if(Pathfinding.failed) {
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                    }

                    if(direction != null) {
                        rc.turn(direction);
                        rc.move(direction);
                    }
                }

                Clock.yield();
            }
        }
    }
}
