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
import battlecode.common.Team;

public class KingController {
    private static Random random = new Random();

    public static RobotController rc;
    private static MapLocation spawnLocation;

    private static boolean panicMode = false;

    public static int kingidx=8;
    public static boolean spawnedKing = false;

    public static boolean shouldSpawnNewKing() throws GameActionException{
        
        boolean endOfMath = (rc.getRoundNum() >= 1950 && rc.getGlobalCheese() > 200) || rc.getGlobalCheese() > 3000 && kingidx == 0;
        boolean enoughCheese = rc.getGlobalCheese() > 3000 + kingidx*800;
        boolean holdingMedium = rc.getGlobalCheese() > 2000 + kingidx * 800 && rc.getRoundNum() > 1000 && kingidx < 3 && rc.getCurrentRatCost() >= 60;
        if(endOfMath || ((Communications.getKingIdx() != 4 && !spawnedKing && !(rc.senseNearbyRobots(-1,Globals.enemyTeam).length > 0)) && (rc.getRoundNum() < 1150 && (enoughCheese || holdingMedium)))){
            MapLocation nextLoc = findPassable3x3Center(rc.senseNearbyMapInfos());
            if(nextLoc != null){
                Communications.setNextKingLocation(nextLoc);
                Communications.setSpawnNewKing(true);
                spawnedKing = true;
                return true;
            }
        }
        if(rc.getCurrentRatCost() < 60 || (rc.senseNearbyRobots(-1,Globals.enemyTeam).length>0) || Communications.getKingIdx()==4){
           Communications.setSpawnNewKing(false); 
        }
        return false;
    }
    public static MapLocation findPassable3x3Center(MapInfo[] locs) {
        MapLocation o = rc.getLocation();

        // 11x11 grid centered on king
        boolean[] seen = new boolean[121];
        boolean[] pass = new boolean[121];

        for (int i = 0; i < locs.length; i++) {
            MapLocation m = locs[i].getMapLocation();
            int dx = m.x - o.x;
            int dy = m.y - o.y;

            if (dx < -5 || dx > 5 || dy < -5 || dy > 5) continue;

            int idx = (dx + 5) * 11 + (dy + 5);
            seen[idx] = true;
            pass[idx] = locs[i].isPassable();
        }

        // Candidate centers must allow a full 3x3 (±1) inside vision
        for (int cx = 1; cx <= 9; cx++) {
            for (int cy = 1; cy <= 9; cy++) {

                int dx = cx - 5;
                int dy = cy - 5;

                // Exclude overlap with king 3x3
                if (Math.abs(dx) <= 2 && Math.abs(dy) <= 2) continue;

                int c = cx * 11 + cy;

                // Check full 3x3
                if (
                    seen[c] && pass[c] &&

                    seen[c - 12] && pass[c - 12] &&
                    seen[c - 11] && pass[c - 11] &&
                    seen[c - 10] && pass[c - 10] &&

                    seen[c - 1]  && pass[c - 1]  &&
                    seen[c + 1]  && pass[c + 1]  &&

                    seen[c + 10] && pass[c + 10] &&
                    seen[c + 11] && pass[c + 11] &&
                    seen[c + 12] && pass[c + 12]
                ) {
                    return o.translate(dx, dy);
                }
            }
        }

        return null;
    }
    private static int prioritizeMineTimer = 0;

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

    private static void tryPlaceDirt(MapLocation location) throws GameActionException {
        if (Globals.rc.canPlaceDirt(location)) {
            Globals.rc.placeDirt(location);
        }
    }

    private static void tryPlaceDirtOptimized(Direction direction) throws GameActionException {
        switch(direction) {
            case Direction.NORTH:
                tryPlaceDirt(Globals.location.translate(0, 2));
                tryPlaceDirt(Globals.location.translate(-1, 2));
                tryPlaceDirt(Globals.location.translate(1, 2));
                
                break;

            case Direction.NORTHEAST:
                tryPlaceDirt(Globals.location.translate(2, 2));
                tryPlaceDirt(Globals.location.translate(1, 2));
                tryPlaceDirt(Globals.location.translate(2, 1));
                
                break;

            case Direction.EAST:
                tryPlaceDirt(Globals.location.translate(2, 0));
                tryPlaceDirt(Globals.location.translate(2, 1));
                tryPlaceDirt(Globals.location.translate(2, -1));
                
                break;

            case Direction.SOUTHEAST:
                tryPlaceDirt(Globals.location.translate(2, -2));
                tryPlaceDirt(Globals.location.translate(2, -1));
                tryPlaceDirt(Globals.location.translate(1, -2));
                
                break;

            case Direction.SOUTH:
                tryPlaceDirt(Globals.location.translate(0, -2));
                tryPlaceDirt(Globals.location.translate(-1, -2));
                tryPlaceDirt(Globals.location.translate(1, -2));
                
                break;

            case Direction.SOUTHWEST:
                tryPlaceDirt(Globals.location.translate(-2, -2));
                tryPlaceDirt(Globals.location.translate(-2, -1));
                tryPlaceDirt(Globals.location.translate(-1, -2));
                
                break;

            case Direction.WEST:
                tryPlaceDirt(Globals.location.translate(-2, 0));
                tryPlaceDirt(Globals.location.translate(-2, 1));
                tryPlaceDirt(Globals.location.translate(-2, -1));
                
                break;

            case Direction.NORTHWEST:
                tryPlaceDirt(Globals.location.translate(-2, 2));
                tryPlaceDirt(Globals.location.translate(-2, 1));
                tryPlaceDirt(Globals.location.translate(-1, 2));
                
                break;
        }
    }
        private static boolean isKingFullyStuck() throws GameActionException {

            if (!rc.isMovementReady()) return false;

            for (Direction d : Direction.values()) {
                if (d == Direction.CENTER) continue;
                if (rc.canMove(d)) return false;
            }
            return true;
        }


