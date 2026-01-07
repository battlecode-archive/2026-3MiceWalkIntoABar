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


public class RobotPlayer {
    public static void run(RobotController rc) throws GameActionException {
        Globals.update(rc);
        
        if(rc.getType() == UnitType.RAT_KING) {
            KingController.run(rc);
        } else {
            int type = Communications.getRatSpawnType();

            if(type == 1) {
                BabyController.run(rc);
            } else {
                BabyController.run(rc);
            }
        }
    }

    public class KingController {
        public static int minNumMice = 8;
        public static void run(RobotController rc) throws GameActionException {
            Communications.setKingLocation(Globals.location);

            int count = 0;

            while(true) {
                if(rc.getCurrentRatCost() < (10 + 10 * minNumMice / 4)){
                    if(rc.canBuildRat(Globals.location.add(Direction.EAST).add(Direction.EAST))) {
                        if(count % 2 == 0 ) {
                            Communications.setRatSpawnType(1);//0-3
                        } else {
                            Communications.setRatSpawnType(0);
                        }

                        rc.buildRat(Globals.location.add(Direction.EAST).add(Direction.EAST));
                    }
                }

                Message[] squeaks = rc.readSqueaks(-1);

                int lastBytes = -1;
                int lastSqueakSource = -1;

                for(int i=0; i<squeaks.length; i++) {

                    int data = squeaks[i].getBytes();
                    int sourceId = squeaks[i].getSenderID();
                    
                    // For some reason 8 squeaks are detected for every 1 squeak emitted
                    if(data == lastBytes && sourceId == lastSqueakSource) continue;

                    lastBytes = data;
                    lastSqueakSource = sourceId;

                    if((data>>28)==1) { //is mine squeak
                        Communications.addMine(data & ((1 << 12) - 1));
                        System.out.println("Located Mine???");
                        rc.setTimelineMarker("Located Mine", 0, 0, 255);
                    }
                }

                for(int i = 0; i < 4; i++) {
                    Clock.yield();
                }

                count++;
            }
        }   
    }

    public class BabyController {
        public static final int MAX_CHEESE_CARRY = 20;

        public static Random random = new Random();
        public static String state = "explore"; // Current state of the rate
        public static String previousState = "explore"; // State to return to after fleeing

        public static MapLocation spawnLocation;
        public static MapLocation cheeseMineLocation = null;

        public static MapLocation targetLocation;
        public static RobotController rc;

        public static boolean discoveredCheese = false;
        public static boolean noMoreCheeseInVision = false;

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
                targetLocation = getRandomMinePosition();

