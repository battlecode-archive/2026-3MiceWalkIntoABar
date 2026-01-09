package sprint_1;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.RobotInfo;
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
        public static Random random = new Random();

        public static int minNumMice = 12;
        public static int lowCheeseMinNumMice = 6;

        private static MapLocation getRandomSpawnLocation() {
            int randomValue = random.nextInt(16);

            switch (randomValue) {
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

        public static void run(RobotController rc) throws GameActionException {
            Communications.setKingLocation(Globals.location);

            int count = 0;

            while (true) {
                Globals.update();

                if ((rc.getCurrentRatCost() < (10 + 10 * minNumMice / 4) && rc.getAllCheese() > 800)
                        || rc.getCurrentRatCost() < (10 + 10 * lowCheeseMinNumMice / 4)
                        || (rc.senseNearbyRobots(-1, Globals.enemyTeam).length > 0 && rc.getAllCheese() > 100)) {
                    MapLocation spawnLocation = getRandomSpawnLocation();

                    if (rc.canBuildRat(spawnLocation) && count <= 1) {
                        Communications.setRatSpawnType(0);

                        rc.buildRat(spawnLocation);
                    }
                }

                Message[] squeaks = rc.readSqueaks(rc.getRoundNum() - 1);

                int lastBytes = -1;
                int lastSqueakSource = -1;

                for (int i = 0; i < squeaks.length; i++) {

                    int message = squeaks[i].getBytes();
                    int sourceId = squeaks[i].getSenderID();

                    // For some reason 8 squeaks are detected for every 1 squeak emitted
                    if (message == lastBytes && sourceId == lastSqueakSource)
                        continue;

                    lastBytes = message;
                    lastSqueakSource = sourceId;

                    if(message >> 28 == 1) { //is mine squeak
                        MapLocation location = Communications.decodeMineSqueak(message & ((1 << 12) - 1));

                        if (!Communications.foundMine(location)) {
                            Communications.addMine(location);

                            rc.setTimelineMarker("Located Mine " + location, 0, 0, 255);
                        }
                    }
                }

                Clock.yield();

                count++;
            }
        }
    }

    public class BabyController {
        public static Random random = new Random();
        public static String state = "explore"; // Current state of the rate
        public static String previousState = "explore"; // State to return to after fleeing

        public static MapLocation spawnLocation;
        public static MapLocation cheeseMineLocation = null;

        public static MapLocation targetLocation;
        public static RobotController rc;

        public static int fleeingCatTimer = 0;

        private static MapLocation getRandomMinePosition() {
            int nMines = Communications.getMineCount();

            if (nMines > 0) {
                int mineIndex = random.nextInt(nMines);

                return Communications.getMine(mineIndex);
            } else {
                return new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
            }
        }

        private static MapLocation getRandomNearMineLocation() {
            MapLocation mine = getRandomMinePosition();
            int x = mine.x + random.nextInt(7) - 4;
            int y = mine.y + random.nextInt(7) - 4;

            if(x < 0) x = 0;
            if(y < 0) y = 0;
            if(x >= Globals.mapWidth) x = Globals.mapWidth - 1;
            if(y >= Globals.mapHeight) y = Globals.mapHeight - 1;

            return new MapLocation(x, y);
        }

        private static void goToState(String newState) {
            state = newState;
            previousState = newState;

            enterState(newState);
        }

        private static void goToStateTemporary(String newState) {
            state = newState;

            enterState(newState);
        }

        private static void enterState(String newState) {
            if (newState.equals("explore")) {
                targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
            } else if (newState.equals("locateCheese")) {
                targetLocation = getRandomNearMineLocation();
            } else if (newState.equals("fleeCat")) {
                targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x,
                        Globals.mapHeight - spawnLocation.y);

                fleeingCatTimer = 5;
            }
        }

        private static void senseEnvironment() throws GameActionException {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos(0);
            if (mapInfos.length > 0 && !mapInfos[0].isPassable())
                Map.update(mapInfos[0].getMapLocation(), false);
            if (mapInfos.length > 1 && !mapInfos[1].isPassable())
                Map.update(mapInfos[1].getMapLocation(), false);
            if (mapInfos.length > 2 && !mapInfos[2].isPassable())
                Map.update(mapInfos[2].getMapLocation(), false);
            if (mapInfos.length > 3 && !mapInfos[3].isPassable())
                Map.update(mapInfos[3].getMapLocation(), false);
            if (mapInfos.length > 4 && !mapInfos[4].isPassable())
                Map.update(mapInfos[4].getMapLocation(), false);
            if (mapInfos.length > 5 && !mapInfos[5].isPassable())
                Map.update(mapInfos[5].getMapLocation(), false);
        }

        public static boolean targetClosestCheese() {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            boolean foundTarget = false;

            for (int i = 0; i < mapInfos.length; i++) {
                if (mapInfos[i].getCheeseAmount() > 0 && mapInfos[i].isPassable()
                        && (!foundTarget || mapInfos[i].getMapLocation().distanceSquaredTo(Globals.location) < mapInfos[i]
                                .getMapLocation().distanceSquaredTo(targetLocation))) {
                    targetLocation = mapInfos[i].getMapLocation();

                    foundTarget = true;
                }
            }

            return foundTarget;
        }

        public static int getVisCheeseCount(){
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();
            int count=0;
            for(int i = 0; i < mapInfos.length; i++) {
                if(mapInfos[i].getCheeseAmount() > 0 && mapInfos[i].isPassable()) {
                    count++;

                    
                }
            }
            return count;
        }

        public static boolean hearCheeseSqueak() throws GameActionException {
            // Message[] squeaks = rc.readSqueaks(-1);

            // for(int i = 0; i < squeaks.length; i++) {
            //     int message = squeaks[i].getBytes();

            //     if(message >> 28 == 2) { //is cheese squeak
            //         MapLocation location = Communications.getCheeseSqueakOrigin(message);

            //         targetLocation = location;

            //         return true;
            //     }
            // }

            return false;
        }

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            enterState(state);

            int mineCount = Communications.getMineCount();
            if (mineCount >= 8 || random.nextInt(8) < mineCount || rc.getRoundNum() >= 1000)
                goToState("locateCheese");

            Micro.init(rc);

            while (true) {
                Globals.update();
                Cats.tick();

                RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);

                if (enemyInfos.length > 0 && Micro.cooldownTimer <= 0 && rc.getRawCheese() == 0) {
                    Micro.enterMicro();
                }

                Micro.tickCooldown();

                if (Micro.inMicro()) {
                    Micro.runMicro(enemyInfos);
                } else if (state.equals("explore")) {
                    hearCheeseSqueak();

                    if (Globals.location.equals(targetLocation)) {
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth),
                                random.nextInt(Globals.mapHeight));
                    }

                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (Pathfinding.failed) {
                            targetLocation = new MapLocation(random.nextInt(Globals.mapWidth),
                                    random.nextInt(Globals.mapHeight));
                        }

                        if (direction != null) {
                            rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    MapInfo[] mapInfos = rc.senseNearbyMapInfos();

                    for (int i = 0; i < mapInfos.length; i++) {
                        cheeseMineLocation = mapInfos[i].getMapLocation();

                        if (mapInfos[i].hasCheeseMine() && !Communications.foundMine(cheeseMineLocation)) {
                            goToState("communicateCheeseMineLocation");

                            break;
                        }
                    }

                    if (Cats.canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("communicateCheeseMineLocation")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();
                    
                    if(Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        int squeak= Communications.generateMineSqueak(cheeseMineLocation.x, cheeseMineLocation.y,rc.getLocation().x, rc.getLocation().y);
                        rc.squeak(squeak);

                        goToState("locateCheese");
                    }

                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(ratKingLocation));

                        if (direction != null) {
                            rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    if (Cats.canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("locateCheese")) {
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (Pathfinding.failed) {
                            if(rc.getRawCheese() > 0) {
                                goToState("returnCheese");
                            } else {
                                targetLocation = getRandomNearMineLocation();
                            }
                        }

                        if (direction != null) {
                            rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    Globals.update();

                    if(targetClosestCheese() || hearCheeseSqueak()) {
                        // System.out.println("Saw cheese!");

                        goToState("pickupCheese");
                    } else if (Globals.location.equals(targetLocation)) {
                        if(rc.getRawCheese() > 0) {
                            // System.out.println("Failed to find cheese but have cheese!");

                            goToState("returnCheese");
                        } else {
                            // System.out.println("Failed to find cheese but have no cheese!");

                            targetLocation = getRandomNearMineLocation();
                        }
                    }

                    if (Cats.canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("pickupCheese")) {
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (Pathfinding.failed) {
                            if(rc.getRawCheese() > 0) {
                                // System.out.println("Failed to pickup cheese (pathfinding) but have cheese!");

                                goToState("returnCheese");
                            } else {
                                // System.out.println("Failed to pickup cheese (pathfinding) but have no cheese!");

                                goToState("locateCheese");
                            }
                        }

                        if (direction != null) {
                            rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    Globals.update();

                    if(rc.canSenseLocation(targetLocation) && rc.senseMapInfo(targetLocation).getCheeseAmount() == 0) {
                        if(rc.getRawCheese() > 0) {
                            // System.out.println("Target no longer has cheese but have cheese!");

                            goToState("returnCheese");
                        } else {
                            // System.out.println("Target no longer has cheese but have no cheese!");

                            goToState("locateCheese");
                        }
                    } else if (Globals.location.equals(targetLocation)) {
                        if(rc.canPickUpCheese(targetLocation)) {
                            rc.pickUpCheese(targetLocation);

                            if(rc.getRawCheese() >= 40) {
                                // System.out.println("Picked up cheese and carrying max!");

                                goToState("returnCheese");
                            } else {
                                // System.out.println("Picked up cheese and not carrying max!");

                                goToState("locateCheese");
                            }
                        } else {
                            if(rc.getRawCheese() > 0) {
                                // System.out.println("There was no cheese to pickup but have cheese!");

                                goToState("returnCheese");
                            } else {
                                // System.out.println("There was no cheese to pickup but have no cheese!");

                                goToState("locateCheese");
                            }
                        }
                    }

                    if (Cats.canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("returnCheese")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();

                    if (rc.getRawCheese() == 0) {
                        goToState("locateCheese");
                    } else if (Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        rc.turn(Utils.getDirectionTo(Globals.location, ratKingLocation));

                        rc.transferCheese(ratKingLocation, rc.getRawCheese());

                        goToState("locateCheese");
                    } else {
                        senseEnvironment();

                        // int visCheese = getVisCheeseCount();
                        // if(visCheese>1){
                        //     int squeak= Communications.generateCheeseSqueak(Globals.location.x, Globals.location.y, visCheese);
                        //     rc.squeak(squeak);
                        // }

                        if(rc.isMovementReady()) {
                            Direction direction = Cats.avoid(Pathfinding.getNextMove(ratKingLocation));

                            if (direction != null) {
                                rc.turn(direction);

                                if (rc.canMove(direction)) {
                                    rc.move(direction);
                                } else {
                                    Map.update(Globals.location.add(direction), false);
                                }
                            }
                        }
                    }

                    if (Cats.canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("fleeCat")) {
                    Cats.lookForCat();

                    if (targetLocation.distanceSquaredTo(Globals.location) <= 40 || fleeingCatTimer <= 0) {
                        goToState(previousState);
                    }

                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (direction != null) {
                            rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    rc.squeak(0);

                    fleeingCatTimer--;
                }

                if (Micro.inMicro()) {
                    rc.setIndicatorString("micro " + Micro.timer + " " + Micro.exhaustTimer);
                } else {
                    rc.setIndicatorString(state);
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
