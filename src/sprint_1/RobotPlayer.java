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
import battlecode.common.UnitType;

public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.init(rc);

        if (rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            boolean panicMode = Communications.getPanicMode();

            if(panicMode) {
                PanicController.run(rc);
            }

            int type = Communications.getRatSpawnType();

            if (type == 1) {
                CatKillerController.run(rc);
            } else {
                BabyController.run(rc);
            }
        }
    }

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



        public static void run(RobotController rc) throws GameActionException {
            KingController.rc = rc;

            Micro.init(rc);

            spawnLocation = Globals.location;
            int kingIdx=Communications.getKingIdx();

            int count = 0;


            while (true) {
                // System.out.println("King Round " + kingIdx);
                Globals.update();
                RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);
                RobotInfo[] catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);
                boolean microSqueak = false;
                // if(rc.getRoundNum()>30){
                //     Communications.setKingDuplicateMode(false);
                // }
                int currKingIdx=Communications.getKingIdx();
                System.out.println("Current King Index: "+currKingIdx);
                if(rc.getGlobalCheese() >=3000+500*currKingIdx && Communications.getKingDuplicateMode()==false && currKingIdx!=0 ){
                
                    Communications.setKingDuplicateMode(true);
                    MapLocation location;
                    if(currKingIdx<Communications.getMineCount()){
                        
                        location=Communications.getMine(currKingIdx);
                    }else{
                        MapInfo[] locs = rc.senseNearbyMapInfos();
                        location = findPassable3x3Center(locs);
                    }

                    if(location!=null)
                        Communications.setKingDuplicateLocation(location);
                    else
                    Communications.setKingDuplicateMode(false);
               
                }
                if(catInfos.length > 0 && Utils.limmyDistance(Globals.location, catInfos[0].getLocation()) <= 4) {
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

                    Globals.update();

                    Communications.setKingLocation(Globals.location,kingIdx);

                    if(catInfos.length > 0) {
                        Direction direction = Utils.getDirectionTo(Globals.location, catInfos[0].getLocation());

                        tryPlaceDirtOptimized(direction);

                        Communications.setRatSpawnType(0);
                        trySpawnOptimized(direction);
                    }

                    if(enemyInfos.length > 0) {
                        Direction direction = Utils.getDirectionTo(Globals.location, enemyInfos[0].getLocation());

                        Communications.setRatSpawnType(0);
                        trySpawnOptimized(direction);
                    }
                } else {
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        MapLocation targetLocation = spawnLocation;
                        int counter = 1;

                        int mineCount = Communications.getMineCount();

                        rc.setIndicatorLine(Globals.location, spawnLocation, 255, 255, 0);
                        if(kingIdx<mineCount){
                            targetLocation=Communications.getMine(kingIdx);
                            rc.setIndicatorLine(Globals.location, targetLocation, 0, 255, 255);
                        }else{

                            for(int i = 0; i < mineCount; i++) {
                                MapLocation mine = Communications.getMine(i);

                                rc.setIndicatorLine(Globals.location, mine, 0, 255, 255);

                                targetLocation = targetLocation.translate(mine.x, mine.y);
                                
                                counter++;
                            }

                            targetLocation = new MapLocation(targetLocation.x / counter, targetLocation.y / counter);
                        }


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


                if(rc.getHealth()<=25&&rc.getID()>=10000){
                   
                    Communications.setKingLocation(new MapLocation(0, 0),kingIdx);

                }else{
                    
                    Communications.setKingLocation(Globals.location,kingIdx);
                                           
                    
                }

                if(catInfos.length > 0) {
                    Direction direction = Utils.getDirectionTo(Globals.location, catInfos[0].getLocation());

                    tryPlaceDirtOptimized(direction);

                    Communications.setRatSpawnType(0);
                    trySpawnOptimized(direction);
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

                count++;
            }
        }
    }

    public class BabyController {
        public static final int TRAP_MIN_CHEESE = 800; // min cheese to be able to place trap
        public static final float TRAP_BASE_CHANCE = 0.05f;          // Base chance to place trap (or effective chance when rat is on top of king)
        public static final float TRAP_DISTANCE_BONUS_MULT = 10.0f;   // how much distance from king boosts chance to place trap (0 = no distance effect)

        public static Random random = new Random();
        public static String state = "locateCheese"; // Current state of the rate
        public static String previousState = "locateCheese"; // State to return to after fleeing

        public static MapLocation spawnLocation;
        public static MapLocation cheeseMineLocation = null;

        public static MapLocation targetLocation;
        public static RobotController rc;

        public static int fleeingCatTimer = 0;
        public static MapLocation lastFleedCatLocation;
        public static int lastFleedCatId;
        public static boolean markedFleedCat;

        public static boolean lookLeft = false;

        private static MapLocation getRandomMinePosition() throws GameActionException {
            int nMines = Communications.getMineCount();

            if (nMines > 0) {
                int mineIndex = random.nextInt(nMines);

                return Communications.getMine(mineIndex);
            } else {
                return new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
            }
        }

        private static MapLocation getLookForCheeseLocation() throws GameActionException {
            int mineCount = Communications.getMineCount();

            if(mineCount <= 2 || random.nextInt(mineCount * 2) == 0) {
                if(random.nextInt(3) == 0) {
                    MapLocation location = new MapLocation(Globals.mapWidth - Globals.location.x,
                        Globals.mapHeight - Globals.location.y).translate(random.nextInt(30) - 15, random.nextInt(30) - 15);

                        if(!rc.onTheMap(location)) {
                            return new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                        }

                        return location;
                } else {
                    return new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                }
            } else {
                MapLocation mine = getRandomMinePosition();

                return mine;
            }
        }

        private static boolean isBehindKing() throws GameActionException {
            MapLocation king = Communications.getClosestKing(Globals.location);

            int cx = Globals.mapWidth / 2;
            int cy = Globals.mapHeight / 2;

            MapLocation rat = Globals.location;
            int ratQx = Integer.compare(rat.x, cx);
            int ratQy = Integer.compare(rat.y, cy);

            int kingQx = Integer.compare(king.x, cx);
            int kingQy = Integer.compare(king.y, cy);

            // must be in same quadrant
            if (ratQx != kingQx || ratQy != kingQy) return false;

            // Manhattan distance from map center
            int ratCenterDist =
                Math.abs(rat.x - cx) + Math.abs(rat.y - cy);

            int kingCenterDist =
                Math.abs(king.x - cx) + Math.abs(king.y - cy);

            // rat is further toward the edge than king
            return ratCenterDist > kingCenterDist;
        }

        private static void attemptPlaceRatTrapNearby() throws GameActionException {
            if (rc.getGlobalCheese() < TRAP_MIN_CHEESE) return;
            if (isBehindKing()) {
                return;
            }

            // dist to RichardTheLionheart normalized by max possible distance on this map (Manhatten)
            MapLocation RichardTheLionheart = Communications.getClosestKing(Globals.location);
            int dist = Utils.manhatanDistance(Globals.location, RichardTheLionheart);
            int maxDist = (Globals.mapWidth - 1) + (Globals.mapHeight - 1);
            float normalizedDist = (maxDist > 0) ? (dist / (float) maxDist) : 0f; // 0..1

            // increase chance with distance
            float chance = TRAP_BASE_CHANCE * (1f + TRAP_DISTANCE_BONUS_MULT * normalizedDist);

            // If we want a limiter so tuning can't make it basically guaranteed
            //if (chance > 0.95f) chance = 0.95f;
            //if (chance < 0f) chance = 0f;

            // Randomfdsfadfs
            if (random.nextFloat() >= chance) return;

            if(!attemptPlaceRatTrap(Globals.location.add(Direction.NORTH))) {
                if(!attemptPlaceRatTrap(Globals.location.add(Direction.NORTHWEST))) {
                    if(!attemptPlaceRatTrap(Globals.location.add(Direction.NORTHEAST))) {
                        if(!attemptPlaceRatTrap(Globals.location.add(Direction.WEST))) {
                            if(!attemptPlaceRatTrap(Globals.location.add(Direction.EAST))) {
                                if(!attemptPlaceRatTrap(Globals.location.add(Direction.SOUTH))) {
                                    if(!attemptPlaceRatTrap(Globals.location.add(Direction.SOUTHWEST))) {
                                        attemptPlaceRatTrap(Globals.location.add(Direction.SOUTHEAST));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        private static boolean attemptPlaceRatTrap(MapLocation location) throws GameActionException {
            if(rc.canPlaceRatTrap(location)) {
                rc.placeRatTrap(location);

                return true;
            }

            return false;
        }

        private static void goToState(String newState) throws GameActionException {
            state = newState;
            previousState = newState;

            enterState(newState);
        }

        private static void goToStateTemporary(String newState) throws GameActionException {
            state = newState;

            enterState(newState);
        }

        private static void enterState(String newState) throws GameActionException {
            if (newState.equals("locateCheese")) {
                targetLocation = getLookForCheeseLocation();
            } else if (newState.equals("fleeCat")) {
                targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x,
                        Globals.mapHeight - spawnLocation.y);

                fleeingCatTimer = 5;
            }
        }

        private static void senseEnvironment() throws GameActionException {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for(MapInfo mapInfo: mapInfos) {
                if(mapInfo.isWall()) {
                    Map.update(mapInfo.getMapLocation(), false);
                } else if(!mapInfo.isPassable() && (!mapInfo.isDirt() || rc.getRoundNum() < 20)) {
                    Map.updateTemporary(mapInfo.getMapLocation(), false);
                }
            }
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

        public static boolean pickupClosestCheese() throws GameActionException {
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

        public static void emitCheeseSqueak(){
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for(int i = 0; i < mapInfos.length; i++) {
                if(mapInfos[i].getCheeseAmount() > 0 && mapInfos[i].isPassable()) {
                    try {
                        rc.squeak(Communications.generateCheeseSqueak(mapInfos[i].getMapLocation()));
                    } catch (Exception e) {
                    }

                    break;
                }
            }
        }

        public static boolean hearCheeseSqueak() throws GameActionException {
            Message[] squeaks = rc.readSqueaks(-1);

            for(int i = 0; i < squeaks.length; i++) {
                int message = squeaks[i].getBytes();

                if(message >> 28 == 2) { // is cheese squeak
                    MapLocation location = Communications.readCheeseSqueak(message);

                    targetLocation = location;

                    return true;
                }
            }

            return false;
        }

        public static void moveSmart(Direction direction) throws GameActionException {
            if (direction != null) {
                if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                if(rc.canRemoveDirt(Globals.location.add(direction))) {
                    rc.removeDirt(Globals.location.add(direction));
                }

                if (rc.canMove(direction)) {
                    rc.move(direction);
                } else {
                    Map.updateTemporary(Globals.location.add(direction), false);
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

                if(rc.canRemoveDirt(Globals.location.add(direction))) {
                    rc.removeDirt(Globals.location.add(direction));
                }

                if (rc.canMove(direction)) {
                    rc.move(direction);
                } else {
                    Map.updateTemporary(Globals.location.add(direction), false);
                }

                if(rc.canTurn()) {
                    rc.turn(direction.opposite());
                }
            }
        }

        public static void moveDumb(Direction direction) throws GameActionException {
            if (direction != null) {
                if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                if(rc.canRemoveDirt(Globals.location.add(direction))) {
                    rc.removeDirt(Globals.location.add(direction));
                }

                if (rc.canMove(direction)) {
                    rc.move(direction);
                } else {
                    Map.updateTemporary(Globals.location.add(direction), false);
                }
            }
        }

        public static void lookForCheeseMine() throws GameActionException {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for (int i = 0; i < mapInfos.length; i++) {
                if (mapInfos[i].hasCheeseMine() && (cheeseMineLocation == null || !Communications.foundMine(mapInfos[i].getMapLocation()))) {
                    cheeseMineLocation = mapInfos[i].getMapLocation();

                    // rc.setTimelineMarker("Discovered cheese mine! " + cheeseMineLocation, 0, 255, 0);

                    break;
                }
            }
        }
 
        private static void fleeCat() throws GameActionException {
            if(Cats.canSeeCat()) {
                if(Cats.shouldKillCats()) {
                    CatKillerController.run(rc);
                }
            }
            if(Cats.canSeeCat() && Globals.location.distanceSquaredTo(Cats.lastSeenLocation) < 25) {
                if(Cats.lastSeenLocation.equals(lastFleedCatLocation) && Cats.lastSeenId == lastFleedCatId) {
                    if(rc.canAttack(Cats.lastSeenLocation)){
                        rc.attack(Cats.lastSeenLocation);
                    }

                    if(rc.canAttack(Cats.lastSeenLocation.translate(0, 1))){
                        rc.attack(Cats.lastSeenLocation.translate(0, 1));
                    }

                    if(rc.canAttack(Cats.lastSeenLocation.translate(1, 0))){
                        rc.attack(Cats.lastSeenLocation.translate(1, 0));
                    }

                    if(rc.canAttack(Cats.lastSeenLocation.translate(1, 1))){
                        rc.attack(Cats.lastSeenLocation.translate(1, 1));
                    }

                    if(!markedFleedCat) {
                        System.out.println("Marking cat");

                        for(int x = -1; x <= 2; x++) {
                            for(int y = -1; y <= 2; y++) {
                                Map.update(Cats.lastSeenLocation.translate(x, y), false);
                            }
                        }
                    }

                    markedFleedCat = true;

                    return;
                }

                markedFleedCat = false;

                lastFleedCatLocation = Cats.lastSeenLocation;
                lastFleedCatId = Cats.lastSeenId;

                goToStateTemporary("fleeCat");
            }
        }

        private static void tryTransferCheese(MapLocation location) throws GameActionException {
            if(rc.canTransferCheese(location, rc.getRawCheese())) rc.transferCheese(location, rc.getRawCheese());

            if(rc.canTransferCheese(location.translate(-1, 1), rc.getRawCheese())) rc.transferCheese(location.translate(-1, 1), rc.getRawCheese());
            if(rc.canTransferCheese(location.translate(0, 1), rc.getRawCheese())) rc.transferCheese(location.translate(0, 1), rc.getRawCheese());
            if(rc.canTransferCheese(location.translate(1, 1), rc.getRawCheese())) rc.transferCheese(location.translate(1, 1), rc.getRawCheese());

            if(rc.canTransferCheese(location.translate(-1, 0), rc.getRawCheese())) rc.transferCheese(location.translate(-1, 0), rc.getRawCheese());
            if(rc.canTransferCheese(location.translate(1, 0), rc.getRawCheese())) rc.transferCheese(location.translate(1, 0), rc.getRawCheese());

            if(rc.canTransferCheese(location.translate(-1, -1), rc.getRawCheese())) rc.transferCheese(location.translate(-1, -1), rc.getRawCheese());
            if(rc.canTransferCheese(location.translate(0, -1), rc.getRawCheese())) rc.transferCheese(location.translate(0, -1), rc.getRawCheese());
            if(rc.canTransferCheese(location.translate(1, -1), rc.getRawCheese())) rc.transferCheese(location.translate(1, -1), rc.getRawCheese());
        }

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            Micro.init(rc);

            enterState(state);

            while (true) {
                if(Communications.getKingDuplicateMode()){
                    KingMakerController.run(rc);
                    Clock.yield();
                    continue;
                }

                if(rc.getRoundNum() >= 1950 && rc.getGlobalCheese() > 200) {
                    if(rc.canBecomeRatKing()) rc.becomeRatKing();
                }

                if(rc.getRoundNum() == 1000 && KingController.shouldMakeCatKillers()) {
                    CatKillerController.run(rc);
                }

                Globals.update();
                Cats.tick();
                Map.tick();

                RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);

                boolean microSqueak = false;
                MapLocation microSqueakSourceLocation = null;
                MapLocation microSqueakTargetLocation = null;

                for (Message message : Globals.squeaks) {
                    int data = message.getBytes();

                    if(data >> 28 == 3) { // is micro squeak
                        microSqueak = true;
                        microSqueakSourceLocation = message.getSource();
                        microSqueakTargetLocation = Communications.decodeMicroSqueak(data);
                    }
                }

                if ((enemyInfos.length > 0 || microSqueak) && Micro.cooldownTimer <= 0) {
                    if(enemyInfos.length > 0) rc.setIndicatorLine(Globals.location, enemyInfos[0].getLocation(), 255, 84, 195);
                    
                    if(microSqueak) {
                        rc.setIndicatorLine(Globals.location, microSqueakSourceLocation, 255, 84, 195);
                        rc.setIndicatorLine(Globals.location, microSqueakTargetLocation, 255 / 2, 84 / 2, 195 / 2);

                    }
                    
                    Micro.enterMicro();
                }

                Micro.tickCooldown();

                boolean panicMode = Communications.getPanicMode();
                MapLocation kingLocation = Communications.getClosestKing(Globals.location);

                if(panicMode && Utils.manhatanDistance(Globals.location, kingLocation) < 6) {
                    senseEnvironment();

                    if(rc.isMovementReady()) {
                        targetLocation = Utils.clampOnMap(kingLocation.translate((Globals.location.x - kingLocation.x) * 10, (Globals.location.y - kingLocation.y) * 10));

                        rc.setIndicatorLine(Globals.location, targetLocation, 0, 255, 255);

                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        moveSmart(direction);
                    }
                } else if (Micro.inMicro()) {
                    if(rc.getRawCheese() > 20) {
                        Micro.runDefensiveMicro(enemyInfos);
                    } else {
                        Micro.runMicro(enemyInfos);
                    }
                } else if (state.equals("locateCheese")) {
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (Pathfinding.failed) {
                            targetLocation = getLookForCheeseLocation();
                        }

                        moveSmart(direction);   
                    }

                    Globals.update();

                    lookForCheeseMine();

                    if(pickupClosestCheese()) attemptPlaceRatTrapNearby();

                    if(rc.getRawCheese() > 0) {
                            goToState("returnCheese");
                    } else if(targetClosestCheese() || hearCheeseSqueak()) {
                        goToState("pickupCheese");
                    } else if (Globals.location.equals(targetLocation)) {
                        targetLocation = getLookForCheeseLocation();
                    }

                    fleeCat();
                } else if(state.equals("pickupCheese")) {
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (Pathfinding.failed) {
                            goToState("locateCheese");
                        }

                        moveSmart(direction);
                    }

                    Globals.update();

                    lookForCheeseMine();

                    if(pickupClosestCheese()) attemptPlaceRatTrapNearby();

                    if(rc.getRawCheese() > 0) {
                            goToState("returnCheese");
                    } else {
                        if(rc.canSenseLocation(targetLocation) && rc.senseMapInfo(targetLocation).getCheeseAmount() == 0) {
                            goToState("locateCheese");

                        } else if (Globals.location.equals(targetLocation)) {
                            if(pickupClosestCheese()) attemptPlaceRatTrapNearby();

                            if(rc.getRawCheese() > 0) {
                                goToState("returnCheese");
                            } else {
                                goToState("locateCheese");
                            }
                        }
                    }

                    fleeCat();
                } else if (state.equals("returnCheese")) {
                    MapLocation ratKingLocation = Communications.getClosestKing(Globals.location);

                    if (rc.getRawCheese() == 0) {
                        goToState("locateCheese");
                    } else if (Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        if(rc.canTurn()) rc.turn(Utils.getDirectionTo(Globals.location, ratKingLocation));

                       tryTransferCheese(ratKingLocation);

                        if(cheeseMineLocation != null) {
                            int squeak = Communications.generateMineSqueak(cheeseMineLocation);

                            rc.squeak(squeak);

                            cheeseMineLocation = null;
                        }

                        goToState("locateCheese");
                    } else {
                        senseEnvironment();

                        emitCheeseSqueak();

                        if(rc.isMovementReady()) {
                            Direction direction = Cats.avoid(Pathfinding.getNextMove(ratKingLocation));

                            moveSmart(direction);
                        }
                    }

                    Globals.update();

                    lookForCheeseMine();

                    if(pickupClosestCheese()) attemptPlaceRatTrapNearby();

                    fleeCat();
                } else if (state.equals("fleeCat")) {
                    Cats.lookForCat();

                    if(Cats.lastSeenLocation != null) {
                        rc.setIndicatorLine(Globals.location, Cats.lastSeenLocation, 255, 0, 0);

                        targetLocation = Utils.clampOnMap(Cats.lastSeenLocation.translate((Globals.location.x - Cats.lastSeenLocation.x) * 10, (Globals.location.y - Cats.lastSeenLocation.y) * 10));
                    }

                    if (fleeingCatTimer <= 0) {
                        goToState(previousState);
                    }

                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        moveSmartFleeing(direction);
                    }

                    Cats.lookForCat();

                    fleeingCatTimer--;
                }

                if (Micro.inMicro()) {
                    // rc.setIndicatorString("micro " + Micro.timer + " " + Micro.exhaustTimer);
                } else {
                    rc.setIndicatorString(state);
                }

                Clock.yield();
            }
        }
    }

    public class CatKillerController {
        public static Random random = new Random();

        public static MapLocation spawnLocation;

        public static MapLocation targetLocation;
        public static RobotController rc;

        public static boolean lookLeft = false;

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
            CatKillerController.rc = rc;

            spawnLocation = Globals.location;

            targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));

            while (true) {
                Globals.update();
                Cats.tick();

                boolean panicMode = Communications.getPanicMode();
                MapLocation kingLocation = Communications.getClosestKing(Globals.location);

                if(panicMode && Utils.manhatanDistance(Globals.location, kingLocation) < 6) {
                    senseEnvironment();

                    if(rc.isMovementReady()) {
                        targetLocation = Utils.clampOnMap(kingLocation.translate((Globals.location.x - kingLocation.x) * 10, (Globals.location.y - kingLocation.y) * 10));

                        rc.setIndicatorLine(Globals.location, targetLocation, 0, 255, 255);

                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        moveSmart(direction);
                    }
                } else {
                    boolean attacked = false;
                    senseEnvironment();
                    Cats.lookForCat();

                    if(Cats.lastSeenLocation != null) {
                        rc.setIndicatorLine(Globals.location, Cats.lastSeenLocation, 255, 0, 0);

                        targetLocation = Cats.lastSeenLocation;
                    }

                    RobotInfo[] catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

                    for(RobotInfo catInfo: catInfos) {
                        if(attacked) {
                            break;
                        }
                        if(rc.canAttack(catInfo.getLocation())) {
                            rc.attack(catInfo.getLocation());
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(1, 0))) {
                            rc.attack(catInfo.getLocation().translate(1, 0));
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(1, 1))) {
                            rc.attack(catInfo.getLocation().translate(1, 1));
                            attacked = true;
                            break;
                        }

                        if(rc.canAttack(catInfo.getLocation().translate(0, 1))) {
                            rc.attack(catInfo.getLocation().translate(0, 1));
                            attacked = true;
                            break;
                        }
                    }

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (Pathfinding.failed) {
                            targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                        }

                        moveDumb(direction);   
                    }

                    Globals.update();
                    if (!attacked) {
                        catInfos = rc.senseNearbyRobots(-1, Team.NEUTRAL);

                        for(RobotInfo catInfo: catInfos) {
                            if(attacked) {
                                break;
                            }
                            if(rc.canAttack(catInfo.getLocation())) {
                                rc.attack(catInfo.getLocation());
                                attacked = true;
                                break;
                            }

                            if(rc.canAttack(catInfo.getLocation().translate(1, 0))) {
                                rc.attack(catInfo.getLocation().translate(1, 0));
                                attacked = true;
                                break;
                            }

                            if(rc.canAttack(catInfo.getLocation().translate(1, 1))) {
                                rc.attack(catInfo.getLocation().translate(1, 1));
                                attacked = true;
                                break;
                            }

                            if(rc.canAttack(catInfo.getLocation().translate(0, 1))) {
                                rc.attack(catInfo.getLocation().translate(0, 1));
                                attacked = true;
                                break;
                            }
                        }
                    }
                    

                    if (Globals.location.equals(targetLocation)) {
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                    }
                }

                rc.setIndicatorString("Killing cats");

                Clock.yield();
            }
        }
    }

    public class PanicController {
        public static void run(RobotController rc) throws GameActionException {
            Clock.yield();
            Clock.yield();
            Clock.yield();
        }
    }

    public class KingMakerController {
        public static MapLocation targetLocation;
        public static RobotController rc;

        public static boolean lookLeft = false;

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
        public static void moveDumb(Direction direction) throws GameActionException {
            if (direction != null) {
                if(rc.getDirection() != direction && rc.canTurn(direction)) rc.turn(direction);

                if(rc.canRemoveDirt(Globals.location.add(direction))) {
                    rc.removeDirt(Globals.location.add(direction));
                }

                if (rc.canMove(direction)) {
                    rc.move(direction);
                } else {
                    Map.updateTemporary(Globals.location.add(direction), false);
                }
            }
        }
        
        public static void run(RobotController rc) throws GameActionException {
            KingMakerController.rc = rc;
            while (true) {
                Globals.update();
                senseEnvironment();
                targetLocation = Communications.getKingDuplicateLocation();
                // rc.setIndicatorLine(rc.getLocation(), targetLocation, 255, 0, 0);
                if (rc.isMovementReady()) {
                    Direction direction = (Pathfinding.getNextMove(targetLocation));

                    moveSmart(direction);   
                }



                rc.setIndicatorString("Way of Kings");

                if (rc.canBecomeRatKing()) {
                    rc.becomeRatKing();
                    Communications.setKingDuplicateMode(false);
                    KingController.run(rc);
                }
                if(Communications.getKingDuplicateMode()==false){
                    return;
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