    private static boolean tryDigDirt(MapLocation location) throws GameActionException {
        if (Globals.rc.canRemoveDirt(location)) {
            Globals.rc.removeDirt(location);
            return true;
        }
        return false;
    }

    private static boolean tryDigDirtOptimized(Direction direction) throws GameActionException {
        switch(direction) {
            case Direction.NORTH:
                if (tryDigDirt(Globals.location.translate(0, 2))) return true;
                if (tryDigDirt(Globals.location.translate(-1, 2))) return true;
                if (tryDigDirt(Globals.location.translate(1, 2))) return true;
                return false;

            case Direction.NORTHEAST:
                if (tryDigDirt(Globals.location.translate(2, 2))) return true;
                if (tryDigDirt(Globals.location.translate(2, 1))) return true;
                if (tryDigDirt(Globals.location.translate(2, 0))) return true;
                if (tryDigDirt(Globals.location.translate(1, 2))) return true;
                if (tryDigDirt(Globals.location.translate(0, 2))) return true;
                return false;

            case Direction.EAST:
                if (tryDigDirt(Globals.location.translate(2, 0))) return true;
                if (tryDigDirt(Globals.location.translate(2, 1))) return true;
                if (tryDigDirt(Globals.location.translate(2, -1))) return true;
                return false;

            case Direction.SOUTHEAST:
                if (tryDigDirt(Globals.location.translate(2, -2))) return true;
                if (tryDigDirt(Globals.location.translate(2, -1))) return true;
                if (tryDigDirt(Globals.location.translate(2, 0))) return true;
                if (tryDigDirt(Globals.location.translate(1, -2))) return true;
                if (tryDigDirt(Globals.location.translate(0, -2))) return true;
                return false;

            case Direction.SOUTH:
                if (tryDigDirt(Globals.location.translate(0, -2))) return true;
                if (tryDigDirt(Globals.location.translate(-1, -2))) return true;
                if (tryDigDirt(Globals.location.translate(1, -2))) return true;
                return false;

            case Direction.SOUTHWEST:
                if (tryDigDirt(Globals.location.translate(-2, -2))) return true;
                if (tryDigDirt(Globals.location.translate(-2, -1))) return true;
                if (tryDigDirt(Globals.location.translate(-2, 0))) return true;
                if (tryDigDirt(Globals.location.translate(-1, -2))) return true;
                if (tryDigDirt(Globals.location.translate(0, -2))) return true;
                return false;

            case Direction.WEST:
                if (tryDigDirt(Globals.location.translate(-2, 0))) return true;
                if (tryDigDirt(Globals.location.translate(-2, 1))) return true;
                if (tryDigDirt(Globals.location.translate(-2, -1))) return true;
                return false;

            case Direction.NORTHWEST:
                if (tryDigDirt(Globals.location.translate(-2, 2))) return true;
                if (tryDigDirt(Globals.location.translate(-2, 1))) return true;
                if (tryDigDirt(Globals.location.translate(-2, 0))) return true;
                if (tryDigDirt(Globals.location.translate(-1, 2))) return true;
                if (tryDigDirt(Globals.location.translate(0, 2))) return true;
                return false;

            default:
                return false;
        }
    }

