package rush_2;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.GameConstants;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
import battlecode.common.Team;
import battlecode.common.UnitType;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.init(rc);

        if (rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            int type = Communications.getRatSpawnType();

            if (type == 1) {
                NothingController.run(rc);
            } else {
                BabyController.run(rc);
            }
        }
    }

    public class KingController {
        private static Random random = new Random();

        private static boolean panicMode = false;

        private static MapLocation getSpawnLocationFromIndex(int index) {
            switch (index) {
                case 0:
                    return Globals.location.translate(0, 2);

                case 1:
                    return Globals.location.translate(1, 2);

                case 2:
                    return Globals.location.translate(2, 2);

                case 3:
                    return Globals.location.translate(2, 1);

                case 4:
                    return Globals.location.translate(2, 0);

                case 5:
                    return Globals.location.translate(2, -1);

                case 6:
                    return Globals.location.translate(2, -2);

                case 7:
                    return Globals.location.translate(1, -2);

                case 8:
                    return Globals.location.translate(0, -2);

                case 9:
                    return Globals.location.translate(-1, -2);

                case 10:
                    return Globals.location.translate(-2, -2);

                case 11:
                    return Globals.location.translate(-2, -1);

                case 12:
                    return Globals.location.translate(-2, 0);

                case 13:
                    return Globals.location.translate(-2, 1);

                case 14:
                    return Globals.location.translate(-2, 2);

                case 15:
                    return Globals.location.translate(-1, 2);
            }

            return Globals.location.translate(2, 0);
        }

        private static void trySpawn(MapLocation location) throws GameActionException {
            if (Globals.rc.canBuildRat(location)) Globals.rc.buildRat(location);
        }

        private static void trySpawnOptimized(Direction direction) throws GameActionException {
            switch(direction) {
                case Direction.NORTH:
                    trySpawn(Globals.location.translate(0, 2));
                    trySpawn(Globals.location.translate(-1, 2));
                    trySpawn(Globals.location.translate(1, 2));
                    
                    break;

                case Direction.NORTHEAST:
                    trySpawn(Globals.location.translate(2, 2));
                    trySpawn(Globals.location.translate(1, 2));
                    trySpawn(Globals.location.translate(2, 1));
                    
                    break;

                case Direction.EAST:
                    trySpawn(Globals.location.translate(2, 0));
                    trySpawn(Globals.location.translate(2, 1));
                    trySpawn(Globals.location.translate(2, -1));
                    
                    break;

                case Direction.SOUTHEAST:
                    trySpawn(Globals.location.translate(2, -2));
                    trySpawn(Globals.location.translate(2, -1));
                    trySpawn(Globals.location.translate(1, -2));
                    
                    break;

                case Direction.SOUTH:
                    trySpawn(Globals.location.translate(0, -2));
                    trySpawn(Globals.location.translate(-1, -2));
                    trySpawn(Globals.location.translate(1, -2));
                    
                    break;

                case Direction.SOUTHWEST:
                    trySpawn(Globals.location.translate(-2, -2));
                    trySpawn(Globals.location.translate(-2, -1));
                    trySpawn(Globals.location.translate(-1, -2));
                    
                    break;

                case Direction.WEST:
                    trySpawn(Globals.location.translate(-2, 0));
                    trySpawn(Globals.location.translate(-2, 1));
                    trySpawn(Globals.location.translate(-2, -1));
                    
                    break;

                case Direction.NORTHWEST:
                    trySpawn(Globals.location.translate(-2, 2));
                    trySpawn(Globals.location.translate(-2, 1));
                    trySpawn(Globals.location.translate(-1, 2));
                    
                    break;
            }
        }

        private static MapLocation getRandomSpawnLocation() {
            int randomValue = random.nextInt(16);

            return getSpawnLocationFromIndex(randomValue);
        }

        public static void run(RobotController rc) throws GameActionException {
            Communications.setKingLocation(Globals.location);

            Micro.init(rc);

            while (true) {
                Globals.update();

                RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);
                RobotInfo[] catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
                boolean microSqueak = false;

                if(catInfos.length > 0 && Utils.manhatanDistance(Globals.location, catInfos[0].getLocation()) <= 3) {
                    panicMode = true;
                } else {
                    panicMode = false;
                }
                
                Communications.setPanicMode(panicMode);

                if (enemyInfos.length > 0 || catInfos.length > 0 || microSqueak) {
                    Micro.enterMicro();
                }

                if(catInfos.length > 0) {
                    Direction direction = Utils.getDirectionTo(Globals.location, catInfos[0].getLocation());

                    trySpawnOptimized(direction);
                }

                if(enemyInfos.length > 0) {
                    Direction direction = Utils.getDirectionTo(Globals.location, enemyInfos[0].getLocation());

                    trySpawnOptimized(direction);
                }

                int targetMiceCount = 24;

                if (rc.getCurrentRatCost() < (GameConstants.BUILD_ROBOT_BASE_COST + GameConstants.BUILD_ROBOT_COST_INCREASE * targetMiceCount / GameConstants.NUM_ROBOTS_FOR_COST_INCREASE) || (enemyInfos.length > 0 && rc.getAllCheese() > 100) || catInfos.length > 0) {        
                    Communications.setRatSpawnType(0);

                    MapLocation target = new MapLocation(Globals.mapWidth - Globals.location.x,
                        Globals.mapHeight - Globals.location.y);

                    Direction direction = Utils.getDirectionTo(Globals.location, target);

                    trySpawnOptimized(direction);

                    MapLocation spawnLocation = getRandomSpawnLocation();

                    if (rc.canBuildRat(spawnLocation)) {
                        rc.buildRat(spawnLocation);
                    } else {
                        for(int i = 0; i < 16; i++) {
                            spawnLocation = getSpawnLocationFromIndex(i);

                            if (rc.canBuildRat(spawnLocation)) rc.buildRat(spawnLocation);
                        }
                    }
                }

                if (Micro.inMicro()) {
                    Micro.runKingMicro(enemyInfos, catInfos);
                }

                Communications.setKingLocation(Globals.location);

                if(!Micro.inMicro()) {
                    rc.setIndicatorString("Cheese: " + rc.getGlobalCheese());
                }

                Clock.yield();
            }
        }
    }

    public class BabyController {
        public static final int TRAP_MIN_CHEESE = 800;

        public static Random random = new Random();

        public static MapLocation spawnLocation;

        public static MapLocation targetLocation;
        public static RobotController rc;


        public static boolean lookLeft = false;

        public static boolean  pickupClosestCheese() throws GameActionException {
            MapLocation currMapLocation = rc.getLocation();
            MapLocation mapLocation;

            boolean pickedUp = false;

            // center (optional – remove if you don't want current tile)
            mapLocation = currMapLocation;
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            // distance 1 (cardinal)
            mapLocation = currMapLocation.translate(1, 0);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(-1, 0);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(0, 1);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(0, -1);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            // distance √2 (diagonals)
            mapLocation = currMapLocation.translate(1, 1);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(1, -1);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(-1, 1);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(-1, -1);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            // distance 2 (cardinal)
            mapLocation = currMapLocation.translate(2, 0);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(-2, 0);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(0, 2);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            mapLocation = currMapLocation.translate(0, -2);
            if (rc.canPickUpCheese(mapLocation)) {
                rc.pickUpCheese(mapLocation);

                pickedUp = true;    
            }

            return pickedUp;
        }

        private static void senseEnvironment() throws GameActionException {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for(MapInfo mapInfo: mapInfos) {
                if(!mapInfo.isPassable())
                    Map.update(mapInfo.getMapLocation(), false);
            }
        }

        public static void moveSmart(Direction direction) throws GameActionException {
            if (direction != null) {
                if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                if (rc.canMove(direction)) {
                    rc.move(direction);
                } else {
                    Map.update(Globals.location.add(direction), false);
                }

                if(rc.canTurn()) {
                    if(lookLeft) {
                        rc.turn(direction.rotateLeft().rotateLeft());
                    } else {
                        rc.turn(direction.rotateRight().rotateRight());
                    }

                    lookLeft = !lookLeft;
                }
            }
        }

        public static void moveSmartFleeing(Direction direction) throws GameActionException {
            if (direction != null) {
                if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                if (rc.canMove(direction)) {
                    rc.move(direction);
                } else {
                    Map.update(Globals.location.add(direction), false);
                }

                if(rc.canTurn()) {
                    rc.turn(direction.opposite());
                }
            }
        }

        public static void moveDumb(Direction direction) throws GameActionException {
            if (direction != null) {
                if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                if (rc.canMove(direction)) {
                    rc.move(direction);
                } else {
                    Map.update(Globals.location.add(direction), false);
                }
            }
        }
 
        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            Micro.init(rc);

            targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x, Globals.mapHeight - spawnLocation.y);

            while (true) {
                Globals.update();
                Cats.tick();

                RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);

                boolean microSqueak = false;

                for (Message message : Globals.squeaks) {
                    int data = message.getBytes();

                    if(data >> 29 == 3) { // is micro squeak
                        microSqueak = true;
                    }
                }

                if ((enemyInfos.length > 0 || microSqueak) && Micro.cooldownTimer <= 0) {
                    Micro.enterMicro();
                }

                Micro.tickCooldown();

                if(Micro.inMicro()) {
                    Micro.runMicro(enemyInfos);
                } else {
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        moveSmart(direction);   
                    }

                    rc.squeak(0);
                }

                Clock.yield();
            }
        }
    }

    public class NothingController {
        public static void run(RobotController rc) throws GameActionException {
            while (true) {
                if (rc.canMove(Direction.EAST)) {
                    rc.move(Direction.EAST);
                }

                if (rc.canMove(Direction.SOUTH)) {
                    rc.move(Direction.SOUTH);
                }

                rc.setIndicatorString("doing nothing...");

                Clock.yield();
            }
        }
    }
}
