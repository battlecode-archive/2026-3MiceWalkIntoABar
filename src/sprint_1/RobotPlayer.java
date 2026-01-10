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
            int type = Communications.getRatSpawnType();

            if (type == 1) {
                BabyController.run(rc);
            } else {
                BabyController.run(rc);
            }
        }
    }

    public class KingController {
        private static boolean panicMode = false;
        public static Random random = new Random();
        public static MapLocation targetLocation;
        public static RobotController rc;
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
        private static MapLocation getRandomMinePosition() {
            int nMines = Communications.getMineCount();

            if (nMines > 0) {
                int mineIndex = random.nextInt(nMines);

                return Communications.getMine(mineIndex);
            } else {
                return new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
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
            Communications.setKingLocation(Globals.location);
            KingController.rc=rc;
            targetLocation=Globals.location;
            Micro.init(rc);

            int count = 0;
            boolean spawnedKing = false;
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

                int targetMiceCount = 8 + rc.getGlobalCheese() / 200;
                if((!spawnedKing && rc.getGlobalCheese() > 2500 && rc.getRoundNum()>300) && (rc.getID()<10000)) {
                    Communications.setNextKingLocation(Communications.getMine(1));
                    Communications.setRatSpawnType(1);
                    spawnedKing = true;
                }
                System.out.println(spawnedKing+" "+Communications.getRatSpawnType()+" "+Communications.getNextKingLocation(rc));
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
                }

                Communications.setKingLocation(Globals.location);

                if(!Micro.inMicro()) {
                    rc.setIndicatorString("Cheese: " + rc.getGlobalCheese());
                }
                if(rc.getID()>10000){
                    if(Globals.location.equals(targetLocation)){
                        targetLocation=getRandomMinePosition();
                    }
                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        if (Pathfinding.failed) {
                             targetLocation=getRandomMinePosition();
                        }

                        moveDumb(direction);   
                    }

                    Globals.update();

                }
                if(rc.getHealth()<50){
                    Communications.setKingLocation(Globals.location);
                }
                Clock.yield();

                count++;
            }
        }
    }

    public class BabyController {
        public static final int TRAP_MIN_CHEESE = 800;

        public static Random random = new Random();
        public static String state = "locateCheese"; // Current state of the rate
        public static String previousState = "locateCheese"; // State to return to after fleeing

        public static MapLocation spawnLocation;
        public static MapLocation cheeseMineLocation = null;

        public static MapLocation targetLocation;
        public static RobotController rc;

        public static int fleeingCatTimer = 0;
        public static int justFleedCatTimer = 0;
        public static int refleeingCat = 0;

        public static boolean lookLeft = false;

        private static MapLocation getRandomMinePosition() {
            int nMines = Communications.getMineCount();

            if (nMines > 0) {
                int mineIndex = random.nextInt(nMines);

                return Communications.getMine(mineIndex);
            } else {
                return new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
            }
        }

        private static MapLocation getLookForCheeseLocation() {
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

                int x = mine.x + random.nextInt(7) - 4;
                int y = mine.y + random.nextInt(7) - 4;

                if(x < 0) x = 0;
                if(y < 0) y = 0;
                if(x >= Globals.mapWidth) x = Globals.mapWidth - 1;
                if(y >= Globals.mapHeight) y = Globals.mapHeight - 1;

                return new MapLocation(x, y);
            }
        }

        private static void attemptPlaceRatTrapNearby() throws GameActionException {
            if(rc.getGlobalCheese() < TRAP_MIN_CHEESE) return;
            if(rc.getGlobalCheese() < 1000 && random.nextInt(5) != 0) return;
            if(rc.getGlobalCheese() >= 1000 && random.nextInt(3) != 0) return;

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
            if (newState.equals("locateCheese")) {
                targetLocation = getLookForCheeseLocation();
            } else if (newState.equals("fleeCat")) {
                targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x,
                        Globals.mapHeight - spawnLocation.y);

                fleeingCatTimer = 5;

                if(justFleedCatTimer > 0) {
                    refleeingCat++;
                } else {
                    refleeingCat = 0;
                }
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

        public static boolean  pickupClosestCheese() throws GameActionException {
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

        public static void lookForCheeseMine() {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for (int i = 0; i < mapInfos.length; i++) {
                if (mapInfos[i].hasCheeseMine() && (cheeseMineLocation == null || !Communications.foundMine(cheeseMineLocation))) {
                    cheeseMineLocation = mapInfos[i].getMapLocation();

                    // rc.setTimelineMarker("Discovered cheese mine! " + cheeseMineLocation, 0, 255, 0);

                    break;
                }
            }
        }
 
        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            Micro.init(rc);

            enterState(state);

            while (true) {
                Globals.update();
                Cats.tick();

                RobotInfo[] enemyInfos = rc.senseNearbyRobots(-1, Globals.enemyTeam);

                boolean microSqueak = false;

                for (Message message : Globals.squeaks) {
                    int data = message.getBytes();

                    if(data >> 28 == 3) { // is micro squeak
                        microSqueak = true;
                    }

                    if(data >> 28 == 4) { // is cat squeak
                        Cats.seeCat(Communications.readCatSqueak(data));
                    }
                }

                if ((enemyInfos.length > 0 || microSqueak) && Micro.cooldownTimer <= 0) {
                    Micro.enterMicro();
                }

                Micro.tickCooldown();
                if(rc.getType()==UnitType.RAT_KING){
                    KingController.run(rc);
                    targetLocation=Communications.getNextKingLocation(rc);
                }
                boolean panicMode = Communications.getPanicMode();
                MapLocation kingLocation = Communications.getKingLocation();

                if(panicMode && Utils.manhatanDistance(Globals.location, kingLocation) < 6) {
                    senseEnvironment();

                    emitCheeseSqueak();

                    if(rc.isMovementReady()) {
                        targetLocation = Utils.clampOnMap(kingLocation.translate((Globals.location.x - kingLocation.x) * 10, (Globals.location.y - kingLocation.y) * 10));

                        rc.setIndicatorLine(Globals.location, targetLocation, 0, 255, 255);
                    }
                    //  if(rc.isMovementReady()) {
                    //     Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                    //     moveSmart(direction);
                    // }
                    // Communications.setNextKingLocation(rc.getLocation());
                }else if(Communications.getRatSpawnType() == 1){
                    targetLocation = Communications.getNextKingLocation(rc);
                    if(rc.canBecomeRatKing()){
                        rc.becomeRatKing();
                        Communications.setRatSpawnType(0);
                        Communications.setNextKingLocation(rc.getLocation());
                    }
                    if(rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        moveSmart(direction);
                    }
                    if(rc.canBecomeRatKing()){
                        rc.becomeRatKing();
                        Communications.setRatSpawnType(0);
                    }

                }else if (Micro.inMicro()) {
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

                    if (Cats.canSeeCat() && Globals.location.distanceSquaredTo(Cats.lastSeenLocation) < 16 && refleeingCat <= 1) {
                        goToStateTemporary("fleeCat");
                    }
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

                    if(rc.getRawCheese() >= 0) {
                            goToState("returnCheese");
                    } else {
                        if(rc.canSenseLocation(targetLocation) && rc.senseMapInfo(targetLocation).getCheeseAmount() == 0) {
                            goToState("locateCheese");

                        } else if (Globals.location.equals(targetLocation)) {
                            if(pickupClosestCheese()) attemptPlaceRatTrapNearby();

                            if(rc.getRawCheese() >= 0) {
                                goToState("returnCheese");
                            } else {
                                goToState("locateCheese");
                            }
                        }
                    }

                    if (Cats.canSeeCat() && Globals.location.distanceSquaredTo(Cats.lastSeenLocation) < 16 && refleeingCat <= 1) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("returnCheese")) {
                    MapLocation ratKingLocation =Globals.location.distanceSquaredTo(Communications.getNextKingLocation(rc))< Globals.location.distanceSquaredTo(Communications.getKingLocation())?Communications.getNextKingLocation(rc):Communications.getKingLocation();

                    if (rc.getRawCheese() == 0) {
                        goToState("locateCheese");
                    } else if (Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        rc.turn(Utils.getDirectionTo(Globals.location, ratKingLocation));

                        rc.transferCheese(ratKingLocation, rc.getRawCheese());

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

                    if (Cats.canSeeCat() && Globals.location.distanceSquaredTo(Cats.lastSeenLocation) < 16 && refleeingCat <= 1) {
                        goToStateTemporary("fleeCat");
                    }
                } else if (state.equals("fleeCat")) {
                    Cats.lookForCat();
                    if(Cats.lastSeenLocation!=null){
                        rc.setIndicatorLine(Globals.location, Cats.lastSeenLocation, 255, 0, 0);

                        targetLocation = Utils.clampOnMap(Cats.lastSeenLocation.translate((Globals.location.x - Cats.lastSeenLocation.x) * 10, (Globals.location.y - Cats.lastSeenLocation.y) * 10));

                    }
                   
                    if (fleeingCatTimer <= 0) {
                        justFleedCatTimer = 6;

                        goToState(previousState);
                    }

                    senseEnvironment();

                    if (rc.isMovementReady()) {
                        Direction direction = Cats.avoid(Pathfinding.getNextMove(targetLocation));

                        moveSmartFleeing(direction);
                    }

                    Cats.lookForCat();

                    rc.squeak(Communications.generateCatSqueak(Cats.lastSeenLocation));

                    fleeingCatTimer--;
                }

                if(!state.equals("fleeCat")) {
                    justFleedCatTimer--;

                    if(Cats.lastSeenLocation != null && Cats.seenTimer > 0) {
                        rc.setIndicatorLine(Globals.location, Cats.lastSeenLocation, 100, 0, 0);
                    }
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
