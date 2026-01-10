package v_1_5;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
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
        public static Random random = new Random();
       
        public static int minNumMice = 12;
        public static int lowCheeseMinNumMice = 12;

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
                minNumMice=12+2*(Math.max(0,Communications.getMineCount()-1));
                if ((rc.getCurrentRatCost() < (10 + 10 * minNumMice / 4) && rc.getAllCheese() > 800)
                        || rc.getCurrentRatCost() < (10 + 10 * lowCheeseMinNumMice / 4)
                        || (rc.senseNearbyRobots(-1, Globals.enemyTeam).length > 0 && rc.getAllCheese() > 100)) {
                    MapLocation spawnLocation = getRandomSpawnLocation();

                    if (rc.canBuildRat(spawnLocation)) {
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

                    if (message >> 16 == 1) { // is mine squeak
                        MapLocation location = Communications.decodeMineSqueak(message - (1 << 16));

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

        public static boolean discoveredCheese = false;

        public static int fleeingCatTimer = 0;

        private static boolean canSeeCat() {
            try {
                return rc.senseNearbyRobots(-1, Team.NEUTRAL).length > 0;
            } catch (GameActionException e) {
            }

            return false;
        }

        private static MapLocation getRandomMinePosition() {
            int nMines = Communications.getMineCount();

            if (nMines > 0) {
                int mineIndex = random.nextInt(nMines);

                return Communications.getMine(mineIndex);
            } else {
                return new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
            }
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
            } else if (newState.equals("collectCheese")) {
                targetLocation = getRandomMinePosition().translate(random.nextInt(7) - 4, random.nextInt(7) - 4);

                discoveredCheese = false;
            } else if (newState.equals("fleeCat")) {
                targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x,
                        Globals.mapHeight - spawnLocation.y);

                fleeingCatTimer = 4;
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

        public static void targetNextCheese() {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for (int i = 0; i < mapInfos.length; i++) {
                if (mapInfos[i].getCheeseAmount() > 0 && mapInfos[i].isPassable()
                        && mapInfos[i].getMapLocation().distanceSquaredTo(Globals.location) < mapInfos[i]
                                .getMapLocation().distanceSquaredTo(targetLocation)) {
                    targetLocation = mapInfos[i].getMapLocation();

                    discoveredCheese = true;
                }
            }
        }

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            enterState(state);

            int mineCount = Communications.getMineCount();
            if ((mineCount >= 8 || random.nextInt(8) < mineCount))
                goToState("collectCheese");

            Micro.init(rc);

            while (true) {
                Globals.update();

                RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);

                if (enemyInfos.length > 0 && rc.getRawCheese() == 0) {
                    Micro.enterMicro();
                }

                if (Micro.inMicro()) {
                    Micro.runMicro(enemyInfos);
                } else if (state.equals("explore")) {
                    if (Globals.location.equals(targetLocation)) {
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth),
                                random.nextInt(Globals.mapHeight));
                    }

                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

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

                    if (canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("communicateCheeseMineLocation")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();

                    if (Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        int squeak = Communications.generateMineSqueak(cheeseMineLocation.x, cheeseMineLocation.y);
                        rc.squeak(squeak);

                        goToState("collectCheese");
                    }

                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(ratKingLocation);

                        if (direction != null) {
                            rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    if (canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("collectCheese")) {
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

                        if (Pathfinding.failed) {
                            if (discoveredCheese) {
                                discoveredCheese = false;

                                targetLocation = new MapLocation(random.nextInt(Globals.mapWidth),
                                        random.nextInt(Globals.mapHeight));
                            } else {
                                targetLocation = getRandomMinePosition();
                            }
                        }

                        if (direction != null) {
                            if(rc.isTurningReady()){
                                rc.turn(direction);
                            }
                            

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    Globals.update();

                    if (discoveredCheese) {
                        if (Globals.location.equals(targetLocation)) {
                            if (rc.canPickUpCheese(Globals.location)) {
                                rc.pickUpCheese(Globals.location);

                                if (rc.getRawCheese() >= 30*(1+2*rc.getGlobalCheese()/1000)) {
                                    goToState("returnCheese");
                                } else {
                                    discoveredCheese = false;

                                    targetNextCheese();

                                    if (!discoveredCheese) {
                                        targetLocation = getRandomMinePosition().translate(random.nextInt(7) - 4,
                                                random.nextInt(7) - 4);
                                    }

                                }
                            } else {
                                discoveredCheese = false;
                                targetNextCheese();
                                if (!discoveredCheese) {
                                    if (rc.getRawCheese() > 0) {
                                        goToState("returnCheese");
                                    } else {
                                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth),random.nextInt(Globals.mapHeight));
                                    }

                                }

                            }
                        }
                    } else {
                        if (Globals.location.equals(targetLocation)) {
                            discoveredCheese = false;
                            targetNextCheese();
                            if (!discoveredCheese) {
                                targetLocation = getRandomMinePosition().translate(random.nextInt(7) - 4,
                                        random.nextInt(7) - 4);
                            }

                        }

                        targetNextCheese();
                    }

                    if (canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                    if(rc.getRoundNum()> 2000-Math.max(Globals.mapWidth, Globals.mapHeight)&&rc.getRawCheese() > 0){
                        goToState("returnCheese");
                    }
                } else if (state.equals("returnCheese")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();

                    if (rc.getRawCheese() == 0) {
                        goToState("collectCheese");
                    } else if (Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        rc.turn(Utils.getDirectionTo(Globals.location, ratKingLocation));

                        rc.transferCheese(ratKingLocation, rc.getRawCheese());

                        goToState("collectCheese");
                    } else {
                        senseEnvironment();

                        if (rc.isMovementReady()) {
                            Direction direction = Pathfinding.getNextMove(ratKingLocation);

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

                    if (canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("fleeCat")) {
                    if (targetLocation.distanceSquaredTo(Globals.location) <= 40) {
                        goToState(previousState);
                    }

                    senseEnvironment();
                    RobotInfo[] cat = rc.senseNearbyRobots(-1, Team.NEUTRAL);
                    for(int i=0;i<cat.length;i++){
                        if(rc.canAttack(cat[i].getLocation())){
                            rc.attack(cat[i].getLocation());
                        }
                    }
                    if (rc.isMovementReady()) {
                        if (fleeingCatTimer >= 0 || fleeingCatTimer % 2 == 0) {
                            Direction direction = Pathfinding.getNextMove(targetLocation);

                            if (direction != null) {
                                rc.turn(direction);

                                if (rc.canMove(direction)) {
                                    rc.move(direction);
                                } else {
                                    Map.update(Globals.location.add(direction), false);
                                }
                            }
                        } else {
                            rc.turn(Utils.flip(rc.getDirection()));

                            if (!canSeeCat()) {
                                goToState(previousState);
                            }
                        }
                    }

                    rc.squeak(0);

                    fleeingCatTimer--;
                }

                if (Micro.inMicro()) {
                    rc.setIndicatorString("micro " + Micro.timer);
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
