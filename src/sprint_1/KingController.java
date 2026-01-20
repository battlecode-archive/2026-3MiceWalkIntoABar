package sprint_1;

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

public class KingController {
    private static Random random = new Random();

    public static RobotController rc;
    private static MapLocation spawnLocation;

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
        if (Globals.rc.canBuildRat(location)) {
            Globals.rc.buildRat(location);

            if(rc.canTurn(Utils.getDirectionTo(Globals.location, location))) {
                rc.turn(Utils.getDirectionTo(Globals.location, location));
            }
        }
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

    private static MapLocation getClosestCatLocation() {
        MapLocation closestCatLocation = null;
        int closestCatDistance = 0;

        for(int i = 0; i < Globals.catInfos.length; i++) {
            MapLocation location = Globals.catInfos[i].location;
            int distance = Utils.limmyDistance(location, Globals.location);

            if(closestCatLocation == null || distance < closestCatDistance) {
                closestCatLocation = location;
                closestCatDistance = distance;
            }

            MapLocation location2 = Globals.catInfos[i].location.translate(1, 0);
            int distance2 = Utils.limmyDistance(location2, Globals.location);

            if(closestCatLocation == null || distance2 < closestCatDistance) {
                closestCatLocation = location2;
                closestCatDistance = distance2;
            }

            MapLocation location3 = Globals.catInfos[i].location.translate(0, 1);
            int distance3 = Utils.limmyDistance(location3, Globals.location);

            if(closestCatLocation == null || distance3 < closestCatDistance) {
                closestCatLocation = location3;
                closestCatDistance = distance3;
            }

            MapLocation location4 = Globals.catInfos[i].location.translate(1, 1);
            int distance4 = Utils.limmyDistance(location4, Globals.location);

            if(closestCatLocation == null || distance4 < closestCatDistance) {
                closestCatLocation = location4;
                closestCatDistance = distance4;
            }
        }

        return closestCatLocation;
    }

    private static void placeBlockingDirt(MapLocation blockLocation) throws GameActionException {
        MapLocation bestBlockLocation = null;
        int bestBlockDistance = 0;

        for(int i = 0; i < 16; i++) {
            int access = i;

            if(access >= 6) access += 3;
            if(access >= 11) access += 3;
            if(access >= 16) access += 3;

            int x = access % 5 - 2;
            int y = access / 5 - 2;

            MapLocation location = Globals.location.translate(x, y);

            if(!rc.onTheMap(location)) continue;
            if(!rc.sensePassability(location)) continue;
            if(rc.senseRobotAtLocation(location) != null) continue;

            int blockDistance = location.distanceSquaredTo(blockLocation);

            if(bestBlockLocation == null || blockDistance < bestBlockDistance) {
                bestBlockLocation = location;
                bestBlockDistance = blockDistance;
            }

            rc.setIndicatorDot(location, 200, 200, 200);
        }

        if(bestBlockLocation != null) {
            rc.setIndicatorDot(bestBlockLocation, 0, 200, 0);

            int blockDistance = bestBlockLocation.distanceSquaredTo(blockLocation);

            if(blockDistance <= Globals.location.distanceSquaredTo(blockLocation) && rc.canPlaceDirt(bestBlockLocation)) {
                rc.placeDirt(bestBlockLocation);
            }
        }
    }

    private static MapLocation getClosestEnemyLocation() {
        MapLocation closestRatLocation = null;
        int closestRatDistance = 0;

        for(int i = 0; i < Globals.enemyInfos.length; i++) {
            MapLocation location = Globals.enemyInfos[i].location;
            int distance = Utils.limmyDistance(location, Globals.location);

            if(closestRatLocation == null || distance < closestRatDistance) {
                closestRatLocation = location;
                closestRatDistance = distance;
            }
        }

        return closestRatLocation;
    }

    private static void placeDefensiveRat(MapLocation targetLocation) throws GameActionException {
        MapLocation bestLocation = null;
        int bestDistance = 0;

        for(int i = 0; i < 16; i++) {
            int access = i;

            if(access >= 6) access += 3;
            if(access >= 11) access += 3;
            if(access >= 16) access += 3;

            int x = access % 5 - 2;
            int y = access / 5 - 2;

            MapLocation location = Globals.location.translate(x, y);

            if(!rc.onTheMap(location)) continue;
            if(!rc.sensePassability(location)) continue;
            if(rc.senseRobotAtLocation(location) != null) continue;

            int distance = location.distanceSquaredTo(targetLocation);

            if(bestLocation == null || distance < bestDistance) {
                bestLocation = location;
                bestDistance = distance;
            }

            rc.setIndicatorDot(location, 200, 200, 200);
        }

        if(bestLocation != null) {
            rc.setIndicatorDot(bestLocation, 0, 200, 0);

            if(rc.canBuildRat(bestLocation)) {
                rc.canBuildRat(bestLocation);
            }
        }
    }

    private static MapLocation getRandomSpawnLocation() {
        int randomValue = random.nextInt(16);

        return getSpawnLocationFromIndex(randomValue);
    }