                discoveredCheese = false;
            } else if (newState.equals("fleeCat")) {
                targetLocation = new MapLocation(Globals.mapWidth - spawnLocation.x, Globals.mapHeight - spawnLocation.y);

                fleeingCatTimer = 4;
            }
        }
        public static void checkMineSqueak(){
            Message[] squeaks = rc.readSqueaks(-1);

            int lastBytes = -1;
            int lastSqueakSource = -1;
            boolean heardSqueak=false;
            boolean shouldSqueak=true;
            int bestBytes = -1;
            for(int i=0; i<squeaks.length; i++) {

                int data = squeaks[i].getBytes();
                int sourceId = squeaks[i].getSenderID();

                // For some reason 8 squeaks are detected for every 1 squeak emitted
                if(data == lastBytes && sourceId == lastSqueakSource) continue;

                lastBytes = data;
                lastSqueakSource = sourceId;
                if((data>>28)==1) { //is mine squeak
                    MapLocation aloc=Communications.getMineSqueakOrigin(data);
                    heardSqueak=true;
                    if(aloc.distanceSquaredTo(Communications.getKingLocation())<rc.getLocation().distanceSquaredTo(Communications.getKingLocation())){
                        return;
                    }else{
                        bestBytes=lastBytes;
                    }
                }
            }

            if(shouldSqueak&&heardSqueak){
                MapLocation heardMapLocation = Communications.getMine(bestBytes);
                 int nMines = Communications.getMineCount();
                            
                for(int j=0; j<nMines; j++) {
                    MapLocation knownMineLocation = Communications.getMine(j);
                    if(knownMineLocation.equals(heardMapLocation)) {
                        return;
                    }
                }

                int squeak= Communications.generateMineSqueak(bestBytes & ((1 << 12) - 1),rc.getLocation().x,rc.getLocation().y);
                rc.squeak(squeak);
                goToState("communicateCheeseMineLocation");
            }
        }
        public static boolean targetCheese(){
            MapInfo[] mapInfos = rc.senseNearbyMapInfos();

            for(int i = 0; i < mapInfos.length; i++) {
                if((mapInfos[i].getCheeseAmount() > 0&&mapInfos[i].isPassable()) && mapInfos[i].getMapLocation().distanceSquaredTo(Globals.location) < mapInfos[i].getMapLocation().distanceSquaredTo(targetLocation)) {
                    targetLocation = mapInfos[i].getMapLocation();

                    discoveredCheese = true;
                }
            }
            return discoveredCheese;
        }
        

        public static void run(RobotController rc) throws GameActionException {
            BabyController.rc = rc;

            spawnLocation = Globals.location;
            
            enterState(state);

            if(Communications.getMineCount() >= 2){
                if(random.nextBoolean()){
                    goToState("collectCheese");
                }
               
            }

            while(true) {
                Globals.update(rc);

                if(state.equals("explore")) {
                    checkMineSqueak();
                    if(Globals.location.equals(targetLocation)) {
                        targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                    }

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }

                    MapInfo[] mapInfos = rc.senseNearbyMapInfos();

                    for(int i = 0; i < mapInfos.length; i++) {
                        if(mapInfos[i].hasCheeseMine()) {
                            cheeseMineLocation = mapInfos[i].getMapLocation();
                            int nMines = Communications.getMineCount();
                            
                            for(int j=0; j<nMines; j++) {
                                MapLocation knownMineLocation = Communications.getMine(j);
                                if(knownMineLocation.equals(cheeseMineLocation)) {
                                    cheeseMineLocation = null;
                                    break;
                                }
                            }
                            if(cheeseMineLocation!=null){
                                goToState("communicateCheeseMineLocation");

                                break;
                            }
                        }
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("communicateCheeseMineLocation")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();
                    Message[] squeaks = rc.readSqueaks(-1);

                    int lastBytes = -1;
                    int lastSqueakSource = -1;

                    for(int i=0; i<squeaks.length; i++) {

                        int data = squeaks[i].getBytes();
                        int sourceId = squeaks[i].getSenderID();

                        // For some reason 8 squeaks are detected for every 1 squeak emitted
                        if(data == lastBytes && sourceId == lastSqueakSource) continue;

                        lastBytes = data;
                        lastSqueakSource = sourceId;
                        
                        if((data>>28)==1) { //is mine squeak
                            MapLocation aloc=Communications.getMineSqueakOrigin(data);
                            System.out.println("Received mine squeak at "+aloc);
                            if(aloc.distanceSquaredTo(Communications.getKingLocation())<rc.getLocation().distanceSquaredTo(ratKingLocation)){
                                cheeseMineLocation=null; //someone else communicated a closer mine
                            }
                        }
                    }



                    if(cheeseMineLocation==null){
                        if(random.nextBoolean() ||Communications.getMineCount()>=6){
                            goToState("collectCheese");
                        }else{
                            goToState("explore");
                        }
                        
                        continue;
                    }else{
                        int squeak= Communications.generateMineSqueak(cheeseMineLocation.x, cheeseMineLocation.y,rc.getLocation().x,rc.getLocation().y);
                        rc.squeak(squeak);
                    }

                    
                    if(Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        // int squeak= Communications.generateMineSqueak(cheeseMineLocation.x, cheeseMineLocation.y,rc.getLocation().x,rc.getLocation().y);
                        // rc.squeak(squeak);

                       goToState("collectCheese");
                    }

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(ratKingLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("collectCheese")) {
                    checkMineSqueak();
                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }

                    Globals.update(rc);

                    if(discoveredCheese) {
                        if(Globals.location.equals(targetLocation)) {
                            if(rc.canPickUpCheese(Globals.location)) {
                                rc.pickUpCheese(Globals.location);
                                if(rc.getRawCheese()>=MAX_CHEESE_CARRY||!targetCheese()){
                                    goToState("returnCheese");
                                }
                                // goToState("returnCheese");
                            } else {
                                discoveredCheese = false;

                                targetLocation = new MapLocation(random.nextInt(Globals.mapWidth), random.nextInt(Globals.mapHeight));
                            }
                        }
                    } else {
                        if(Globals.location.equals(targetLocation)) {
                            targetLocation = getRandomMinePosition();
                        }

                        targetCheese();
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("returnCheese")) {
                    MapLocation ratKingLocation = Communications.getKingLocation();
                    
                    if(Utils.nearRatKing(Globals.location, ratKingLocation)) {
                        rc.transferCheese(ratKingLocation, rc.getRawCheese());

                        goToState("collectCheese");
                    }

                    if(rc.isMovementReady()) {
                        Direction direction = Pathfinding.getNextMove(ratKingLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }
                    }

                    if(canSeeCat()) {
                        goToStateTemporary("fleeCat");
                    }
                } else if(state.equals("fleeCat")) {
                    if(targetLocation.distanceSquaredTo(Globals.location) <= 40) {
                        goToState(previousState);
                    }

                    if(rc.isMovementReady() && fleeingCatTimer >= 0 || fleeingCatTimer % 2 == 0) {
                        Direction direction = Pathfinding.getNextMove(targetLocation);

                        if(direction != null) {
                            rc.turn(direction);
                            rc.move(direction);
                        }

                        rc.squeak(0);
                    }

                    fleeingCatTimer--;
                }

                rc.setIndicatorString(state);

                Clock.yield();
            }
        }
    }

    public class NothingController {
        public static void run(RobotController rc) throws GameActionException {
            while(true) {
                if(rc.canMove(Direction.EAST)) {
                    rc.move(Direction.EAST);
                }

                if(rc.canMove(Direction.SOUTH)) {
                    rc.move(Direction.SOUTH);
                }

                rc.setIndicatorString("doing nothing...");

                Clock.yield();
            }
        }
    }
}
