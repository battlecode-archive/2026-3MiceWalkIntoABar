package sprint_1;

import java.util.Random;

import battlecode.common.Clock;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.Message;
import battlecode.common.RobotController;
import battlecode.common.Team;
import battlecode.common.UnitType;
// import sprint_1.RobotPlayer.BabyController.KingMakerController;


public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.init(rc);
        
        if(rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            int type = Communications.getRatSpawnType();
            // System.out.println("Rat Type: "+type);
            if(type == 1) {

                KingMakerController.run(rc);
            } else {
                BabyController.run(rc);
            }
        }
    }

    public class KingController {
        public static int minNumMice = 12;
        public static int lastCheeseCount = 2500;
        public static void run(RobotController rc) throws GameActionException {
            Communications.setKingLocation(Globals.location);

            int count = 0;
            int kingMakerCount=0;
            boolean producingKing=false;
            while(true) {
                // System.out.println("Current Cheese Count: "+rc.getGlobalCheese()+" Cheese Income: "+(rc.getGlobalCheese()-lastCheeseCount));
                lastCheeseCount=rc.getGlobalCheese();

                if(count % 1 == 0 && rc.getCurrentRatCost() < (10 + 10 * minNumMice / 4)){
                    if(rc.canBuildRat(Globals.location.add(Direction.EAST).add(Direction.EAST))) {
                        rc.buildRat(Globals.location.add(Direction.EAST).add(Direction.EAST));
                    }
                }

                Message[] squeaks = rc.readSqueaks(rc.getRoundNum() - 1);

                int lastBytes = -1;
                int lastSqueakSource = -1;

                for(int i = 0; i < squeaks.length; i++) {

                    int message = squeaks[i].getBytes();
                    int sourceId = squeaks[i].getSenderID();

                    // For some reason 8 squeaks are detected for every 1 squeak emitted
                    if(message == lastBytes && sourceId == lastSqueakSource) continue;

                    lastBytes = message;
                    lastSqueakSource = sourceId;

                    if(message >> 28 == 1) { //is mine squeak
                        MapLocation location = Communications.decodeMineSqueak(message & ((1 << 12) - 1));

                        if(!Communications.foundMine(location)) {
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

        private static boolean canSeeCat() {
            try {
                return rc.senseNearbyRobots(-1, Team.NEUTRAL).length > 0;
            } catch (GameActionException e) {
            }

            return false;
        }

        private static MapLocation getRandomMinePosition() {
            int nMines = Communications.getMineCount();

            if(nMines > 0){
                int mineIndex = random.nextInt(nMines);

                return Communications.getMine(mineIndex);
            }else{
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
            if(newState.equals("explore")) {
                targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
            } else if(newState.equals("collectCheese")) {
                targetLocation = getRandomMinePosition().translate(random.nextInt(7) - 4, random.nextInt(7) - 4);

                discoveredCheese = false;
            } else if (newState.equals("fleeCat")) {
                targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x, Globals.mapHeight - spawnLocation.y);

                fleeingCatTimer = 4;
            }
        }

        private static void senseEnvironment() throws GameActionException {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos(0);
            if(mapInfos.length > 0 && !mapInfos[0].isPassable()) Map.update(mapInfos[0].getMapLocation(), false);
            if(mapInfos.length > 1 && !mapInfos[1].isPassable()) Map.update(mapInfos[1].getMapLocation(), false);
            if(mapInfos.length > 2 && !mapInfos[2].isPassable()) Map.update(mapInfos[2].getMapLocation(), false);
            if(mapInfos.length > 3 && !mapInfos[3].isPassable()) Map.update(mapInfos[3].getMapLocation(), false);
            if(mapInfos.length > 4 && !mapInfos[4].isPassable()) Map.update(mapInfos[4].getMapLocation(), false);
            if(mapInfos.length > 5 && !mapInfos[5].isPassable()) Map.update(mapInfos[5].getMapLocation(), false);
        }
        public static void targetNextCheese(){
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for(int i = 0; i < mapInfos.length; i++) {
                if(mapInfos[i].getCheeseAmount() > 0 && mapInfos[i].isPassable() && (Globals.location.equals(targetLocation)||(mapInfos[i].getMapLocation().distanceSquaredTo(Globals.location) < mapInfos[i].getMapLocation().distanceSquaredTo(targetLocation)))) {
                    targetLocation = mapInfos[i].getMapLocation();

                    discoveredCheese = true;
                }
            }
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
            // System.out.println("Cheese Listen");
            Message[] squeaks = rc.readSqueaks(-1);

            for(int i = 0; i < squeaks.length; i++) {
                int message = squeaks[i].getBytes();

                if(message >> 28 == 2) { //is cheese squeak
                    MapLocation location = Communications.getCheeseSqueakOrigin(message);

                    targetLocation = location;
                    // System.out.println("Cheese Listen CHEEEESE FOUND");
                    discoveredCheese = true;

                    return true;
                }
            }

            return false;
        }

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;

            enterState(state);

            int mineCount = Communications.getMineCount();
            if(mineCount >= 8 || random.nextInt(8) < mineCount) goToState("collectCheese");

            while(true) {
                Globals.update(rc);

                if(state.equals("explore")) {
                    hearCheeseSqueak();
                    if(Globals.location.equals(targetLocation)) {
                        
                        
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                    }

                    senseEnvironment();
                    if(rc.canPickUpCheese(Globals.location)) {
                                rc.pickUpCheese(Globals.location);
                                System.out.println("Explore Picked Cheese");
                    }

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

                        if(Pathfinding.failed) {
                            targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                        }

                        if(direction != null) {
                            rc.turn(direction);

                            if(rc.canMove(direction)) { 
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    MapInfo[] mapInfos = rc.senseNearbyMapInfos();
                    boolean foundNewMine = true;
                    for(int i = 0; i < mapInfos.length; i++) {
                        cheeseMineLocation = mapInfos[i].getMapLocation();

                        if(mapInfos[i].hasCheeseMine() && !Communications.foundMine(cheeseMineLocation)) {
                            Message[] squeaks = rc.readSqueaks(rc.getRoundNum() - 1);

                            int lastBytes = -1;
                            int lastSqueakSource = -1;

                            for(int j = 0; j < squeaks.length; j++) {

                                int message = squeaks[j].getBytes();
                                int sourceId = squeaks[j].getSenderID();

                                // For some reason 8 squeaks are detected for every 1 squeak emitted
                                if(message == lastBytes && sourceId == lastSqueakSource) continue;

                                lastBytes = message;
                                lastSqueakSource = sourceId;

                                if(message >> 28 == 1) { //is mine squeak
                                     MapLocation location = Communications.decodeMineSqueak(message & ((1 << 12) - 1));
                                     if(location.equals(cheeseMineLocation)){
                                         foundNewMine = false;
                                                                             

                                        break;
                                     }

                                    break;
                                }
                            }

                            if(foundNewMine){
                                goToState("communicateCheeseMineLocation");
                            }
                            

                            break;
                        }
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("communicateCheeseMineLocation")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();
                    if(rc.getRoundNum()%4==0||Utils.nearRatKing(Globals.location, ratKingLocation)){
                        int squeak= Communications.generateMineSqueak(cheeseMineLocation.x, cheeseMineLocation.y,rc.getLocation().x, rc.getLocation().y);
                        rc.squeak(squeak);
                    }

                    if(Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        // int squeak= Communications.generateMineSqueak(cheeseMineLocation.x, cheeseMineLocation.y,rc.getLocation().x, rc.getLocation().y);
                        // rc.squeak(squeak);

                       goToState("returnCheese");
                    }

                    senseEnvironment();

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(ratKingLocation);

                        if(direction != null) {
                            rc.turn(direction);

                            if(rc.canMove(direction)) { 
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("collectCheese")) {
                    senseEnvironment();

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

                        if(Pathfinding.failed) {
                            if(discoveredCheese) {
                                discoveredCheese = false;

                                targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                            } else {
                                targetLocation = getRandomMinePosition();
                            }
                        }

                        if(direction != null) {
                            rc.turn(direction);

                            if(rc.canMove(direction)) { 
                                rc.move(direction);
                            } else {
                                Map.update(Globals.location.add(direction), false);
                            }
                        }
                    }

                    Globals.update(rc);

                    if(discoveredCheese) {
                        if(Globals.location.equals(targetLocation)) {
                            if(rc.canPickUpCheese(Globals.location)) {
                                rc.pickUpCheese(Globals.location);
                                // System.out.println("");
                                if(rc.getRawCheese() >= 200) {
                                    goToState("returnCheese");

                                } else {
                                    
                                    discoveredCheese = false;
                                    targetNextCheese();
                                    if(!discoveredCheese){
                                        hearCheeseSqueak();
                                    }
                                    
                                    if(!discoveredCheese){
                                        targetLocation = getRandomMinePosition().translate(random.nextInt(7) - 4, random.nextInt(7) - 4);
                                    }
                                    
                                }
                            } else {
                                

                                discoveredCheese = false;
                                targetNextCheese();
                                if(!discoveredCheese){
                                    hearCheeseSqueak();
                                }                                
                                if(!discoveredCheese){
                                    targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                                }
                                
                            }
                        }
                    } else {
                        if(Globals.location.equals(targetLocation)) {
                            discoveredCheese = false;
                            targetNextCheese();
                            if(!discoveredCheese){
                                 hearCheeseSqueak();
                            }
                            if(!discoveredCheese){
                                targetLocation = getRandomMinePosition().translate(random.nextInt(7) - 4, random.nextInt(7) - 4);
                            }

                        }

                        targetNextCheese();
                        // System.out.println("d");
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("returnCheese")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();
                    
                    if(Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        rc.turn(Utils.getDirectionTo(Globals.location, ratKingLocation));
                        int rawCheese=rc.getRawCheese();
                        if(rawCheese>0){
                            rc.transferCheese(ratKingLocation, rc.getRawCheese());
                        }

                        goToState("collectCheese");
                    } else {
                        senseEnvironment();
                        int visCheese = getVisCheeseCount();
                        if(visCheese>1){
                            // System.out.println("Cheese Squeak");
                            int squeak= Communications.generateCheeseSqueak(Globals.location.x, Globals.location.y, visCheese);
                            rc.squeak(squeak);
                        }
                        if(rc.isMovementReady()) {
                            Direction direction = Pathfinding.getNextMove(ratKingLocation);

                            if(direction != null) {
                                rc.turn(direction);

                                if(rc.canMove(direction)) { 
                                    rc.move(direction);
                                } else {
                                    Map.update(Globals.location.add(direction), false);
                                }
                            }
                        }
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("fleeCat")) {
                    if(targetLocation.distanceSquaredTo(Globals.location) <= 40) {
                        goToState(previousState);
                    }

                    senseEnvironment();

                    if(rc.isMovementReady()) {
                        if(fleeingCatTimer >= 0 || fleeingCatTimer % 2 == 0) {
                            Direction direction = Pathfinding.getNextMove(targetLocation);

                            if(direction != null) {
                                rc.turn(direction);

                                if(rc.canMove(direction)) { 
                                    rc.move(direction);
                                } else {
                                    Map.update(Globals.location.add(direction), false);
                                }
                            }
                        } else {
                            rc.turn(Utils.flip(rc.getDirection()));

                            if(!canSeeCat()) {
                                goToState(previousState);
                            }
                        }
                    }

                    rc.squeak(0);

                    fleeingCatTimer--;
                }

                rc.setIndicatorString(state);

                Clock.yield();
            }
        }
    }

    public class KingMakerController {
        public static MapLocation targeLocation=null;
        public static RobotController rc;

        private static void senseEnvironment() throws GameActionException {
            MapInfo[] mapInfos = rc.senseNearbyMapInfos(0);
            if(mapInfos.length > 0 && !mapInfos[0].isPassable()) Map.update(mapInfos[0].getMapLocation(), false);
            if(mapInfos.length > 1 && !mapInfos[1].isPassable()) Map.update(mapInfos[1].getMapLocation(), false);
            if(mapInfos.length > 2 && !mapInfos[2].isPassable()) Map.update(mapInfos[2].getMapLocation(), false);
            if(mapInfos.length > 3 && !mapInfos[3].isPassable()) Map.update(mapInfos[3].getMapLocation(), false);
            if(mapInfos.length > 4 && !mapInfos[4].isPassable()) Map.update(mapInfos[4].getMapLocation(), false);
            if(mapInfos.length > 5 && !mapInfos[5].isPassable()) Map.update(mapInfos[5].getMapLocation(), false);
        }

        public static void run(RobotController rc) throws GameActionException {
            targeLocation=Communications.getNextKingLocation(rc);
            KingMakerController.rc = rc;


            while(true) {
                Globals.update(rc);
                senseEnvironment();

                if(rc.isMovementReady()) {
                    Direction direction = Pathfinding.getNextMove(targeLocation);

                    if(direction != null) {
                        rc.turn(direction);

                        if(rc.canMove(direction)) { 
                            rc.move(direction);
                        } else {
                            Map.update(Globals.location.add(direction), false);
                        }
                    }
 
                }
                if(rc.canBecomeRatKing()){
                        rc.becomeRatKing();
                }


                rc.setIndicatorString("Following the Way of Kings");

                Clock.yield();
            }
        }
    }
}
