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

                if (count % 5 == 0 && rc.getCurrentRatCost() < (10 + 10 * minNumMice / 4)
                        || rc.senseNearbyRobots(-1, Globals.enemyTeam).length > 0) {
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

                            System.out.println("Located Mine " + location);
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

        public static int microTimer = 0;

        public static RobotInfo[] enemyInfos;
        public static RobotInfo[] allyInfos;
        public static char[] microArray;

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

        private static void updateMicro(int dx, int dy) throws GameActionException {
            int access = (dy + 1) * 3 + (dx + 1);

            microArray[access] = (char) 100;

            MapLocation location = Globals.location.translate(dx, dy);

            for (RobotInfo info : enemyInfos) {
                microArray[access] += -location.distanceSquaredTo(info.getLocation()) * 3;
            }

            MapLocation ratKingLocation = Communications.getKingLocation();
            Direction awayFromKing = Utils.flip(Utils.getDirectionTo(Globals.location, ratKingLocation));
            microArray[access] -= location.distanceSquaredTo(Globals.location.add(awayFromKing));

            if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && rc.senseRobotAtLocation(location) != null)
                microArray[access] += -30;
            if ((dx != 0 || dy != 0) && rc.canSenseLocation(location) && !rc.sensePassability(location))
                microArray[access] = (char) 0;

            int displayValue = Math.max(((int) microArray[access] - 80) * 5, 0);
            rc.setIndicatorDot(location, displayValue, displayValue, displayValue);
        }

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            enterState(state);

            int mineCount = Communications.getMineCount();
            if (mineCount >= 8 || random.nextInt(8) < mineCount)
                goToState("collectCheese");

            while (true) {
                Globals.update();

                enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);

                if (enemyInfos.length > 0) {
                    if (microTimer == 0)
                        System.out.println("Entered micro!");

                    microTimer = 7;
                }

                if (microTimer > 0) {
                    microTimer--;

                    if (rc.isMovementReady()) {
                        allyInfos = rc.senseNearbyRobots(-1, Globals.allyTeam);

                        microArray = Constants.nullString4096.toCharArray();

                        updateMicro(-1, 0);
                        updateMicro(-1, 1);
                        updateMicro(-1, -1);

                        updateMicro(0, 0);
                        updateMicro(0, 1);
                        updateMicro(0, -1);

                        updateMicro(1, 0);
                        updateMicro(1, 1);
                        updateMicro(1, -1);

                        int value = microArray[4];
                        Direction moveDirection = Direction.CENTER;

                        if (microArray[0] > value) {
                            value = microArray[0];
                            moveDirection = Direction.SOUTHWEST;
                        }

                        if (microArray[1] > value) {
                            value = microArray[1];
                            moveDirection = Direction.SOUTH;
                        }

                        if (microArray[2] > value) {
                            value = microArray[2];
                            moveDirection = Direction.SOUTHEAST;
                        }

                        if (microArray[3] > value) {
                            value = microArray[3];
                            moveDirection = Direction.WEST;
                        }

                        if (microArray[5] > value) {
                            value = microArray[5];
                            moveDirection = Direction.EAST;
                        }

                        if (microArray[6] > value) {
                            value = microArray[6];
                            moveDirection = Direction.NORTHWEST;
                        }

                        if (microArray[7] > value) {
                            value = microArray[7];
                            moveDirection = Direction.NORTH;
                        }

                        if (microArray[8] > value) {
                            value = microArray[8];
                            moveDirection = Direction.NORTHEAST;
                        }

                        for (int i = 0; i < 9; i++) {
                            System.out.println(i + " " + (int) microArray[i]);
                        }

                        System.out.println(moveDirection);

                        if (moveDirection != Direction.CENTER) {
                            if (rc.canTurn())
                                rc.turn(moveDirection);

                            if (rc.canMove(moveDirection))
                                rc.move(moveDirection);
                        }

                        if (rc.canThrowRat()) {
                            rc.throwRat();
                        } else {
                            Globals.update();

                            for (RobotInfo info : enemyInfos) {
                                MapLocation enemyLocation = info.getLocation();

                                // TODO: For some reason doesn't always attack rat king
                                if (enemyLocation.isAdjacentTo(Globals.location) || (info.getType() == UnitType.RAT_KING
                                        && Utils.nearRatKing(Globals.location, enemyLocation))) {
                                    Direction enemyDirection = Utils.getDirectionTo(Globals.location, enemyLocation);

                                    MapLocation enemyLeft = Globals.location.add(enemyDirection.rotateLeft());
                                    MapLocation enemyRight = Globals.location.add(enemyDirection.rotateRight());

                                    boolean canPlaceTrapLeft = rc.canPlaceRatTrap(enemyLeft);
                                    boolean canPlaceTrapRight = rc.canPlaceRatTrap(enemyRight);

                                    if (canPlaceTrapLeft || canPlaceTrapRight) {
                                        if (canPlaceTrapLeft)
                                            rc.placeRatTrap(enemyLeft);
                                        if (canPlaceTrapRight && rc.canPlaceRatTrap(enemyRight))
                                            rc.placeRatTrap(enemyRight);
                                    } else if (rc.canCarryRat(enemyLocation)) {
                                        rc.carryRat(enemyLocation);

                                        break;
                                    } else if (rc.canAttack(enemyLocation)) {
                                        rc.attack(enemyLocation);

                                        break;
                                    }
                                }
                            }
                        }
                    }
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
                            rc.turn(direction);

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
                                System.out.println("");
                                if (rc.getRawCheese() >= 50) {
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
                                    targetLocation = new MapLocation(random.nextInt(Globals.mapWidth),
                                            random.nextInt(Globals.mapHeight));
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
                        // System.out.println("d");
                    }

                    if (canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("returnCheese")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();

                    if (Utils.nearRatKing(Globals.location, ratKingLocation)) {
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

                if (microTimer > 0) {
                    rc.setIndicatorString("micro " + microTimer);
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
