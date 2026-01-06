package sprint_1;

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
        Globals.update(rc);
        
        if(rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            BabyController.run(rc);
        }
    }

    public class KingController {
        public static void run(RobotController rc) throws GameActionException {
            while(true) {
                if(rc.canBuildRobot(Globals.location.add(Direction.EAST).add(Direction.EAST))) {
                    rc.buildRobot(Globals.location.add(Direction.EAST).add(Direction.EAST));
                }

                for(int i = 0; i < 20; i++) {
                    Clock.yield();
                }
            }
        }   
    }

    public class BabyController {
        public static Random random = new Random();
        public static String state = "explore";

        public static MapLocation spawnLocation;
        public static MapLocation cheeseMineLocation = null;

        public static int weightCenter(int a, int bound) {
            return -a * (a - bound) * 4 / bound;
        }

        public static void run(RobotController rc) throws GameActionException {
            spawnLocation = Globals.location;

            MapLocation targetLocation = new MapLocation(weightCenter(random.nextInt(Globals.mapWidth), Globals.mapWidth), weightCenter(random.nextInt(Globals.mapHeight), Globals.mapHeight));

            while(true) {
                Globals.update(rc);

                if(state.equals("explore")) {
                    if(Globals.location.equals(targetLocation)) {
                        targetLocation = new MapLocation(weightCenter(random.nextInt(Globals.mapWidth), Globals.mapWidth), weightCenter(random.nextInt(Globals.mapHeight), Globals.mapHeight));
                    }

                    rc.setIndicatorDot(targetLocation, 0, 255, 0);

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(rc, targetLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }

                    MapInfo[] mapInfos = rc.senseNearbyMapInfos();

                    for(int i = 0; i < mapInfos.length; i++) {
                        if(mapInfos[i].hasCheeseMine()) {
                            cheeseMineLocation = mapInfos[i].getMapLocation();
                            state = "communicateCheeseMineLocation";

                            break;
                        }
                    }
                }

                if(state.equals("communicateCheeseMineLocation")) {
                    if(Globals.location.equals(spawnLocation)) {
                        state = "collectCheese";
                    }

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(rc, spawnLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }
                }

                if(state.equals("collectCheese")) {
                    rc.setIndicatorDot(targetLocation, 0, 255, 0);

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(rc, targetLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }

                    if(Globals.location.equals(targetLocation)) {
                        if(rc.canPickUpCheese(Globals.location)) {
                            rc.pickUpCheese(Globals.location);

                            state = "returnCheese";
                        } else {
                            targetLocation = new MapLocation(weightCenter(random.nextInt(Globals.mapWidth), Globals.mapWidth), weightCenter(random.nextInt(Globals.mapHeight), Globals.mapHeight));
                        }
                    } else {
                        MapInfo[] mapInfos = rc.senseNearbyMapInfos();

                        for(int i = 0; i < mapInfos.length; i++) {
                            if(mapInfos[i].getCheeseAmount() > 0 && mapInfos[i].getMapLocation().distanceSquaredTo(Globals.location) < mapInfos[i].getMapLocation().distanceSquaredTo(targetLocation)) {
                                targetLocation = mapInfos[i].getMapLocation();
                            }
                        }
                    }
                }

                if(state.equals("returnCheese")) {
                    if(Globals.location.equals(spawnLocation)) {
                        state = "collectCheese";
                    }

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(rc, spawnLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }
                }

                Clock.yield();
            }
        }
    }
}