    private static void senseEnvironment() throws GameActionException {
        MapInfo[] mapInfos = rc.senseNearbyMapInfos(10);

        for(MapInfo mapInfo: mapInfos) {
            if(mapInfo.isWall()) {
                MapLocation location = mapInfo.getMapLocation();

                Map.update(location, false);

                if(rc.onTheMap(location.translate(-1, 1))) Map.update(location.translate(-1, 1), false);
                if(rc.onTheMap(location.translate(0, 1))) Map.update(location.translate(0, 1), false);
                if(rc.onTheMap(location.translate(1, 1))) Map.update(location.translate(1, 1), false);

                if(rc.onTheMap(location.translate(-1, 0))) Map.update(location.translate(-1, 0), false);
                if(rc.onTheMap(location.translate(1, 0))) Map.update(location.translate(1, 0), false);

                if(rc.onTheMap(location.translate(-1, -1))) Map.update(location.translate(-1, -1), false);
                if(rc.onTheMap(location.translate(0, -1))) Map.update(location.translate(0, -1), false);
                if(rc.onTheMap(location.translate(1, -1))) Map.update(location.translate(1, -1), false);
            } else if(!mapInfo.isPassable()) {
                MapLocation location = mapInfo.getMapLocation();

                Map.updateTemporary(location, false);

                if(rc.onTheMap(location.translate(-1, 1))) Map.updateTemporary(location.translate(-1, 1), false);
                if(rc.onTheMap(location.translate(0, 1))) Map.updateTemporary(location.translate(0, 1), false);
                if(rc.onTheMap(location.translate(1, 1))) Map.updateTemporary(location.translate(1, 1), false);

                if(rc.onTheMap(location.translate(-1, 0))) Map.updateTemporary(location.translate(-1, 0), false);
                if(rc.onTheMap(location.translate(1, 0))) Map.updateTemporary(location.translate(1, 0), false);

                if(rc.onTheMap(location.translate(-1, -1))) Map.updateTemporary(location.translate(-1, -1), false);
                if(rc.onTheMap(location.translate(0, -1))) Map.updateTemporary(location.translate(0, -1), false);
                if(rc.onTheMap(location.translate(1, -1))) Map.updateTemporary(location.translate(1, -1), false);
            }
        }
    }

    public static boolean shouldMakeCatKillers() {
        if(Globals.rc.getRoundNum() >= 1800 && Globals.rc.getGlobalCheese() > 400) return true;
        
        return Globals.rc.isCooperation() && Globals.rc.getRoundNum() >= 1000 && random.nextInt(3) == 0;
    }

    public static void run(RobotController rc) throws GameActionException {
        random.setSeed(rc.getID());
        
        KingController.rc = rc;

        Micro.init(rc);

        spawnLocation = Globals.location;

        while (true) {
            Globals.update();

            RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);
            
            Globals.senseCats();
            Globals.senseEnemies();

            boolean microSqueak = false;

            if(Globals.catInfos.length > 0 && Utils.manhatanDistance(Globals.location, Globals.catInfos[0].getLocation()) <= 3) {
                panicMode = true;
            } else {
                panicMode = false;
            }
            
            Communications.setPanicMode(panicMode);

            if (enemyInfos.length > 0 || Globals.catInfos.length > 0 || microSqueak) {
                Micro.enterMicro();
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

                if((message >> 28) == 1) { //is mine squeak
                    MapLocation location = Communications.readMineSqueak(message);

                    if (!Communications.foundMine(location)) {
                        Communications.addMine(location);

                        rc.setTimelineMarker("Located Mine " + location, 0, 0, 255);
                    }
                }
            }

            if (Micro.inMicro()) {
                Micro.runKingMicro(enemyInfos, Globals.catInfos);
            } else {
                senseEnvironment();

                if (rc.isMovementReady()) {
                    MapLocation targetLocation = spawnLocation;
                    int counter = 1;

                    int mineCount = Communications.getMineCount();

                    rc.setIndicatorLine(Globals.location, spawnLocation, 255, 255, 0);

                    for(int i = 0; i < mineCount; i++) {
                        MapLocation mine = Communications.getMine(i);

                        rc.setIndicatorLine(Globals.location, mine, 0, 255, 255);

                        targetLocation = targetLocation.translate(mine.x, mine.y);
                        
                        counter++;
                    }

                    targetLocation = new MapLocation(targetLocation.x / counter, targetLocation.y / counter);

                    rc.setIndicatorLine(Globals.location, targetLocation, 255, 255, 255);

                    if(Utils.manhatanDistance(Globals.location, targetLocation) > 3) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (direction != null) {
                            if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                            if (rc.canMove(direction)) {
                                rc.move(direction);
                            } else {
                                Map.updateTemporary(Globals.location.add(direction), false);
                            }
                        }
                    }
                }
            }

            Globals.update();

            Communications.setKingLocation(Globals.location);

            MapLocation closestCatLocation = getClosestCatLocation();
            if(closestCatLocation != null) placeBlockingDirt(closestCatLocation);

            MapLocation closestEnemyLocation = getClosestEnemyLocation();

            if(closestEnemyLocation != null) {
                Communications.setRatSpawnType(0);
                placeDefensiveRat(closestEnemyLocation);
            }

            int targetMiceCount = 8 + rc.getGlobalCheese() / 200;

            if (!panicMode && rc.getCurrentRatCost() < (GameConstants.BUILD_ROBOT_BASE_COST + GameConstants.BUILD_ROBOT_COST_INCREASE * targetMiceCount / GameConstants.NUM_ROBOTS_FOR_COST_INCREASE) || (enemyInfos.length > 0 && rc.getAllCheese() > 100)) {
                        
                if(shouldMakeCatKillers()) {
                    Communications.setRatSpawnType(1);
                } else {
                    Communications.setRatSpawnType(0);
                }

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

            if(!Micro.inMicro()) {
                rc.setIndicatorString("Cheese: " + rc.getGlobalCheese());
            }

            Clock.yield();
        }
    }
}
