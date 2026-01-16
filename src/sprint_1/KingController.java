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
import battlecode.common.UnitType;

public class KingController {
    private static int EMERGENCY_KING_HP = 300;
    private static int EMERGENCY_KING_CHEESE = 100;
    private static int DEFEND_KING = 400;
    private static int KING_AVOID_CAT_TIMER = 10;

    private static Random random = new Random();

    public static RobotController rc;

    private static MapLocation spawnLocation;

    private static MapLocation escapeCatLocation;
    private static int lastSeenCatTimer = 0;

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


    public static boolean pickupClosestCheese() throws GameActionException {
        MapLocation currMapLocation = rc.getLocation();
        MapLocation mapLocation;

        boolean pickedUp = false;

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

    private static void handleSqueaks() throws GameActionException {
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
    }

    
//code for directional king spawning
    private static final Direction[] SECTORS = {
        Direction.NORTH,
        Direction.NORTHEAST,
        Direction.EAST,
        Direction.SOUTHEAST,
        Direction.SOUTH,
        Direction.SOUTHWEST,
        Direction.WEST,
        Direction.NORTHWEST
    };
//code for directional king spawning/explorationdelegation
    private static Direction sampleExploreSector() {
        double kx = (double) Globals.location.x / Globals.mapWidth;
        double ky = (double) Globals.location.y / Globals.mapHeight;

        double[] weights = new double[SECTORS.length];
        double total = 0;

        for (int i = 0; i < SECTORS.length; i++) {
            Direction d = SECTORS[i];

            double wx;
            if (d.dx > 0) {          
                wx = 1 - kx;
            } else if (d.dx < 0) {   
                wx = kx;
            } else {                
                wx = 0.5;
            }

            double wy;
            if (d.dy > 0) {          
                wy = 1 - ky;
            } else if (d.dy < 0) {   
                wy = ky;
            } else {
                wy = 0.5;
            }

            double w = wx + wy;
            weights[i] = w;
            total += w;
        }

        double r = random.nextDouble() * total;
        for (int i = 0; i < SECTORS.length; i++) {
            r -= weights[i];
            if (r <= 0) return SECTORS[i];
        }

        return SECTORS[0];
    }
//spawns baby rat in a designated direction to explore
    private static void spawnBaby() throws GameActionException {
        Direction exploreDir = sampleExploreSector();

        if (rc.getDirection() != exploreDir && rc.canTurn(exploreDir)) {
            rc.turn(exploreDir);
        }

        trySpawnOptimized(exploreDir);
        trySpawn(getRandomSpawnLocation());
    }

    public static void run(RobotController rc) throws GameActionException {
        KingController.rc = rc;

        Micro.init(rc);

        spawnLocation = Globals.location;

        Communications.setKingLocation(Globals.location);

        while (true) {
            if(!rc.getLocation().equals(Communications.getKingLocation())) {

                Clock.yield();

                rc.disintegrate();

                return;
            }

            Map.tick();

            Globals.senseEnemies();
            Globals.senseAllies();
            Globals.senseCats();

            Globals.updateSqueaks();
            handleSqueaks();

            senseEnvironment();

            pickupClosestCheese();

            MapLocation closestCatLocation = null;
            int closestCatDistance = 0;

            if(Globals.catInfos.length > 0) {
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
            }

            if(closestCatLocation != null) {
                escapeCatLocation = Utils.clampOnMap(new MapLocation(Globals.location.x + (Globals.location.x - closestCatLocation.x) * 10 / closestCatDistance, Globals.location.y + (Globals.location.y - closestCatLocation.y) * 10 / closestCatDistance));

                lastSeenCatTimer = KING_AVOID_CAT_TIMER;

                rc.setIndicatorLine(Globals.location, closestCatLocation, 255, 0, 0);
            }


            lastSeenCatTimer--;

            if(Globals.enemyInfos.length > 3 || (Globals.enemyInfos.length > 0 && Globals.catInfos.length == 0)) {
                Micro.enterMicro();
            }

            if(!Micro.inMicro()) {
                Communications.setDefenseMode(false);
            }

            if (Micro.inMicro()) {
                Micro.runKingMicro(Globals.enemyInfos, Globals.catInfos);

                Globals.updateLocation();
                Communications.setKingLocation(Globals.location);

                MapLocation closestRatLocation = null;
                int closestRatDistance = 0;

                if(Globals.enemyInfos.length >= Globals.allyInfos.length) {
                    for(int i = 0; i < Globals.enemyInfos.length; i++) {
                        MapLocation location = Globals.enemyInfos[i].location;
                        int distance = Utils.limmyDistance(location, Globals.location);

                        if(closestRatLocation == null || distance < closestRatDistance) {
                            closestRatLocation = location;
                            closestRatDistance = distance;
                        }
                    }

                    if(closestRatLocation != null) {
                        if(rc.getHealth() < DEFEND_KING) {
                            Communications.setDefenseMode(true);
                            Communications.setDefenseLocation(closestRatLocation);
                        }

                        MapLocation bestSpawnLocation = null;
                        int bestSpawnDistance = 0;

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

                            int ratDistance = location.distanceSquaredTo(closestRatLocation);

                            if(bestSpawnLocation == null || ratDistance < bestSpawnDistance) {
                                bestSpawnLocation = location;
                                bestSpawnDistance = ratDistance;
                            }

                            rc.setIndicatorDot(location, 200, 200, 200);
                        }

                        if(bestSpawnLocation != null) {
                            rc.setIndicatorDot(bestSpawnLocation, 0, 200, 0);

                            if(rc.canBuildRat(bestSpawnLocation)) {
                                Direction direction = Utils.getDirectionTo(Globals.location, bestSpawnLocation);
                                
                                if(rc.canTurn(direction)) rc.turn(direction);

                                Communications.setRatSpawnType(0);
                                rc.buildRat(bestSpawnLocation);
                            }
                        }
                    }
                }
            } else if (rc.isMovementReady()) {
                MapLocation targetLocation = spawnLocation;
                int counter = 1;

                if(lastSeenCatTimer > 0) {
                    targetLocation = escapeCatLocation;
                } else {
                    int mineCount = Communications.getMineCount();

                    rc.setIndicatorLine(Globals.location, spawnLocation, 255, 255, 0);

                    for(int i = 0; i < mineCount; i++) {
                        MapLocation mine = Communications.getMine(i);

                        rc.setIndicatorLine(Globals.location, mine, 0, 255, 255);

                        targetLocation = targetLocation.translate(mine.x, mine.y);
                        
                        counter++;
                    }

                    targetLocation = new MapLocation(targetLocation.x / counter, targetLocation.y / counter);
                }

                if(Utils.manhatanDistance(Globals.location, targetLocation) > 3) {
                    Direction direction = Cats.avoid(Pathfinding.getNextMoveBfs(targetLocation));

                    if (direction != null) {
                        if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                        if (rc.canMove(direction)) {
                            rc.move(direction);
                        } else {
                            Map.updateTemporary(Globals.location.add(direction), false);
                        }
                    }
                }

                Globals.updateLocation();
                Communications.setKingLocation(Globals.location);
            }

            if(closestCatLocation != null) {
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

                    int catDistance = location.distanceSquaredTo(closestCatLocation);

                    if(bestBlockLocation == null || catDistance < bestBlockDistance) {
                        bestBlockLocation = location;
                        bestBlockDistance = catDistance;
                    }

                    rc.setIndicatorDot(location, 200, 200, 200);
                }

                if(bestBlockLocation != null) {
                    rc.setIndicatorDot(bestBlockLocation, 0, 200, 0);

                    int catDistance = bestBlockLocation.distanceSquaredTo(closestCatLocation);

                    if(catDistance <= Globals.location.distanceSquaredTo(closestCatLocation) && rc.canPlaceDirt(bestBlockLocation)) {
                        rc.placeDirt(bestBlockLocation);
                    }
                }
            }

            if(rc.getHealth() < EMERGENCY_KING_HP && rc.getAllCheese() > EMERGENCY_KING_CHEESE && !Communications.getPanicMode()) {
                Communications.setPanicMode(true);

                int nMines = Communications.getMineCount();

                if (nMines > 0) {
                    int mineIndex = random.nextInt(nMines);

                    Communications.setPanicKingLocation(Communications.getMine(mineIndex));
                } else {
                    Communications.setPanicKingLocation(spawnLocation);
                }
            }

            int targetMiceCount = 8 + rc.getGlobalCheese() / 200;

            if (rc.getCurrentRatCost() < (GameConstants.BUILD_ROBOT_BASE_COST + GameConstants.BUILD_ROBOT_COST_INCREASE * targetMiceCount / GameConstants.NUM_ROBOTS_FOR_COST_INCREASE)) {
                Communications.setRatSpawnType(0);
                spawnBaby();
                
                /* 
                MapLocation target = new MapLocation(Globals.mapWidth - Globals.location.x,
                    Globals.mapHeight - Globals.location.y);

                Direction direction = Utils.getDirectionTo(Globals.location, target);

                if(rc.canTurn(direction)) rc.turn(direction);

                trySpawnOptimized(direction);

                MapLocation location = getRandomSpawnLocation();

                

                if (rc.canBuildRat(location)) {
                    rc.buildRat(location);
                } else {
                    for(int i = 0; i < 16; i++) {
                        location = getSpawnLocationFromIndex(i);

                        if (rc.canBuildRat(location)) rc.buildRat(location);
                    }
                }*/
            }

            Clock.yield();
        }
    }
}