    private static boolean tryDigOutIfStuck(MapLocation targetLocation) throws GameActionException {
        if (!isKingFullyStuck()) return false;
        if (!rc.isActionReady()) return false;

        Direction pref = Utils.getDirectionTo(Globals.location, targetLocation);
        if (pref == null || pref == Direction.CENTER) pref = Direction.NORTH;

        Direction[] dirs = new Direction[] {
            pref,
            pref.rotateLeft(),
            pref.rotateRight(),
            pref.rotateLeft().rotateLeft(),
            pref.rotateRight().rotateRight(),
            pref.opposite()
        };

        for (Direction d : dirs) {
            if (tryDigDirtOptimized(d)) {
                rc.setIndicatorString("KING DIG OUT: " + d);
                return true;
            }
        }

        for (int i = 0; i < 16; i++) {
            MapLocation m = getSpawnLocationFromIndex(i);
            if (tryDigDirt(m)) {
                rc.setIndicatorString("KING DIG OUT: ring " + i);
                return true;
            }
        }

        return false;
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
    
    public static void pickupCheese() throws GameActionException {
        MapLocation base = Globals.location;
        MapLocation m;

        // y = -2
        m = base.translate(-2, -2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate(-1, -2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 0, -2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 1, -2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 2, -2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);

        // y = -1
        m = base.translate(-2, -1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate(-1, -1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 0, -1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 1, -1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 2, -1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);

        // y = 0
        m = base.translate(-2,  0); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate(-1,  0); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base;                  if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 1,  0); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 2,  0); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);

        // y = 1
        m = base.translate(-2,  1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate(-1,  1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 0,  1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 1,  1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 2,  1); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);

        // y = 2
        m = base.translate(-2,  2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate(-1,  2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 0,  2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 1,  2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
        m = base.translate( 2,  2); if (rc.canPickUpCheese(m)) rc.pickUpCheese(m);
    }


    public static void run(RobotController rc) throws GameActionException {
        random.setSeed(rc.getID());
        
        KingController.rc = rc;
        kingidx = Communications.getKingIdx();

        Micro.init(rc);

        spawnLocation = Globals.location;

        while (true) {
            Globals.update();
            Globals.updateSqueaks();
            boolean kingStuckThisTurn = isKingFullyStuck();
            pickupCheese();

            RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);
            RobotInfo[] catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
            boolean microSqueak = false;
            shouldSpawnNewKing();
            if(catInfos.length > 0 && Utils.manhatanDistance(Globals.location, catInfos[0].getLocation()) <= 3) {
                panicMode = true;
            } else {
                panicMode = false;
            }
            
            Communications.setPanicMode(panicMode);

            if (enemyInfos.length > 0 || catInfos.length > 0 || microSqueak) {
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
                Micro.runKingMicro(enemyInfos, catInfos);
            } else {
                senseEnvironment();

                if (rc.isMovementReady()) {
                    MapLocation targetLocation = null;
                    int sumX = spawnLocation.x;
                    int sumY = spawnLocation.y;
                    int count = 1;

                    int kingCount = Communications.getKingIdx();
                    int mineCount = Communications.getMineCount();

                    if (kingidx < kingCount) {
                        int start = (kingidx * mineCount) / kingCount;
                        int end   = ((kingidx + 1) * mineCount) / kingCount;

                        for (int i = start; i < end; i++) {
                            MapLocation mine = Communications.getMine(i);
                            sumX += mine.x;
                            sumY += mine.y;
                            count++;
                        }
                    }

                    targetLocation = new MapLocation(sumX / count, sumY / count);
                    
                    if (kingStuckThisTurn) {
                        tryDigOutIfStuck(targetLocation);
                    }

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
            
            Communications.setKingLocation(Globals.location,kingidx);

            if(catInfos.length > 0) {
                Direction direction = Utils.getDirectionTo(Globals.location, catInfos[0].getLocation());

                tryPlaceDirtOptimized(direction);

                trySpawnOptimized(direction);
            }

            if(enemyInfos.length > 0) {
                Direction direction = Utils.getDirectionTo(Globals.location, enemyInfos[0].getLocation());

                trySpawnOptimized(direction);
            }

            int targetMiceCount = 8 + rc.getGlobalCheese() / 200;

            if (!panicMode && rc.getCurrentRatCost() < (GameConstants.BUILD_ROBOT_BASE_COST + GameConstants.BUILD_ROBOT_COST_INCREASE * targetMiceCount / GameConstants.NUM_ROBOTS_FOR_COST_INCREASE) || (enemyInfos.length > 0 && rc.getAllCheese() > 100)) {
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

            int mineCount = Communications.getMineCount();

            if( kingidx == 0 && prioritizeMineTimer <= 0 && mineCount > 0) {
                int priorityMine = Communications.getPriorityMine();

                priorityMine++;

                if(priorityMine >= mineCount) priorityMine = 0;

                Communications.setPriorityMine(priorityMine);

                prioritizeMineTimer = 20;
            }

            if(mineCount > 0) {
                rc.setIndicatorLine(Globals.location, Communications.getMine(Communications.getPriorityMine()), 255, 255, 0);
            }

            prioritizeMineTimer--;

            Clock.yield();
        }
    }
}
